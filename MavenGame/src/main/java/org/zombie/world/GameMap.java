package org.zombie.world;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;
import javafx.scene.paint.CycleMethod;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;

import java.util.ArrayList;
import java.util.List;

public class GameMap {

    public static final int TILE_SIZE = 32;
    public static final int COLS = 240;
    public static final int ROWS = 180;

    private final boolean[][] blocked = new boolean[ROWS][COLS];
    private final boolean[][] water = new boolean[ROWS][COLS];
    private final boolean[][] bridges = new boolean[ROWS][COLS];

    private final List<Building> buildings = new ArrayList<>();
    private final List<Tree> trees = new ArrayList<>();
    private final List<Decoration> decorations = new ArrayList<>();

    private static class Building {
        int x, y, w, h;
        String type;

        Building(int x, int y, int w, int h, String type) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.type = type;
        }
    }

    private static class Tree {
        double x, y, size;
        int variation;

        Tree(double x, double y, double size, int variation) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.variation = variation;
        }
    }

    private static class Decoration {
        double x, y, size;
        int type;

        Decoration(double x, double y, double size, int type) {
            this.x = x;
            this.y = y;
            this.size = size;
            this.type = type;
        }
    }

    public GameMap() {
        createRiver();
        createBridges();
        createBuildings();
        createTrees();
        createDecorations();
    }

    public int getWorldWidth() {
        return COLS * TILE_SIZE;
    }

    public int getWorldHeight() {
        return ROWS * TILE_SIZE;
    }
    // ---------------- ZOMBIE BRIDGE ROUTING ----------------

    private static final double RIVER_TOP = 62 * TILE_SIZE;
    private static final double RIVER_BOTTOM = 66 * TILE_SIZE;
    private static final double RIVER_CENTER = 64 * TILE_SIZE;

    // Checks whether a character needs to cross the river.
    public boolean needsBridgeRoute(double currentY, double targetY) {

        boolean currentNorth = currentY < RIVER_TOP;
        boolean currentSouth = currentY >= RIVER_BOTTOM;

        boolean targetNorth = targetY < RIVER_TOP;
        boolean targetSouth = targetY >= RIVER_BOTTOM;

        // Character is on one bank and target is on the opposite bank.
        if ((currentNorth && targetSouth)
                || (currentSouth && targetNorth)) {
            return true;
        }

        // Character is already inside the river and needs to reach a bank.
        return !currentNorth && !currentSouth
                && (targetNorth || targetSouth);
    }

    // Returns the best bridge based on horizontal travel distance.
    public double getBestBridgeX(double currentX, double targetX) {

        int[] bridgeColumns = {18, 58, 98, 158, 208};

        double bestBridgeX = (18 + 2) * TILE_SIZE;
        double shortestDistance = Double.MAX_VALUE;

        for (int column : bridgeColumns) {

            double bridgeX = (column + 2) * TILE_SIZE;

            double distance =
                    Math.abs(currentX - bridgeX)
                            + Math.abs(targetX - bridgeX);

            if (distance < shortestDistance) {
                shortestDistance = distance;
                bestBridgeX = bridgeX;
            }
        }

        return bestBridgeX;
    }

    public double getRiverCenterY() {
        return RIVER_CENTER;
    }

    // ---------------- COLLISION ----------------

    public boolean isBlocked(int col, int row) {

        if (col < 0 || row < 0 || col >= COLS || row >= ROWS) {
            return true;
        }

        return blocked[row][col]
                || (water[row][col] && !bridges[row][col]);
    }

    // Checks a position in world pixels.
// Includes buildings, water, trees and abandoned cars.
    public boolean isBlockedAtWorld(double x, double y) {

        int col = (int) Math.floor(x / TILE_SIZE);
        int row = (int) Math.floor(y / TILE_SIZE);

        // Map boundary, buildings and river
        if (isBlocked(col, row)) {
            return true;
        }

        // Tree trunks are solid; the leafy canopy is not.
        for (Tree tree : trees) {

            double treeLeft = tree.x + 12 * tree.size;
            double treeRight = tree.x + 25 * tree.size;
            double treeTop = tree.y + 12 * tree.size;
            double treeBottom = tree.y + 36 * tree.size;

            if (x >= treeLeft && x <= treeRight
                    && y >= treeTop && y <= treeBottom) {
                return true;
            }
        }

        // Abandoned cars are solid obstacles.
        double[][] cars = {
                {720, 450, 0},
                {1380, 1120, 1},
                {2100, 530, 0},
                {2800, 1700, 1},
                {3300, 2300, 0},
                {5900, 900, 1},
                {6500, 4300, 0}
        };

        for (double[] car : cars) {

            double carX = car[0];
            double carY = car[1];
            boolean rotated = car[2] == 1;

            double left = rotated ? carX - 3 : carX - 2;
            double right = rotated ? carX + 67 : carX + 66;
            double top = rotated ? carY - 15 : carY + 4;
            double bottom = rotated ? carY + 55 : carY + 50;

            if (x >= left && x <= right
                    && y >= top && y <= bottom) {
                return true;
            }
        }

        return false;
    }

    // ---------------- BUILDINGS ----------------

    private void addBuilding(int x, int y, int w, int h, String type) {
        buildings.add(new Building(x, y, w, h, type));

        for (int r = y; r < y + h; r++) {
            for (int c = x; c < x + w; c++) {
                if (r >= 0 && r < ROWS && c >= 0 && c < COLS) {
                    blocked[r][c] = true;
                }
            }
        }
    }

    private void createBuildings() {
        // Residential district
        addBuilding(12, 3, 5, 8, "HOUSE");
        addBuilding(23, 3, 7, 8, "HOUSE");
        addBuilding(43, 3, 7, 8, "HOUSE");
        addBuilding(63, 3, 7, 8, "HOUSE");
        addBuilding(83, 3, 7, 8, "HOUSE");
        addBuilding(103, 3, 7, 8, "HOUSE");

        addBuilding(3, 18, 7, 12, "APARTMENT");
        addBuilding(23, 18, 7, 12, "HOUSE");
        addBuilding(43, 18, 7, 12, "HOUSE");
        addBuilding(63, 18, 7, 12, "APARTMENT");
        addBuilding(83, 18, 7, 12, "HOUSE");
        addBuilding(103, 18, 7, 12, "HOUSE");

        // Medical district
        addBuilding(3, 38, 13, 13, "HOSPITAL");
        addBuilding(23, 38, 7, 12, "PHARMACY");
        addBuilding(43, 38, 7, 12, "CLINIC");
        addBuilding(63, 38, 7, 12, "HOUSE");
        addBuilding(83, 38, 7, 12, "HOUSE");
        addBuilding(103, 38, 7, 12, "HOUSE");

        // Commercial district
        addBuilding(3, 77, 9, 9, "POLICE");
        addBuilding(23, 77, 9, 9, "SUPERMARKET");
        addBuilding(43, 77, 9, 9, "RESTAURANT");
        addBuilding(63, 77, 9, 9, "FIRE");
        addBuilding(83, 77, 9, 9, "WAREHOUSE");
        addBuilding(103, 77, 9, 9, "FACTORY");

        // New scattered buildings in the expanded countryside
        addBuilding(145, 20, 8, 7, "HOUSE");
        addBuilding(174, 34, 9, 8, "FARM");
        addBuilding(205, 18, 8, 8, "HOUSE");
        addBuilding(145, 91, 12, 10, "WAREHOUSE");
        addBuilding(190, 112, 10, 9, "HOUSE");
        addBuilding(35, 132, 9, 8, "HOUSE");
        addBuilding(88, 145, 12, 9, "FARM");
        addBuilding(155, 151, 10, 8, "HOUSE");
        addBuilding(210, 150, 12, 10, "WAREHOUSE");
    }

    // ---------------- RIVER AND BRIDGES ----------------

    private void createRiver() {
        // A wide river crosses the map. The slightly varying banks are visual;
        // the water collision strip remains continuous for reliable gameplay.
        for (int r = 62; r <= 65; r++) {
            for (int c = 0; c < COLS; c++) {
                water[r][c] = true;
            }
        }
    }

    private void createBridges() {
        int[] bridgeColumns = {18, 19, 20, 21, 58, 59, 60, 61,
                98, 99, 100, 101, 158, 159, 160, 161, 208, 209, 210, 211};

        for (int c : bridgeColumns) {
            for (int r = 62; r <= 65; r++) {
                bridges[r][c] = true;
            }
        }
    }

    // ---------------- NATURAL WORLD GENERATION ----------------

    private void createTrees() {
        trees.clear();

        // Candidate points are staggered and jittered, not placed in a grid.
        for (int r = 3; r < ROWS - 3; r += 2) {
            for (int c = 3; c < COLS - 3; c += 2) {
                if (blocked[r][c] || water[r][c] || isRoadTile(c, r)
                        || isNearBuilding(c, r) || isNearRiver(c, r)
                        || isParkArea(c * TILE_SIZE, r * TILE_SIZE)) {
                    continue;
                }

                int cluster = Math.floorMod(hash(c / 7, r / 7), 100);
                int roll = Math.floorMod(hash(c, r), 100);

                // Forest pockets, sparse tree lines and open meadows.
                int chance = cluster < 32 ? 82 : cluster < 58 ? 42 : 12;
                if (roll > chance) {
                    continue;
                }

                double x = c * TILE_SIZE + Math.floorMod(hash(c + 4, r), 25) - 8;
                double y = r * TILE_SIZE + Math.floorMod(hash(c, r + 9), 25) - 8;
                double size = 0.72 + Math.floorMod(hash(c + 11, r + 3), 65) / 100.0;
                int variation = Math.floorMod(hash(c + 2, r + 8), 5);

                trees.add(new Tree(x, y, size, variation));
            }
        }
    }

    private void createDecorations() {
        decorations.clear();

        for (int r = 2; r < ROWS - 2; r++) {
            for (int c = 2; c < COLS - 2; c++) {
                if (blocked[r][c] || water[r][c] || isRoadTile(c, r)) {
                    continue;
                }

                int roll = Math.floorMod(hash(c + 31, r + 17), 100);
                if (roll < 7) {
                    double x = c * TILE_SIZE + Math.floorMod(hash(c, r + 4), 30);
                    double y = r * TILE_SIZE + Math.floorMod(hash(c + 5, r), 30);
                    decorations.add(new Decoration(x, y,
                            0.65 + Math.floorMod(hash(c + 8, r + 2), 70) / 100.0,
                            Math.floorMod(hash(c + 12, r + 6), 4)));
                }
            }
        }
    }

    private int hash(int x, int y) {
        int value = x * 374761393 + y * 668265263;
        value = (value ^ (value >>> 13)) * 1274126177;
        return value ^ (value >>> 16);
    }

    private boolean isNearBuilding(int c, int r) {
        for (int y = Math.max(0, r - 2); y <= Math.min(ROWS - 1, r + 2); y++) {
            for (int x = Math.max(0, c - 2); x <= Math.min(COLS - 1, c + 2); x++) {
                if (blocked[y][x]) return true;
            }
        }
        return false;
    }

    private boolean isNearRiver(int c, int r) {
        return r >= 59 && r <= 68;
    }

    private boolean isParkArea(double x, double y) {
        return x >= 1080 && x <= 1560 && y >= 1160 && y <= 1560;
    }

    // ---------------- MAIN RENDER ----------------

    public void render(GraphicsContext gc) {
        drawGround(gc);
        drawNaturalPaths(gc);
        drawRoads(gc);
        drawCurvedRoads(gc);
        drawRiver(gc);
        drawBridges(gc);
        drawRoundabouts(gc);
        drawTrafficSignals(gc);
        drawPark(gc);
        drawBuildings(gc);
        drawDecorations(gc);
        drawTrees(gc);
        drawCars(gc);
        drawStreetLights(gc);
        drawExit(gc);
    }
    // ---------------- GROUND ----------------

    private void drawGround(GraphicsContext gc) {
        gc.setFill(Color.rgb(77, 96, 62));
        gc.fillRect(0, 0, getWorldWidth(), getWorldHeight());

        // Irregular natural grass flecks and soil patches.
        for (int r = 0; r < ROWS; r += 1) {
            for (int c = 0; c < COLS; c += 1) {
                int v = Math.floorMod(hash(c, r), 100);
                double x = c * TILE_SIZE + Math.floorMod(hash(c + 2, r), 27);
                double y = r * TILE_SIZE + Math.floorMod(hash(c, r + 3), 27);

                if (v < 17) {
                    gc.setFill(Color.rgb(111, 124, 75, 0.35));
                    gc.fillOval(x, y, 3 + v % 4, 2 + v % 3);
                } else if (v < 24) {
                    gc.setFill(Color.rgb(53, 70, 43, 0.30));
                    gc.fillOval(x, y, 5, 3);
                } else if (v < 29) {
                    gc.setFill(Color.rgb(119, 101, 68, 0.24));
                    gc.fillOval(x, y, 9, 5);
                }
            }
        }

        // Broad, irregular meadow and dry-earth patches.
        for (int r = 5; r < ROWS; r += 9) {
            for (int c = 4; c < COLS; c += 11) {
                if (isRoadTile(c, r) || blocked[r][c] || water[r][c]) continue;
                double x = c * TILE_SIZE + Math.floorMod(hash(c, r), 40) - 20;
                double y = r * TILE_SIZE + Math.floorMod(hash(c + 8, r), 34) - 17;
                gc.setFill(Color.rgb(119, 108, 72, 0.16));
                gc.fillOval(x, y, 70, 32);
            }
        }
    }

    private void drawNaturalPaths(GraphicsContext gc) {
        // Winding dirt trails through the countryside.
        gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        gc.setStroke(Color.rgb(112, 96, 66, 0.82));
        gc.setLineWidth(18);
        gc.beginPath();
        gc.moveTo(0, 900);
        gc.bezierCurveTo(600, 820, 800, 1120, 1350, 980);
        gc.bezierCurveTo(1700, 900, 1850, 1180, 2400, 1050);
        gc.stroke();

        gc.beginPath();
        gc.moveTo(2500, 0);
        gc.bezierCurveTo(2380, 500, 2700, 900, 2450, 1450);
        gc.bezierCurveTo(2300, 1800, 2600, 2200, 2450, getWorldHeight());
        gc.stroke();

        gc.setStroke(Color.rgb(157, 137, 94, 0.55));
        gc.setLineWidth(3);
        gc.strokeLine(0, 900, 600, 820);
        gc.strokeLine(2500, 0, 2380, 500);
    }

    // ---------------- ROADS ----------------

    private void drawRoads(GraphicsContext gc) {
        int[] horizontal = {14, 34, 54, 74};
        int[] vertical = {19, 39, 59, 79, 99};

        gc.setFill(Color.rgb(46, 47, 45));
        for (int r : horizontal) {
            gc.fillRect(0, r * TILE_SIZE, getWorldWidth(), TILE_SIZE * 2);
        }
        for (int c : vertical) {
            gc.fillRect(c * TILE_SIZE, 0, TILE_SIZE * 2, getWorldHeight());
        }

        gc.setStroke(Color.rgb(135, 132, 111));
        gc.setLineWidth(4);
        for (int r : horizontal) {
            double y = r * TILE_SIZE;
            gc.strokeLine(0, y, getWorldWidth(), y);
            gc.strokeLine(0, y + TILE_SIZE * 2, getWorldWidth(), y + TILE_SIZE * 2);
        }
        for (int c : vertical) {
            double x = c * TILE_SIZE;
            gc.strokeLine(x, 0, x, getWorldHeight());
            gc.strokeLine(x + TILE_SIZE * 2, 0, x + TILE_SIZE * 2, getWorldHeight());
        }

        gc.setStroke(Color.rgb(196, 177, 112));
        gc.setLineWidth(2);
        for (int r : horizontal) {
            double y = r * TILE_SIZE + TILE_SIZE;
            for (int x = 0; x < getWorldWidth(); x += 75) {
                gc.strokeLine(x, y, x + 35, y);
            }
        }
        for (int c : vertical) {
            double x = c * TILE_SIZE + TILE_SIZE;
            for (int y = 0; y < getWorldHeight(); y += 75) {
                gc.strokeLine(x, y, x, y + 35);
            }
        }
        drawCrosswalks(gc);
    }

    private void drawCrosswalks(GraphicsContext gc) {
        gc.setFill(Color.rgb(180, 178, 157, 0.65));
        int[] horizontal = {14, 34, 54, 74};
        int[] vertical = {19, 39, 59, 79, 99};
        for (int r : horizontal) {
            for (int c : vertical) {
                double x = c * TILE_SIZE;
                double y = r * TILE_SIZE;
                for (int i = 0; i < 5; i++) {
                    gc.fillRect(x - 18 + i * 9, y + 3, 5, 18);
                }
            }
        }
    }

    private boolean isRoadTile(int c, int r) {
        int[] horizontal = {14, 34, 54, 74};
        int[] vertical = {19, 39, 59, 79, 99};

        for (int road : horizontal) {
            if (r == road || r == road + 1) return true;
        }
        for (int road : vertical) {
            if (c == road || c == road + 1) return true;
        }
        return false;
    }

    // ---------------- CURVED ROADS ----------------



    private void drawCurvedRoads(GraphicsContext gc) {

        gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);

        // Main countryside road — runs through open southern land
        drawCurvedRoad(gc,
                0, 3900,
                1100, 3650,
                1900, 4300,
                3000, 4050);

        drawCurvedRoad(gc,
                3000, 4050,
                3900, 3800,
                4700, 4300,
                5600, 4050);

        drawCurvedRoad(gc,
                5600, 4050,
                6400, 3800,
                7000, 4300,
                7680, 4050);

        // Industrial access road
        drawCurvedRoad(gc,
                4400, 500,
                5100, 850,
                4650, 1450,
                5350, 1800);

        drawCurvedRoad(gc,
                5350, 1800,
                6000, 2100,
                5650, 2700,
                6500, 3100);
    }



    private void drawCurvedRoad(GraphicsContext gc,
                                double x1, double y1,
                                double cx1, double cy1,
                                double cx2, double cy2,
                                double x2, double y2) {

        // Road shadow
        gc.setStroke(Color.rgb(25, 27, 25, 0.45));
        gc.setLineWidth(82);
        gc.beginPath();
        gc.moveTo(x1, y1);
        gc.bezierCurveTo(cx1, cy1, cx2, cy2, x2, y2);
        gc.stroke();

        // Asphalt
        gc.setStroke(Color.rgb(57, 59, 57));
        gc.setLineWidth(70);
        gc.beginPath();
        gc.moveTo(x1, y1);
        gc.bezierCurveTo(cx1, cy1, cx2, cy2, x2, y2);
        gc.stroke();

        // Road edges
        gc.setStroke(Color.rgb(137, 133, 116));
        gc.setLineWidth(2);
        gc.beginPath();
        gc.moveTo(x1, y1 - 34);
        gc.bezierCurveTo(
                cx1, cy1 - 34,
                cx2, cy2 - 34,
                x2, y2 - 34
        );
        gc.stroke();

        gc.beginPath();
        gc.moveTo(x1, y1 + 34);
        gc.bezierCurveTo(
                cx1, cy1 + 34,
                cx2, cy2 + 34,
                x2, y2 + 34
        );
        gc.stroke();

        // Dashed road centre line
        gc.setStroke(Color.rgb(202, 185, 133, 0.85));
        gc.setLineWidth(3);
        gc.setLineDashes(22, 18);
        gc.beginPath();
        gc.moveTo(x1, y1);
        gc.bezierCurveTo(cx1, cy1, cx2, cy2, x2, y2);
        gc.stroke();
        gc.setLineDashes();
    }

    // ---------------- ROUNDABOUTS ----------------

    private void drawRoundabouts(GraphicsContext gc) {

        double[][] locations = {
                {1280, 1120},
                {2560, 1760},
                {3200, 1120},
                {5120, 2400},
                {6400, 1120},
                {1920, 3000}
        };

        for (double[] p : locations) {

            double x = p[0];
            double y = p[1];

            // Outer shadow
            gc.setFill(Color.rgb(20, 22, 20, 0.45));
            gc.fillOval(x - 85, y - 82, 170, 164);

            // Circular asphalt road
            gc.setFill(Color.rgb(55, 57, 55));
            gc.fillOval(x - 78, y - 78, 156, 156);

            // Outer road marking
            gc.setStroke(Color.rgb(190, 183, 153));
            gc.setLineWidth(3);
            gc.strokeOval(x - 72, y - 72, 144, 144);

            // Inner green island
            gc.setFill(Color.rgb(64, 91, 51));
            gc.fillOval(x - 34, y - 34, 68, 68);

            gc.setStroke(Color.rgb(170, 166, 136));
            gc.setLineWidth(3);
            gc.strokeOval(x - 34, y - 34, 68, 68);

            // Small tree in the middle
            gc.setFill(Color.rgb(91, 66, 43));
            gc.fillRect(x - 4, y - 5, 8, 20);

            gc.setFill(Color.rgb(43, 79, 43));
            gc.fillOval(x - 17, y - 25, 34, 32);

            gc.setFill(Color.rgb(70, 105, 51));
            gc.fillOval(x - 12, y - 27, 23, 23);

            // Directional white road markings
            gc.setFill(Color.rgb(210, 207, 185, 0.85));
            gc.fillRect(x - 5, y - 72, 10, 13);
            gc.fillRect(x - 5, y + 59, 10, 13);
            gc.fillRect(x - 72, y - 5, 13, 10);
            gc.fillRect(x + 59, y - 5, 13, 10);
        }
    }

    // ---------------- TRAFFIC SIGNALS ----------------

    private void drawTrafficSignals(GraphicsContext gc) {

        double[][] locations = {
                {1280, 1120},
                {2560, 1760},
                {3200, 1120},
                {5120, 2400},
                {6400, 1120},
                {1920, 3000}
        };

        for (double[] p : locations) {

            double x = p[0];
            double y = p[1];

            // Four signal poles around the intersection
            drawTrafficLight(gc, x - 105, y - 105);
            drawTrafficLight(gc, x + 90, y - 105);
            drawTrafficLight(gc, x - 105, y + 90);
            drawTrafficLight(gc, x + 90, y + 90);
        }
    }

    private void drawTrafficLight(GraphicsContext gc,
                                  double x, double y) {

        gc.setStroke(Color.rgb(37, 39, 36));
        gc.setLineWidth(5);
        gc.strokeLine(x + 6, y + 20, x + 6, y + 43);

        gc.setFill(Color.rgb(35, 37, 35));
        gc.fillRoundRect(x, y, 13, 31, 4, 4);

        // Signal lamps
        gc.setFill(Color.rgb(220, 55, 45));
        gc.fillOval(x + 3, y + 3, 7, 7);

        gc.setFill(Color.rgb(221, 174, 48));
        gc.fillOval(x + 3, y + 12, 7, 7);

        gc.setFill(Color.rgb(56, 173, 76));
        gc.fillOval(x + 3, y + 21, 7, 7);
    }


    // ---------------- RIVER ----------------

    private void drawRiver(GraphicsContext gc) {
        double y = 62 * TILE_SIZE;

        gc.setFill(Color.rgb(125, 111, 77));
        gc.fillRect(0, y - 10, getWorldWidth(), 10);
        gc.fillRect(0, y + TILE_SIZE * 4, getWorldWidth(), 10);

        gc.setFill(Color.rgb(35, 76, 103));
        gc.fillRect(0, y, getWorldWidth(), TILE_SIZE * 4);

        // Curved-looking shoreline details and water highlights.
        gc.setStroke(Color.rgb(88, 137, 153, 0.75));
        gc.setLineWidth(2);
        for (int x = 0; x < getWorldWidth(); x += 125) {
            gc.strokeLine(x, y + 22, x + 42, y + 22);
            gc.strokeLine(x + 45, y + 68, x + 88, y + 68);
            gc.strokeLine(x + 15, y + 105, x + 60, y + 105);
        }

        gc.setFill(Color.rgb(19, 51, 71, 0.4));
        for (int x = 80; x < getWorldWidth(); x += 260) {
            gc.fillOval(x, y + 38, 55, 12);
        }
    }

    // ---------------- BRIDGES ----------------

    private void drawBridges(GraphicsContext gc) {
        int[] bridgeColumns = {18, 58, 98, 158, 208};

        for (int c : bridgeColumns) {
            double x = c * TILE_SIZE;
            double y = 62 * TILE_SIZE;
            double w = TILE_SIZE * 4;
            double h = TILE_SIZE * 4;

            gc.setFill(Color.rgb(20, 24, 23, 0.5));
            gc.fillRect(x + 6, y + 7, w, h);

            gc.setFill(Color.rgb(104, 77, 49));
            gc.fillRect(x, y, w, h);

            gc.setStroke(Color.rgb(157, 117, 76));
            gc.setLineWidth(2);
            for (int i = 0; i < 9; i++) {
                double px = x + i * 18;
                gc.strokeLine(px, y + 4, px, y + h - 4);
            }

            gc.setStroke(Color.rgb(174, 143, 98));
            gc.setLineWidth(5);
            gc.strokeLine(x, y + 5, x + w, y + 5);
            gc.strokeLine(x, y + h - 5, x + w, y + h - 5);
        }
    }

    // ---------------- PARK ----------------

    private void drawPark(GraphicsContext gc) {
        double x = 1080, y = 1160, w = 480, h = 400;

        gc.setFill(Color.rgb(55, 83, 51));
        gc.fillRoundRect(x, y, w, h, 45, 45);

        gc.setStroke(Color.rgb(157, 148, 113));
        gc.setLineWidth(5);
        gc.strokeRoundRect(x, y, w, h, 45, 45);

        gc.setStroke(Color.rgb(151, 140, 107));
        gc.setLineWidth(28);
        gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        gc.strokeLine(x + 20, y + 200, x + w - 20, y + 200);
        gc.strokeLine(x + 240, y + 20, x + 240, y + h - 20);

        gc.setFill(Color.rgb(69, 73, 67));
        gc.fillOval(x + 170, y + 130, 140, 140);
        gc.setFill(Color.rgb(57, 111, 131));
        gc.fillOval(x + 183, y + 143, 114, 114);
        gc.setFill(Color.rgb(126, 144, 142));
        gc.fillOval(x + 213, y + 173, 54, 54);

        drawBench(gc, x + 60, y + 90);
        drawBench(gc, x + 355, y + 290);
    }

    private void drawBench(GraphicsContext gc, double x, double y) {
        gc.setFill(Color.rgb(49, 39, 30));
        gc.fillRect(x, y, 42, 8);
        gc.setFill(Color.rgb(112, 78, 49));
        gc.fillRect(x, y - 5, 42, 7);
    }

    // ---------------- BUILDINGS ----------------

    private void drawBuildings(GraphicsContext gc) {
        for (Building b : buildings) {
            double x = b.x * TILE_SIZE;
            double y = b.y * TILE_SIZE;
            double w = b.w * TILE_SIZE;
            double h = b.h * TILE_SIZE;

            Color roof = getRoofColor(b.type);
            Color wall = getWallColor(b.type);

            gc.setFill(Color.rgb(24, 28, 25, 0.65));
            gc.fillRoundRect(x + 12, y + 13, w, h, 8, 8);

            gc.setFill(wall.darker());
            gc.fillRoundRect(x - 5, y - 5, w + 10, h + 10, 8, 8);

            gc.setFill(roof);
            gc.fillRoundRect(x, y, w, h, 6, 6);

            gc.setStroke(Color.rgb(47, 46, 41));
            gc.setLineWidth(5);
            gc.strokeRoundRect(x + 2, y + 2, w - 4, h - 4, 6, 6);

            gc.setFill(Color.rgb(255, 255, 255, 0.10));
            gc.fillRect(x + 7, y + 7, Math.max(1, w - 14), 5);

            gc.setFill(Color.rgb(59, 62, 58));
            gc.fillRect(x + w * 0.28, y + h * 0.28, w * 0.44, h * 0.32);

            gc.setFill(Color.rgb(100, 103, 96));
            gc.fillRect(x + w * 0.30, y + h * 0.30, w * 0.40, h * 0.27);

            drawFacade(gc, b, x, y, w, h);
            drawBuildingSign(gc, b, x, y, w);
        }
    }

    private Color getRoofColor(String type) {
        switch (type) {
            case "HOSPITAL":
            case "PHARMACY":
            case "CLINIC":
                return Color.rgb(153, 157, 145);
            case "POLICE":
                return Color.rgb(67, 83, 102);
            case "APARTMENT":
                return Color.rgb(105, 92, 85);
            case "SUPERMARKET":
                return Color.rgb(105, 115, 85);
            case "RESTAURANT":
                return Color.rgb(126, 85, 63);
            case "FIRE":
                return Color.rgb(125, 69, 57);
            case "WAREHOUSE":
            case "FACTORY":
                return Color.rgb(91, 96, 91);
            case "FARM":
                return Color.rgb(119, 104, 67);
            default:
                return Color.rgb(119, 85, 68);
        }
    }

    private Color getWallColor(String type) {
        if (type.equals("HOSPITAL") || type.equals("CLINIC")) {
            return Color.rgb(190, 189, 174);
        }
        if (type.equals("POLICE")) return Color.rgb(68, 81, 96);
        if (type.equals("APARTMENT")) return Color.rgb(125, 105, 94);
        return Color.rgb(103, 84, 69);
    }

    private void drawFacade(GraphicsContext gc, Building b,
                            double x, double y, double w, double h) {
        double facadeY = y + h - 18;

        gc.setFill(Color.rgb(54, 52, 46));
        gc.fillRect(x + 3, facadeY, w - 6, 18);

        double doorX = x + w / 2 - 10;
        gc.setFill(Color.rgb(48, 41, 35));
        gc.fillRect(doorX, facadeY - 18, 20, 36);
        gc.setFill(Color.rgb(113, 84, 59));
        gc.fillRect(doorX + 3, facadeY - 15, 14, 30);

        if (!b.type.equals("WAREHOUSE") && !b.type.equals("FACTORY")) {
            int windowCount = Math.max(1, b.w / 2);
            for (int i = 0; i < windowCount; i++) {
                double wx = x + 10 + i * 42;
                if (Math.abs(wx - doorX) < 20) continue;

                gc.setFill(Color.rgb(38, 48, 49));
                gc.fillRect(wx, facadeY - 12, 22, 13);
                gc.setFill(Color.rgb(105, 125, 123, 0.75));
                gc.fillRect(wx + 3, facadeY - 9, 16, 7);
            }
        }
    }

    private void drawBuildingSign(GraphicsContext gc, Building b,
                                  double x, double y, double w) {
        gc.setFont(Font.font("Arial", 12));
        gc.setFill(Color.rgb(239, 231, 204));
        String label = b.type;
        gc.fillText(label, x + Math.max(4, (w - label.length() * 7) / 2), y + 18);

        if (b.type.equals("HOSPITAL")) {
            gc.setFill(Color.rgb(180, 48, 48));
            gc.fillRect(x + w / 2 - 5, y + 28, 10, 28);
            gc.fillRect(x + w / 2 - 14, y + 37, 28, 10);
        } else if (b.type.equals("POLICE")) {
            gc.setFill(Color.GOLD);
            gc.fillOval(x + w / 2 - 12, y + 27, 24, 24);
            gc.setFill(Color.rgb(48, 59, 75));
            gc.fillText("P", x + w / 2 - 5, y + 45);
        } else if (b.type.equals("FIRE")) {
            gc.setFill(Color.ORANGERED);
            gc.fillRect(x + w / 2 - 9, y + 28, 18, 25);
        }
    }

    // ---------------- TREES ----------------

    private void drawTrees(GraphicsContext gc) {
        for (Tree tree : trees) {
            drawTree(gc, tree.x, tree.y, tree.variation, tree.size);
        }
    }

    private void drawTree(GraphicsContext gc, double x, double y,
                          int variation, double size) {
        gc.save();
        gc.translate(x, y);
        gc.scale(size, size);

        gc.setFill(Color.rgb(23, 30, 22, 0.42));
        gc.fillOval(3, 17, 38, 24);

        gc.setFill(Color.rgb(91, 66, 43));
        gc.fillRect(14, 12, 10, 23);

        gc.setStroke(Color.rgb(78, 57, 38));
        gc.setLineWidth(5);
        gc.strokeLine(19, 20, 7, 7);
        gc.strokeLine(19, 18, 31, 6);

        Color leaves;
        switch (variation) {
            case 0: leaves = Color.rgb(43, 72, 42); break;
            case 1: leaves = Color.rgb(58, 82, 46); break;
            case 2: leaves = Color.rgb(72, 84, 47); break;
            case 3: leaves = Color.rgb(49, 64, 41); break;
            default: leaves = Color.rgb(83, 91, 48); break;
        }

        gc.setFill(Color.rgb(29, 39, 27));
        gc.fillOval(0, 4, 39, 32);
        gc.setFill(leaves);
        gc.fillOval(2, 0, 30, 29);
        gc.fillOval(12, -5, 25, 27);
        gc.fillOval(-3, 9, 25, 22);

        gc.setFill(Color.rgb(119, 132, 73, 0.42));
        gc.fillOval(7, 5, 9, 7);
        gc.fillOval(22, 12, 7, 6);
        gc.restore();
    }

    // ---------------- GRASS DETAILS, BUSHES, ROCKS, LEAVES ----------------

    private void drawDecorations(GraphicsContext gc) {
        for (Decoration d : decorations) {
            gc.save();
            gc.translate(d.x, d.y);
            gc.scale(d.size, d.size);

            if (d.type == 0) {
                // Bush
                gc.setFill(Color.rgb(31, 54, 30, 0.8));
                gc.fillOval(0, 5, 25, 15);
                gc.setFill(Color.rgb(57, 83, 42));
                gc.fillOval(3, 0, 14, 14);
                gc.fillOval(12, 3, 16, 13);
            } else if (d.type == 1) {
                // Small stones
                gc.setFill(Color.rgb(91, 91, 78));
                gc.fillOval(2, 5, 12, 8);
                gc.setFill(Color.rgb(137, 132, 111, 0.7));
                gc.fillOval(4, 5, 5, 3);
            } else if (d.type == 2) {
                // Fallen leaves
                gc.setFill(Color.rgb(137, 91, 45, 0.85));
                gc.fillOval(1, 3, 5, 3);
                gc.fillOval(8, 7, 6, 3);
                gc.setFill(Color.rgb(165, 125, 58, 0.8));
                gc.fillOval(5, 0, 5, 3);
            } else {
                // Wild grass
                gc.setStroke(Color.rgb(126, 143, 75, 0.9));
                gc.setLineWidth(2);
                gc.strokeLine(4, 13, 1, 2);
                gc.strokeLine(7, 13, 8, 0);
                gc.strokeLine(10, 13, 15, 3);
            }
            gc.restore();
        }
    }

    // ---------------- ABANDONED CARS ----------------

    private void drawCars(GraphicsContext gc) {
        drawCar(gc, 720, 450, Color.rgb(99, 64, 54), 0);
        drawCar(gc, 1380, 1120, Color.rgb(73, 83, 89), 1);
        drawCar(gc, 2100, 530, Color.rgb(93, 91, 72), 0);
        drawCar(gc, 2800, 1700, Color.rgb(91, 57, 49), 1);
        drawCar(gc, 3300, 2300, Color.rgb(75, 79, 77), 0);
        drawCar(gc, 5900, 900, Color.rgb(91, 72, 55), 1);
        drawCar(gc, 6500, 4300, Color.rgb(68, 76, 76), 0);
    }

    private void drawCar(GraphicsContext gc, double x, double y,
                         Color color, int direction) {
        gc.save();
        gc.translate(x + 32, y + 20);
        if (direction == 1) gc.rotate(90);

        gc.setFill(Color.rgb(20, 22, 20, 0.5));
        gc.fillRoundRect(-34, -13, 72, 38, 9, 9);

        gc.setFill(Color.rgb(25, 25, 24));
        gc.fillRoundRect(-32, -16, 15, 11, 4, 4);
        gc.fillRoundRect(18, -16, 15, 11, 4, 4);
        gc.fillRoundRect(-32, 19, 15, 11, 4, 4);
        gc.fillRoundRect(18, 19, 15, 11, 4, 4);

        gc.setFill(color.darker());
        gc.fillRoundRect(-34, -12, 68, 31, 9, 9);
        gc.setFill(color);
        gc.fillRoundRect(-29, -9, 58, 24, 7, 7);

        gc.setFill(Color.rgb(35, 48, 52));
        gc.fillRoundRect(-18, -8, 36, 20, 5, 5);

        gc.setStroke(Color.rgb(92, 101, 97));
        gc.setLineWidth(2);
        gc.strokeLine(0, -7, 0, 11);

        gc.setStroke(Color.rgb(160, 160, 143));
        gc.setLineWidth(1);
        gc.strokeLine(-13, -5, -3, 3);
        gc.strokeLine(-3, 3, -9, 8);

        gc.setFill(Color.rgb(193, 176, 116));
        gc.fillRect(-31, -9, 4, 5);
        gc.fillRect(-31, 10, 4, 5);

        gc.setFill(Color.rgb(111, 62, 39));
        gc.fillOval(10, -5, 9, 5);
        gc.fillOval(-24, 9, 7, 4);
        gc.restore();
    }

    // ---------------- STREET LIGHTS ----------------

    private void drawStreetLights(GraphicsContext gc) {
        int[] columns = {19, 39, 59, 79, 99};

        for (int c : columns) {
            for (int r = 8; r < ROWS - 5; r += 12) {
                double x = c * TILE_SIZE - 15;
                double y = r * TILE_SIZE;

                gc.setStroke(Color.rgb(43, 45, 41));
                gc.setLineWidth(4);
                gc.strokeLine(x, y, x, y + 20);

                gc.setFill(Color.rgb(54, 56, 49));
                gc.fillOval(x - 5, y - 4, 11, 10);
                gc.setFill(Color.rgb(190, 164, 96));
                gc.fillOval(x - 3, y - 3, 7, 6);
            }
        }
    }
    public void drawStreetLightGlows(GraphicsContext gc,
                                     double cameraX, double cameraY) {

        int[] columns = {19, 39, 59, 79, 99};

        for (int c : columns) {
            for (int r = 8; r < ROWS - 5; r += 12) {

                double worldX = c * TILE_SIZE - 15;
                double worldY = r * TILE_SIZE;

                // Convert the streetlight position to screen coordinates.
                double screenX = worldX - cameraX;
                double screenY = worldY - cameraY;

                // Soft yellow light around the lamp.
                RadialGradient glow = new RadialGradient(
                        0, 0,
                        screenX, screenY,
                        75,
                        false,
                        CycleMethod.NO_CYCLE,
                        new Stop(0, Color.rgb(255, 210, 120, 0.35)),
                        new Stop(0.45, Color.rgb(255, 195, 100, 0.14)),
                        new Stop(1, Color.TRANSPARENT)
                );

                gc.setFill(glow);
                gc.fillOval(screenX - 75, screenY - 75, 150, 150);

                // Bright lamp itself.
                gc.setFill(Color.rgb(255, 230, 155));
                gc.fillOval(screenX - 4, screenY - 4, 8, 8);
            }
        }
    }

    // ---------------- EVACUATION ZONE ----------------

    private void drawExit(GraphicsContext gc) {
        double x = 3500;
        double y = 2700;

        gc.setFill(Color.rgb(33, 60, 42));
        gc.fillRoundRect(x, y, 180, 110, 12, 12);

        gc.setStroke(Color.LIMEGREEN);
        gc.setLineWidth(5);
        gc.strokeRoundRect(x, y, 180, 110, 12, 12);

        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 20));
        gc.fillText("EVACUATION", x + 12, y + 43);
        gc.fillText("ZONE", x + 65, y + 75);

        gc.setFill(Color.LIMEGREEN);
        gc.fillOval(x + 75, y + 82, 12, 12);
    }
}
