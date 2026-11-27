
package org.zombie;

import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.shape.FillRule;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.zombie.entities.HealthPickup;
import org.zombie.entities.Player;
import org.zombie.entities.Zombie;
import org.zombie.entities.Bullet;
import org.zombie.entities.BloodEffect;
import org.zombie.entities.AmmoPickup;
import org.zombie.world.GameMap;
import org.zombie.weapons.Weapon;
import org.zombie.npc.Civilian;

public class GamePanel extends Canvas {

    private final GameMap map;
    private final Player player;

    private double cameraX = 0;
    private double cameraY = 0;
    // Day and night darkness level (0 = day, 0.65 = night)
    private double nightOpacity = 0;
    // Flashlight
    private boolean flashlightOn = false;
    private double aimWorldX;
    private double aimWorldY;

    // Player damage flash
    private double damageFlashTimer = 0;
    private final double damageFlashDuration = 0.30;

    // Low-health warning pulse
    private double lowHealthPulseTime = 0;

    // Screen blood splatter
    private double bloodSplatterTimer = 0;
    private final double bloodSplatterDuration = 0.75;
    private double bloodSplatterIntensity = 0;

    private final double[] splatterX = new double[20];
    private final double[] splatterY = new double[20];
    private final double[] splatterSize = new double[20];

    public GamePanel(GameMap map, Player player) {

        super(960, 640);

        this.map = map;
        this.player = player;
        aimWorldX = player.getX() + 11 + 100;
        aimWorldY = player.getY() + 13;

        setOnMouseMoved(event ->
                updateMousePosition(event.getX(), event.getY()));

        setOnMouseDragged(event ->
                updateMousePosition(event.getX(), event.getY()));
    }

    private void updateMousePosition(double screenX, double screenY) {

        aimWorldX = screenX + cameraX;
        aimWorldY = screenY + cameraY;

        player.setMousePosition(
                aimWorldX,
                aimWorldY
        );
    }
    // Toggle flashlight
    public void toggleFlashlight() {
        flashlightOn = !flashlightOn;
    }

    // Check flashlight state
    public boolean isFlashlightOn() {
        return flashlightOn;
    }

    private void updateCamera() {

        double targetX = player.getX() + 11 - getWidth() / 2;
        double targetY = player.getY() + 13 - getHeight() / 2;

        cameraX = Math.max(0, Math.min(
                targetX,
                map.getWorldWidth() - getWidth()
        ));

        cameraY = Math.max(0, Math.min(
                targetY,
                map.getWorldHeight() - getHeight()
        ));
    }

    // Start the red damage flash
    public void triggerDamageFlash() {
        damageFlashTimer = damageFlashDuration;
    }

    // Update damage flash and low-health pulse
    public void updateDamageFlash(double delta) {

        if (damageFlashTimer > 0) {
            damageFlashTimer -= delta;

            if (damageFlashTimer < 0) {
                damageFlashTimer = 0;
            }
        }

        lowHealthPulseTime += delta;
    }

    // Trigger screen blood splatter
    public void triggerBloodSplatter(int currentHealth) {

        bloodSplatterTimer = bloodSplatterDuration;

        if (currentHealth <= 30) {
            bloodSplatterIntensity = 1.0;
        } else if (currentHealth <= 60) {
            bloodSplatterIntensity = 0.75;
        } else {
            bloodSplatterIntensity = 0.50;
        }

        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (int i = 0; i < splatterX.length; i++) {

            int side = random.nextInt(4);

            if (side == 0) {
                splatterX[i] = random.nextDouble(getWidth());
                splatterY[i] = random.nextDouble(0, 45);

            } else if (side == 1) {
                splatterX[i] = random.nextDouble(getWidth());
                splatterY[i] = getHeight() - random.nextDouble(0, 45);

            } else if (side == 2) {
                splatterX[i] = random.nextDouble(0, 45);
                splatterY[i] = random.nextDouble(getHeight());

            } else {
                splatterX[i] = getWidth() - random.nextDouble(0, 45);
                splatterY[i] = random.nextDouble(getHeight());
            }

            splatterSize[i] = random.nextDouble(5, 15);
        }
    }

    // Update blood splatter fading
    public void updateBloodSplatter(double delta) {

        if (bloodSplatterTimer > 0) {
            bloodSplatterTimer -= delta;

            if (bloodSplatterTimer < 0) {
                bloodSplatterTimer = 0;
            }
        }
    }

    // Draw blood around screen edges
    private void drawBloodSplatter(GraphicsContext gc) {

        if (bloodSplatterTimer <= 0) {
            return;
        }

        double alpha =
                (bloodSplatterTimer / bloodSplatterDuration)
                        * bloodSplatterIntensity;

        gc.save();

        gc.setFill(Color.rgb(125, 0, 0, alpha));

        for (int i = 0; i < splatterX.length; i++) {

            double size = splatterSize[i];

            gc.fillOval(
                    splatterX[i],
                    splatterY[i],
                    size,
                    size
            );

            gc.fillOval(
                    splatterX[i] + size * 0.4,
                    splatterY[i] + size * 0.7,
                    size * 0.45,
                    size * 1.2
            );
        }

        gc.restore();
    }

    // Draw low-health warning
    private void drawLowHealthWarning(GraphicsContext gc) {

        int health = player.getHealth();

        if (health > 30) {
            return;
        }

        double intensity = (30 - health) / 30.0;
        intensity = Math.max(0, Math.min(1, intensity));

        double pulse = 0.5 + 0.5 * Math.sin(lowHealthPulseTime * 5);

        double alpha = 0.12 + (intensity * 0.25 * pulse);

        gc.save();

        gc.setFill(Color.rgb(180, 0, 0, alpha));

        gc.fillRect(0, 0, getWidth(), 18);
        gc.fillRect(0, getHeight() - 18, getWidth(), 18);
        gc.fillRect(0, 0, 18, getHeight());
        gc.fillRect(getWidth() - 18, 0, 18, getHeight());

        gc.restore();
    }

    // Draw player stamina bar
    private void drawStaminaBar(GraphicsContext gc) {

        double barX = 25;
        double barY = 580;
        double barWidth = 200;
        double barHeight = 15;

        double stamina = player.getStamina();
        double maxStamina = player.getMaxStamina();

        double percentage = stamina / maxStamina;
        percentage = Math.max(0, Math.min(1, percentage));

        // Background
        gc.setFill(Color.rgb(0, 0, 0, 0.75));
        gc.fillRoundRect(
                barX, barY,
                barWidth, barHeight,
                8, 8
        );

        // Choose stamina color
        if (percentage > 0.60) {
            gc.setFill(Color.LIMEGREEN);
        } else if (percentage > 0.30) {
            gc.setFill(Color.YELLOW);
        } else {
            gc.setFill(Color.RED);
        }

        // Filled stamina
        gc.fillRoundRect(
                barX, barY,
                barWidth * percentage,
                barHeight,
                8, 8
        );

        // Label
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font(13));

        gc.fillText(
                "STAMINA  " + (int) (percentage * 100) + "%",
                barX,
                barY - 8
        );

        // Sprint indicator
        if (player.isSprinting()) {

            gc.setFill(Color.LIGHTGREEN);
            gc.setFont(Font.font(12));

            gc.fillText(
                    "SPRINTING",
                    barX + barWidth + 12,
                    barY + 13
            );
        }
    }

    private void drawMiniMap(
            GraphicsContext gc,
            List<Zombie> zombies,
            List<Civilian> civilians) {

        double mapX = getWidth() - 205;
        double mapY = 18;

        double mapWidth = 185;
        double mapHeight = 139;

        double worldWidth = map.getWorldWidth();
        double worldHeight = map.getWorldHeight();

        int cols = (int) (worldWidth / 32);
        int rows = (int) (worldHeight / 32);

        gc.save();

        // Minimap background
        gc.setFill(Color.rgb(8, 15, 12, 0.92));
        gc.fillRoundRect(
                mapX, mapY,
                mapWidth, mapHeight,
                12, 12
        );

        // Draw world terrain and obstacles
        int step = 4;

        double cellWidth = mapWidth * step / cols;
        double cellHeight = mapHeight * step / rows;

        for (int row = 0; row < rows; row += step) {

            for (int col = 0; col < cols; col += step) {

                if (map.isBlocked(col, row)) {
                    gc.setFill(Color.rgb(75, 65, 55));
                } else {
                    gc.setFill(Color.rgb(48, 85, 49));
                }

                gc.fillRect(
                        mapX + (double) col / cols * mapWidth,
                        mapY + (double) row / rows * mapHeight,
                        cellWidth + 0.5,
                        cellHeight + 0.5
                );
            }
        }

        // Draw zombies in red
        gc.setFill(Color.RED);

        for (Zombie zombie : zombies) {

            if (zombie.isDead()) {
                continue;
            }

            double x = mapX + zombie.getX() / worldWidth * mapWidth;
            double y = mapY + zombie.getY() / worldHeight * mapHeight;

            gc.fillOval(x - 2, y - 2, 4, 4);
        }

        // Draw civilians in yellow
        gc.setFill(Color.YELLOW);

        for (Civilian civilian : civilians) {

            if (civilian.isDead()) {
                continue;
            }

            double x = mapX + civilian.getX() / worldWidth * mapWidth;
            double y = mapY + civilian.getY() / worldHeight * mapHeight;

            gc.fillOval(x - 2, y - 2, 4, 4);
        }

        // Draw player in bright green
        double playerX =
                mapX + (player.getX() + 11) / worldWidth * mapWidth;

        double playerY =
                mapY + (player.getY() + 13) / worldHeight * mapHeight;

        gc.setFill(Color.LIMEGREEN);
        gc.fillOval(playerX - 4, playerY - 4, 8, 8);

        // Player marker outline
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(1.2);
        gc.strokeOval(playerX - 4, playerY - 4, 8, 8);

        // Minimap border
        gc.setStroke(Color.rgb(180, 200, 180));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(
                mapX, mapY,
                mapWidth, mapHeight,
                12, 12
        );

        // Minimap title
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font(10));
        gc.fillText("WORLD MAP", mapX + 8, mapY + 12);

        gc.restore();
    }
    // Set the darkness level from the day/night cycle
    public void setNightOpacity(double opacity) {
        nightOpacity = Math.max(0, Math.min(0.65, opacity));
    }

    // Set the darkness level from the day/night cycle
    // Draw nighttime darkness with directional flashlight

    private void drawNightOverlay(GraphicsContext gc) {

        if (nightOpacity <= 0) {
            return;
        }

        gc.save();

        double playerScreenX = player.getX() + 11 - cameraX;
        double playerScreenY = player.getY() + 13 - cameraY;

        if (!flashlightOn) {

            // Normal nighttime darkness
            gc.setFill(Color.rgb(5, 10, 35, nightOpacity));
            gc.fillRect(0, 0, getWidth(), getHeight());

        } else {

            // Direction from player towards mouse
            double dx = aimWorldX - (player.getX() + 11);
            double dy = aimWorldY - (player.getY() + 13);

            double angle = Math.atan2(dy, dx);

            double range = 520;
            double spread = Math.toRadians(30);

            double leftAngle = angle - spread;
            double rightAngle = angle + spread;

            double endLeftX =
                    playerScreenX + Math.cos(leftAngle) * range;

            double endLeftY =
                    playerScreenY + Math.sin(leftAngle) * range;

            double endRightX =
                    playerScreenX + Math.cos(rightAngle) * range;

            double endRightY =
                    playerScreenY + Math.sin(rightAngle) * range;

            // Darken the whole screen first
            gc.setFill(Color.rgb(5, 10, 35, nightOpacity));
            gc.fillRect(0, 0, getWidth(), getHeight());

            // Remove darkness inside the flashlight beam
            // Draw a visible flashlight beam
            gc.setGlobalBlendMode(javafx.scene.effect.BlendMode.SRC_OVER);

            gc.setFill(Color.rgb(255, 240, 170, 0.18));

            gc.beginPath();
            gc.moveTo(playerScreenX, playerScreenY);
            gc.lineTo(endLeftX, endLeftY);
            gc.lineTo(endRightX, endRightY);
            gc.closePath();
            gc.fill();

            gc.setGlobalBlendMode(javafx.scene.effect.BlendMode.SRC_OVER);

            // Draw a soft-looking light beam
            gc.setFill(Color.rgb(255, 245, 190, 0.12));

            gc.beginPath();
            gc.moveTo(playerScreenX, playerScreenY);
            gc.lineTo(endLeftX, endLeftY);
            gc.lineTo(endRightX, endRightY);
            gc.closePath();
            gc.fill();
        }

        gc.restore();
    }

    public void drawPauseOverlay() {

        GraphicsContext gc = getGraphicsContext2D();

        gc.save();

        // Dark transparent background
        gc.setFill(Color.rgb(0, 0, 0, 0.65));
        gc.fillRect(0, 0, getWidth(), getHeight());

        // PAUSED heading
        gc.setFill(Color.WHITE);
        gc.setFont(Font.font("Arial", 42));

        gc.fillText(
                "GAME PAUSED",
                getWidth() / 2 - 145,
                getHeight() / 2
        );

        // Resume instruction
        gc.setFill(Color.LIGHTGRAY);
        gc.setFont(Font.font("Arial", 17));

        gc.fillText(
                "Click RESUME to continue",
                getWidth() / 2 - 105,
                getHeight() / 2 + 40
        );

        gc.restore();
    }

    public double screenToWorldX(double screenX) {
        return screenX + cameraX;
    }

    public double screenToWorldY(double screenY) {
        return screenY + cameraY;
    }

    public void render(
            List<Zombie> zombies,
            List<Bullet> bullets,
            List<BloodEffect> effects,
            List<AmmoPickup> pickups,
            List<HealthPickup> healthPickups,
            List<Civilian> civilians,
            Weapon currentWeapon,
            boolean gameOver) {

        updateCamera();

        GraphicsContext gc = getGraphicsContext2D();

        // Clear screen
        gc.setFill(Color.BLACK);
        gc.fillRect(0, 0, getWidth(), getHeight());

        // Start camera drawing
        gc.save();
        gc.translate(-cameraX, -cameraY);

        // Draw map
        map.render(gc);

        // Draw ammunition pickups
        for (AmmoPickup pickup : pickups) {
            pickup.render(gc);
        }

        // Draw health kits
        for (HealthPickup pickup : healthPickups) {
            pickup.render(gc);
        }

        // Draw blood effects
        for (BloodEffect effect : effects) {
            effect.render(gc);
        }

        // Draw zombies
        for (Zombie zombie : zombies) {
            zombie.render(gc);
        }

        // Draw civilians
        for (Civilian civilian : civilians) {
            civilian.render(gc);
        }

        // Draw player
        player.render(gc);

        // Draw bullets
        for (Bullet bullet : bullets) {
            bullet.render(gc);
        }

        // Stop camera drawing
        gc.restore();
        // Nighttime darkness
        drawNightOverlay(gc);
        if (nightOpacity > 0) {
            map.drawStreetLightGlows(gc, cameraX, cameraY);
        }
        // Draw live minimap
        drawMiniMap(gc, zombies, civilians);

        // Red screen flash
        if (damageFlashTimer > 0) {

            double alpha =
                    0.35 * (damageFlashTimer / damageFlashDuration);

            gc.setFill(Color.rgb(255, 0, 0, alpha));

            gc.fillRect(
                    0, 0,
                    getWidth(),
                    getHeight()
            );
        }

        // Blood splatter
        drawBloodSplatter(gc);

        // Low-health warning
        drawLowHealthWarning(gc);

        // Stamina bar
        drawStaminaBar(gc);

        // Reload progress bar
        if (currentWeapon.isReloading()) {

            double progress =
                    1.0 - (currentWeapon.getReloadTimer() / 1.5);

            progress = Math.max(0, Math.min(1, progress));

            double barX = 350;
            double barY = 550;
            double barWidth = 260;
            double barHeight = 14;

            gc.setFill(Color.rgb(0, 0, 0, 0.75));

            gc.fillRoundRect(
                    barX, barY,
                    barWidth, barHeight, 8, 8
            );

            gc.setFill(Color.LIMEGREEN);

            gc.fillRoundRect(
                    barX, barY,
                    barWidth * progress,
                    barHeight, 8, 8
            );

            gc.setFill(Color.WHITE);
            gc.setFont(Font.font(15));

            gc.fillText(
                    "RELOADING...",
                    barX + 85,
                    barY - 12
            );
        }

        // Game Over screen
        if (gameOver) {

            gc.setFill(Color.rgb(0, 0, 0, 0.75));
            gc.fillRect(0, 0, getWidth(), getHeight());

            gc.setFill(Color.RED);
            gc.setFont(Font.font(48));
            gc.fillText("GAME OVER", 340, 300);

            gc.setFill(Color.WHITE);
            gc.setFont(Font.font(18));

            gc.fillText(
                    "You were eaten by zombies!",
                    350, 340
            );
        }
    }
}
