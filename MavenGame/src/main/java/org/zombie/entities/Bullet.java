
package org.zombie.entities;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Bullet {

    private double x;
    private double y;

    private double velocityX;
    private double velocityY;

    private final int damage;

    private double life = 1.5;
    private boolean active = true;

    public Bullet(double startX, double startY,
                  double targetX, double targetY,
                  double speed, int damage) {

        x = startX;
        y = startY;

        this.damage = damage;

        double dx = targetX - startX;
        double dy = targetY - startY;

        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance == 0) {
            distance = 1;
        }

        velocityX = (dx / distance) * speed;
        velocityY = (dy / distance) * speed;
    }

    public void update(double delta) {

        x += velocityX * delta;
        y += velocityY * delta;

        life -= delta;

        // Do not use the old screen boundaries.
        // The game world is larger than the window.
        if (life <= 0) {
            active = false;
        }
    }

    public void render(GraphicsContext gc) {

        // Bullet glow
        gc.setFill(Color.rgb(255, 100, 0, 0.5));
        gc.fillOval(x - 9, y - 9, 18, 18);

        // Bright bullet
        gc.setFill(Color.YELLOW);
        gc.fillOval(x - 5, y - 5, 10, 10);

        // Bullet centre
        gc.setFill(Color.WHITE);
        gc.fillOval(x - 2, y - 2, 4, 4);
    }

    public boolean hits(Zombie zombie) {

        double dx = x - zombie.getX();
        double dy = y - zombie.getY();

        return Math.sqrt(dx * dx + dy * dy) < 17;
    }

    public int getDamage() {
        return damage;
    }

    public void deactivate() {
        active = false;
    }

    public boolean isActive() {
        return active;
    }
    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}
