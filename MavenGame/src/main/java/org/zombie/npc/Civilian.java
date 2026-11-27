
package org.zombie.npc;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import org.zombie.ImageAssets;
import org.zombie.world.CollisionManager;

public class Civilian {

    public enum Role {
        CIVILIAN,
        POLICE,
        DOCTOR,
        ENGINEER
    }

    private double x;
    private double y;

    private final Role role;

    private int health = 100;

    // Infection system (hidden from the screen)
    private boolean infected = false;
    private double infectionTimer = 0;

    // Same visual size as the player sprite
    private final double width = 22;
    private final double height = 26;

    // Player-style animation
    private final Image[] animationFrames = new Image[4];

    private int currentFrame = 0;
    private double animationTimer = 0;
    private final double frameDuration = 0.12;

    private double facingAngle = 0;

    // Movement
    private double targetX;
    private double targetY;

    private double moveSpeed = 25;
    private double moveTimer = 0;

    private boolean moving = false;

    public Civilian(double x, double y, Role role) {

        this.x = x;
        this.y = y;
        this.role = role;

        for (int i = 0; i < 4; i++) {
            animationFrames[i] = ImageAssets.load(
                    "/images/player/player_" + i + ".png"
            );
        }
    }

    public void update(double delta, CollisionManager collision) {

        // Hidden infection countdown
        if (infected) {
            infectionTimer -= delta;
        }

        moveTimer -= delta;

        if (moveTimer <= 0) {

            double angle = Math.random() * Math.PI * 2;
            double distance = 40 + Math.random() * 100;

            targetX = x + Math.cos(angle) * distance;
            targetY = y + Math.sin(angle) * distance;

            moveTimer = 2 + Math.random() * 3;
        }

        double dx = targetX - x;
        double dy = targetY - y;

        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < 3) {
            moving = false;
            currentFrame = 0;
            animationTimer = 0;
            return;
        }

        double step = moveSpeed * delta;

        double moveX = (dx / distance) * Math.min(step, distance);
        double moveY = (dy / distance) * Math.min(step, distance);

        boolean moved = false;

        if (collision.canMove(x + moveX, y, width, height)) {
            x += moveX;
            moved = true;
        }

        if (collision.canMove(x, y + moveY, width, height)) {
            y += moveY;
            moved = true;
        }

        moving = moved;

        if (moved) {

            facingAngle = Math.toDegrees(
                    Math.atan2(dy, dx)
            );

            animationTimer += delta;

            if (animationTimer >= frameDuration) {
                animationTimer = 0;
                currentFrame = (currentFrame + 1) % 4;
            }

        } else {
            moveTimer = 0;
            currentFrame = 0;
            animationTimer = 0;
        }
    }

    public void render(GraphicsContext gc) {

        double centerX = x + width / 2;
        double centerY = y + height / 2;

        gc.save();

        gc.translate(centerX, centerY);
        gc.rotate(facingAngle + 90);

        Image currentImage = animationFrames[currentFrame];

        if (currentImage != null && !currentImage.isError()) {

            gc.drawImage(currentImage, -16, -16, 32, 32);

        } else {

            // Player-style fallback character
            gc.setFill(Color.rgb(20, 20, 20));
            gc.fillOval(-12, -10, 24, 25);

            gc.setFill(Color.rgb(50, 140, 210));
            gc.fillRect(-11, -9, 22, 20);

            gc.setFill(Color.rgb(235, 185, 140));
            gc.fillOval(-6, -15, 12, 12);
        }

        gc.restore();

        // No infection indicator is drawn.
    }

    public void takeDamage(int damage) {
        health = Math.max(0, health - damage);
    }

    // Called when a zombie bites the civilian
    public void infect() {
        if (!infected && !isDead()) {
            infected = true;
            infectionTimer = 20;
        }
    }

    public boolean isInfected() {
        return infected;
    }

    // True when the hidden infection countdown finishes
    public boolean shouldTransform() {
        return infected && infectionTimer <= 0 && !isDead();
    }

    public boolean isDead() {
        return health <= 0;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public Role getRole() {
        return role;
    }
}
