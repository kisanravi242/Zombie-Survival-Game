
package org.zombie.entities;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

import org.zombie.ImageAssets;
import org.zombie.world.CollisionManager;

import java.util.Set;

public class Player {

    private double x = 500;
    private double y = 500;

    private final double width = 22;
    private final double height = 26;

    private final double speed = 175;
    private final double sprintSpeed = 280;

    private double mouseX;
    private double mouseY;

    private int health = 100;

    // Zombie knockback
    private double knockbackX = 0;
    private double knockbackY = 0;
    private double knockbackTimer = 0;
    private final double knockbackSpeed = 300;

    // Sprint and stamina
    private double stamina = 100;
    private final double maxStamina = 100;
    private final double staminaConsumption = 25;
    private final double staminaRecovery = 15;
    private boolean sprinting = false;

    // Walking animation
    private final Image[] animationFrames = new Image[4];

    private int currentFrame = 0;
    private double animationTimer = 0;
    private final double frameDuration = 0.12;

    private boolean moving = false;

    public Player() {

        for (int i = 0; i < 4; i++) {
            animationFrames[i] = ImageAssets.load(
                    "/images/player/player_" + i + ".png"
            );
        }
    }

    public void update(double delta, Set<String> keys,
                       CollisionManager collision) {

        double dx = 0;
        double dy = 0;

        if (keys.contains("W")) dy--;
        if (keys.contains("S")) dy++;
        if (keys.contains("A")) dx--;
        if (keys.contains("D")) dx++;

        if (dx != 0 && dy != 0) {
            dx *= 0.7071;
            dy *= 0.7071;
        }

        double oldX = x;
        double oldY = y;

        // Check whether player is trying to move
        boolean wantsToMove = (dx != 0 || dy != 0);

        // Sprint only when moving and Shift is pressed
        sprinting = wantsToMove
                && keys.contains("SHIFT")
                && stamina > 0;

        double currentSpeed = speed;

        if (sprinting) {
            currentSpeed = sprintSpeed;

            stamina -= staminaConsumption * delta;

            if (stamina < 0) {
                stamina = 0;
            }

            // Stop sprinting if stamina runs out
            if (stamina <= 0) {
                sprinting = false;
            }

        } else {

            // Recover stamina when not sprinting
            stamina += staminaRecovery * delta;

            if (stamina > maxStamina) {
                stamina = maxStamina;
            }
        }

        // Normal movement
        double nextX = x + dx * currentSpeed * delta;
        double nextY = y + dy * currentSpeed * delta;

        if (collision.canMove(nextX, y, width, height)) {
            x = nextX;
        }

        if (collision.canMove(x, nextY, width, height)) {
            y = nextY;
        }

        // Apply zombie knockback
        if (knockbackTimer > 0) {

            double pushTime = Math.min(delta, knockbackTimer);

            double pushX = knockbackX * knockbackSpeed * pushTime;
            double pushY = knockbackY * knockbackSpeed * pushTime;

            // Horizontal collision check
            if (collision.canMove(x + pushX, y, width, height)) {
                x += pushX;
            }

            // Vertical collision check
            if (collision.canMove(x, y + pushY, width, height)) {
                y += pushY;
            }

            knockbackTimer -= pushTime;

            if (knockbackTimer < 0) {
                knockbackTimer = 0;
            }
        }

        moving = (x != oldX || y != oldY);

        // Update animation
        if (moving) {

            animationTimer += delta;

            if (animationTimer >= frameDuration) {
                animationTimer = 0;
                currentFrame = (currentFrame + 1) % 4;
            }

        } else {

            currentFrame = 0;
            animationTimer = 0;
        }
    }

    public void render(GraphicsContext gc) {

        double centerX = x + width / 2;
        double centerY = y + height / 2;

        double angle = Math.atan2(
                mouseY - centerY,
                mouseX - centerX
        );

        gc.save();

        gc.translate(centerX, centerY);
        gc.rotate(Math.toDegrees(angle) + 90);

        Image currentImage = animationFrames[currentFrame];

        if (currentImage != null && !currentImage.isError()) {

            gc.drawImage(currentImage, -16, -16, 32, 32);

        } else {

            // Fallback character
            gc.setFill(Color.rgb(20, 20, 20));
            gc.fillOval(-12, -10, 24, 25);

            gc.setFill(Color.rgb(50, 140, 210));
            gc.fillRect(-11, -9, 22, 20);

            gc.setFill(Color.rgb(235, 185, 140));
            gc.fillOval(-6, -15, 12, 12);
        }

        gc.restore();

        // Aim indicator
        gc.setStroke(Color.DARKGRAY);
        gc.setLineWidth(4);

        gc.strokeLine(
                centerX,
                centerY,
                centerX + Math.cos(angle) * 20,
                centerY + Math.sin(angle) * 20
        );
    }

    public void setMousePosition(double x, double y) {
        mouseX = x;
        mouseY = y;
    }

    public void takeDamage(int amount) {
        health = Math.max(0, health - amount);
    }

    // Push player away from the attacking zombie
    public void applyKnockback(double attackerX, double attackerY) {

        double playerCenterX = x + width / 2;
        double playerCenterY = y + height / 2;

        double dx = playerCenterX - attackerX;
        double dy = playerCenterY - attackerY;

        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance > 0.001) {

            knockbackX = dx / distance;
            knockbackY = dy / distance;

            knockbackTimer = 0.18;
        }
    }

    public void heal(int amount) {
        health = Math.min(100, health + amount);
    }

    // Restore player position and health from a saved game
    public void restoreState(double savedX, double savedY, int savedHealth) {

        x = savedX;
        y = savedY;

        health = Math.max(0, Math.min(100, savedHealth));

        currentFrame = 0;
        animationTimer = 0;
        moving = false;
    }

    public int getHealth() {
        return health;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    // Stamina getters
    public double getStamina() {
        return stamina;
    }

    public double getMaxStamina() {
        return maxStamina;
    }

    public boolean isSprinting() {
        return sprinting;
    }
}
