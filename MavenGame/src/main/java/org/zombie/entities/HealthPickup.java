
package org.zombie.entities;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class HealthPickup {

    private final double x;
    private final double y;

    private final int healAmount;

    private boolean collected = false;

    public HealthPickup(double x, double y, int healAmount) {
        this.x = x;
        this.y = y;
        this.healAmount = healAmount;
    }

    public void render(GraphicsContext gc) {

        if (collected) return;

        gc.save();

        // Shadow
        gc.setFill(Color.rgb(0, 0, 0, 0.4));
        gc.fillOval(x + 3, y + 22, 30, 8);

        // Medical kit
        gc.setFill(Color.WHITE);
        gc.fillRoundRect(x, y, 36, 26, 5, 5);

        gc.setStroke(Color.LIGHTGRAY);
        gc.setLineWidth(2);
        gc.strokeRoundRect(x, y, 36, 26, 5, 5);

        // Red medical cross
        gc.setFill(Color.RED);
        gc.fillRect(x + 15, y + 5, 6, 16);
        gc.fillRect(x + 10, y + 10, 16, 6);

        gc.restore();
    }

    public boolean canCollect(double playerX, double playerY) {

        double distance = Math.hypot(
                playerX - (x + 18),
                playerY - (y + 13)
        );

        return !collected && distance < 45;
    }

    public void collect() {
        collected = true;
    }

    public boolean isCollected() {
        return collected;
    }

    public int getHealAmount() {
        return healAmount;
    }
}
