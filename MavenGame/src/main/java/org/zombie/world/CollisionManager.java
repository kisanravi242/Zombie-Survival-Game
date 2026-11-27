
package org.zombie.world;

public class CollisionManager {

    private final GameMap map;

    public CollisionManager(GameMap map) {
        this.map = map;
    }

    // Checks the character's complete body
    public boolean canMove(double x, double y,
                           double width, double height) {

        double step = 6;

        for (double px = x; px <= x + width; px += step) {

            if (isBlockedAt(px, y)
                    || isBlockedAt(px, y + height)) {
                return false;
            }
        }

        for (double py = y; py <= y + height; py += step) {

            if (isBlockedAt(x, py)
                    || isBlockedAt(x + width, py)) {
                return false;
            }
        }

        return true;
    }

    public boolean isBlockedAt(double x, double y) {
        return map.isBlockedAtWorld(x, y);
    }

    // Checks obstacles between zombie and player
    public boolean hasLineOfSight(double x1, double y1,
                                  double x2, double y2) {

        double dx = x2 - x1;
        double dy = y2 - y1;

        double distance = Math.sqrt(dx * dx + dy * dy);

        int steps = Math.max(1, (int) (distance / 6));

        for (int i = 1; i < steps; i++) {

            double t = (double) i / steps;

            double px = x1 + dx * t;
            double py = y1 + dy * t;

            if (isBlockedAt(px, py)) {
                return false;
            }
        }

        return true;
    }
    public int getWorldWidth() {
        return map.getWorldWidth();
    }

    public int getWorldHeight() {
        return map.getWorldHeight();
    }
    // ---------------- BRIDGE ROUTING ----------------

    public boolean needsBridgeRoute(double currentY, double targetY) {
        return map.needsBridgeRoute(currentY, targetY);
    }

    public double getBestBridgeX(double currentX, double targetX) {
        return map.getBestBridgeX(currentX, targetX);
    }

    public double getRiverCenterY() {
        return map.getRiverCenterY();
    }
}
