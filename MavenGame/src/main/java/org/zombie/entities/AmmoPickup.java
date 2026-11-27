
package org.zombie.entities;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class AmmoPickup {

    private final double x;
    private final double y;

    private final int weaponNumber;
    private final int ammoAmount;

    private boolean collected = false;

    public AmmoPickup(double x, double y,
                      int weaponNumber, int ammoAmount) {

        this.x = x;
        this.y = y;
        this.weaponNumber = weaponNumber;
        this.ammoAmount = ammoAmount;
    }

    public void render(GraphicsContext gc) {

        if (collected) {
            return;
        }

        gc.save();

        // Shadow
        gc.setFill(Color.rgb(0, 0, 0, 0.4));
        gc.fillOval(x + 3, y + 19, 28, 9);

        // Ammunition box
        gc.setFill(Color.DARKGREEN);
        gc.fillRoundRect(x, y, 34, 24, 5, 5);

        gc.setStroke(Color.LIGHTGREEN);
        gc.setLineWidth(2);
        gc.strokeRoundRect(x, y, 34, 24, 5, 5);

        // Ammunition symbol
        gc.setFill(Color.GOLD);
        gc.fillRect(x + 7, y + 5, 5, 14);
        gc.fillRect(x + 15, y + 5, 5, 14);
        gc.fillRect(x + 23, y + 5, 5, 14);

        gc.restore();
    }

    public boolean canCollect(double playerX, double playerY) {

        double distance = Math.hypot(
                playerX - (x + 17),
                playerY - (y + 12)
        );

        return !collected && distance < 45;
    }

    public void collect() {
        collected = true;
    }

    public boolean isCollected() {
        return collected;
    }

    public int getWeaponNumber() {
        return weaponNumber;
    }

    public int getAmmoAmount() {
        return ammoAmount;
    }
}
