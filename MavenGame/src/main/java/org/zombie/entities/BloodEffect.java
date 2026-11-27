
package org.zombie.entities;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class BloodEffect {

    private final double x;
    private final double y;
    private double life = 0.4;

    public BloodEffect(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void update(double delta) {
        life -= delta;
    }

    public void render(GraphicsContext gc) {

        gc.setFill(Color.rgb(160, 15, 20, Math.max(0, life / 0.4)));

        gc.fillOval(x - 9, y - 5, 7, 7);
        gc.fillOval(x + 3, y - 7, 8, 8);
        gc.fillOval(x - 2, y + 2, 9, 7);
        gc.fillOval(x + 9, y + 4, 4, 4);
    }

    public boolean isFinished() {
        return life <= 0;
    }
}
