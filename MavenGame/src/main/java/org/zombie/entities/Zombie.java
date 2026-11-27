
package org.zombie.entities;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.effect.ColorAdjust;
import org.zombie.npc.Civilian;
import java.util.List;
import org.zombie.ImageAssets;
import org.zombie.world.CollisionManager;

import java.util.concurrent.ThreadLocalRandom;

public class Zombie {

    public enum Type {
        NORMAL, RUNNER, TANK
    }

    private double x;
    private double y;

    private final Type type;

    private int health;
    private final int maxHealth;
    private final double speed;
    private final double size;
    private final double attackDistance;

    private final double detectionRange = 380;
    // Hearing system
    private double noiseX;
    private double noiseY;
    private double investigateTimer = 0;
    // Idle wandering system
    private double wanderX;
    private double wanderY;
    private double wanderTimer = 0;
    private final double wanderSpeed = 18;

    private final double hearingRange = 700;

    private double attackTimer = 0;
    // Knockback system
    private double knockbackX = 0;
    private double knockbackY = 0;
    private double knockbackTimer = 0;
    private final double knockbackDuration = 0.18;
    // Visual attack animation
    private double attackAnimationTimer = 0;
    // Zombie death animation
    private boolean deathAnimationStarted = false;
    private double deathAnimationTimer = 0;
    private final double deathAnimationDuration = 0.65;
    // Civilian hunting and biting
    private final double civilianDetectionRange = 300;
    private double civilianAttackTimer = 0;
    private final double civilianAttackDistance = 28;
    private double facingAngle = 0;

    private final Image[] animationFrames = new Image[4];
    private int currentFrame = 0;
    private double animationTimer = 0;
    private final double frameDuration = 0.15;

    private boolean moving = false;

    private final ColorAdjust colorEffect = new ColorAdjust();

    public Zombie(double x, double y) {
        this(x, y, randomType());
    }

    public Zombie(double x, double y, Type type) {

        this.x = x;
        this.y = y;
        this.type = type;

        switch (type) {

            case NORMAL:
                maxHealth = 3;
                speed = 48;
                size = 32;
                attackDistance = 30;
                colorEffect.setSaturation(0);
                break;

            case RUNNER:
                maxHealth = 2;
                speed = 85;
                size = 29;
                attackDistance = 27;
                colorEffect.setHue(0.12);
                colorEffect.setSaturation(0.45);
                colorEffect.setBrightness(0.08);
                break;

            case TANK:
                maxHealth = 6;
                speed = 25;
                size = 40;
                attackDistance = 35;
                colorEffect.setSaturation(-0.45);
                colorEffect.setBrightness(-0.15);
                break;

            default:
                maxHealth = 3;
                speed = 48;
                size = 32;
                attackDistance = 30;
        }

        health = maxHealth;

        for (int i = 0; i < 4; i++) {
            animationFrames[i] = ImageAssets.load(
                    "/images/zombies/zombie_" + i + ".png"
            );
        }
    }

    private static Type randomType() {

        int choice = ThreadLocalRandom.current().nextInt(100);

        if (choice < 60) return Type.NORMAL;
        if (choice < 85) return Type.RUNNER;

        return Type.TANK;
    }
    // Different attack animation duration for each zombie type
    private void startAttackAnimation() {

        if (type == Type.RUNNER) {
            attackAnimationTimer = 0.22;
        } else if (type == Type.TANK) {
            attackAnimationTimer = 0.48;
        } else {
            attackAnimationTimer = 0.34;
        }
    }

    // Zombie movement, detection and attack

    // Zombie movement, detection, hearing and attack

    public boolean update(double delta, Player player,
                          List<Civilian> civilians,
                          CollisionManager collision) {

        double playerX = player.getX() + 11;
        double playerY = player.getY() + 13;

        double playerDX = playerX - x;
        double playerDY = playerY - y;

        double playerDistance = Math.sqrt(
                playerDX * playerDX + playerDY * playerDY
        );

        attackTimer -= delta;
        civilianAttackTimer -= delta;
        attackAnimationTimer = Math.max(
                0, attackAnimationTimer - delta
        );
        // Apply knockback movement
        if (knockbackTimer > 0) {

            knockbackTimer -= delta;

            double moveX = knockbackX * delta;
            double moveY = knockbackY * delta;

            double halfWidth = size * 0.28;
            double halfHeight = size * 0.30;

            if (collision.canMove(
                    x + moveX - halfWidth,
                    y - halfHeight,
                    halfWidth * 2,
                    halfHeight * 2)) {

                x += moveX;
            }

            if (collision.canMove(
                    x - halfWidth,
                    y + moveY - halfHeight,
                    halfWidth * 2,
                    halfHeight * 2)) {

                y += moveY;
            }
        }

        moving = false;

        // Check player visibility
        boolean canSeePlayer =
                playerDistance <= detectionRange &&
                        (collision.hasLineOfSight(x, y, playerX, playerY)
                                || collision.needsBridgeRoute(y, playerY));

        // Find the nearest visible civilian
        Civilian targetCivilian = null;
        double nearestCivilianDistance = civilianDetectionRange;

        for (Civilian civilian : civilians) {

            if (civilian.isDead()) {
                continue;
            }

            double civilianX = civilian.getX() + 11;
            double civilianY = civilian.getY() + 13;

            double dx = civilianX - x;
            double dy = civilianY - y;

            double distance = Math.sqrt(dx * dx + dy * dy);

            if (distance < nearestCivilianDistance &&
                    (collision.hasLineOfSight(
                            x, y, civilianX, civilianY)
                            || collision.needsBridgeRoute(y, civilianY))) {

                nearestCivilianDistance = distance;
                targetCivilian = civilian;
            }
        }

        // Priority 1: Chase and attack the player
        if (canSeePlayer) {

            investigateTimer = 0;

            if (playerDistance > 0.001) {
                facingAngle = Math.toDegrees(
                        Math.atan2(playerDY, playerDX)
                ) + 90;
            }

            if (playerDistance > attackDistance) {
                moveTowards(playerX, playerY, delta, collision);
            }

            if (playerDistance <= attackDistance &&
                    attackTimer <= 0) {

                attackTimer = 1.0;
                startAttackAnimation();

                updateAnimation(delta);
                return true;
            }
        }

        // Priority 2: Chase and bite a civilian
        else if (targetCivilian != null) {

            investigateTimer = 0;

            double civilianX = targetCivilian.getX() + 11;
            double civilianY = targetCivilian.getY() + 13;

            if (nearestCivilianDistance > 0.001) {
                facingAngle = Math.toDegrees(
                        Math.atan2(
                                civilianY - y,
                                civilianX - x
                        )
                ) + 90;
            }

            if (nearestCivilianDistance > civilianAttackDistance) {

                moveTowards(
                        civilianX,
                        civilianY,
                        delta,
                        collision
                );

            } else if (civilianAttackTimer <= 0) {

                // Bite the civilian
                targetCivilian.takeDamage(2);

                // Start infection only on the first successful bite
                targetCivilian.infect();

                civilianAttackTimer = 1.0;
                startAttackAnimation();
            }
        }

        // Priority 3: Investigate the last heard sound
        else if (investigateTimer > 0) {

            investigateTimer -= delta;

            double soundDX = noiseX - x;
            double soundDY = noiseY - y;

            double soundDistance = Math.sqrt(
                    soundDX * soundDX + soundDY * soundDY
            );

            if (soundDistance > 20) {

                facingAngle = Math.toDegrees(
                        Math.atan2(soundDY, soundDX)
                ) + 90;

                moveTowards(noiseX, noiseY, delta, collision);

            } else {
                investigateTimer = 0;
            }

            if (investigateTimer < 0) {
                investigateTimer = 0;
            }
        }

        // Priority 4: Wander around
        else {
            wander(delta, collision);
        }

        updateAnimation(delta);

        return false;
    }

    // Update zombie walking animation
    private void updateAnimation(double delta) {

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


    // Move zombie towards a target while checking collisions
    private void moveTowards(double targetX, double targetY,
                             double delta, CollisionManager collision) {
        // Route through a bridge when the target is across the river.
        if (collision.needsBridgeRoute(y, targetY)) {

            double bridgeX = collision.getBestBridgeX(x, targetX);

            // First reach the bridge, then cross toward the target.
            if (Math.abs(x - bridgeX) > 45) {
                targetX = bridgeX;
                targetY = collision.getRiverCenterY();
            } else {
                // Stay aligned with the bridge while crossing.
                targetX = bridgeX;
            }
        }

        double dx = targetX - x;
        double dy = targetY - y;

        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance <= 0.001) {
            return;
        }

        double moveX = (dx / distance) * speed * delta;
        double moveY = (dy / distance) * speed * delta;

        double halfWidth = size * 0.28;
        double halfHeight = size * 0.30;

        // Horizontal collision check
        if (collision.canMove(
                x + moveX - halfWidth,
                y - halfHeight,
                halfWidth * 2,
                halfHeight * 2)) {

            x += moveX;
            moving = true;
        }

        // Vertical collision check
        if (collision.canMove(
                x - halfWidth,
                y + moveY - halfHeight,
                halfWidth * 2,
                halfHeight * 2)) {

            y += moveY;
            moving = true;
        }
    }

    private void wander(double delta, CollisionManager collision) {

        wanderTimer -= delta;

        // Choose a new random direction
        if (wanderTimer <= 0) {

            ThreadLocalRandom random = ThreadLocalRandom.current();

            double angle = random.nextDouble(0, Math.PI * 2);

            wanderX = x + Math.cos(angle) * 100;
            wanderY = y + Math.sin(angle) * 100;

            wanderTimer = random.nextDouble(2, 5);
        }

        double dx = wanderX - x;
        double dy = wanderY - y;

        double distance = Math.sqrt(dx * dx + dy * dy);

        // Stop if the destination is reached
        if (distance < 10) {
            wanderTimer = 0;
            return;
        }

        double moveX = (dx / distance) * wanderSpeed * delta;
        double moveY = (dy / distance) * wanderSpeed * delta;

        double halfWidth = size * 0.28;
        double halfHeight = size * 0.30;

        if (collision.canMove(
                x + moveX - halfWidth,
                y - halfHeight,
                halfWidth * 2,
                halfHeight * 2)) {

            x += moveX;
            moving = true;
        }

        if (collision.canMove(
                x - halfWidth,
                y + moveY - halfHeight,
                halfWidth * 2,
                halfHeight * 2)) {

            y += moveY;
            moving = true;
        }

        if (moving) {
            facingAngle = Math.toDegrees(Math.atan2(dy, dx)) + 90;
        }
    }



    public void render(GraphicsContext gc) {
        gc.save();

        if (deathAnimationStarted) {
            double opacity = Math.max(
                    0,
                    1.0 - deathAnimationTimer / deathAnimationDuration
            );

            gc.setGlobalAlpha(opacity);
        }

        gc.setFill(Color.rgb(15, 20, 15, 0.65));

        gc.fillOval(
                x - size * 0.4,
                y + size * 0.2,
                size * 0.8,
                size * 0.4
        );

        gc.save();

        gc.translate(x, y);
        gc.rotate(facingAngle);
// Move the zombie slightly forward during an attack
        double attackLunge = attackAnimationTimer > 0 ? -5 : 0;

        Image currentImage = animationFrames[currentFrame];

        if (currentImage != null && !currentImage.isError()) {

            gc.setEffect(colorEffect);

            gc.drawImage(
                    currentImage,
                    -size / 2,
                    -size / 2 + attackLunge,
                    size,
                    size
            );

            gc.setEffect(null);

        } else {

            gc.setFill(Color.rgb(75, 115, 55));
            gc.fillRect(-size / 3, -size / 4,
                    size * 2 / 3, size * 0.8);

            gc.setFill(Color.rgb(105, 155, 70));
            gc.fillOval(-size / 3, -size / 2,
                    size * 2 / 3, size / 2);
        }

        gc.restore();
        // ---------------- ATTACK VISUAL EFFECT ----------------

        if (attackAnimationTimer > 0) {

            gc.save();

            gc.translate(x, y);
            gc.rotate(facingAngle);

            if (type == Type.TANK) {
                gc.setStroke(Color.ORANGERED);
            } else if (type == Type.RUNNER) {
                gc.setStroke(Color.YELLOW);
            } else {
                gc.setStroke(Color.RED);
            }

            gc.setLineWidth(3);

            // Three claw-swipe lines
            gc.strokeLine(
                    -size * 0.20, -size * 0.15,
                    -size * 0.55, -size * 0.55
            );

            gc.strokeLine(
                    0, -size * 0.20,
                    0, -size * 0.65
            );

            gc.strokeLine(
                    size * 0.20, -size * 0.15,
                    size * 0.55, -size * 0.55
            );

            gc.restore();
        }

        // Health bar
        double barWidth = size * 0.85;
        double healthRatio = Math.max(
                0, (double) health / maxHealth
        );

        gc.setFill(Color.DARKRED);
        gc.fillRect(
                x - barWidth / 2,
                y - size / 2 - 8,
                barWidth,
                4
        );

        gc.setFill(Color.LIMEGREEN);
        gc.fillRect(
                x - barWidth / 2,
                y - size / 2 - 8,
                barWidth * healthRatio,
                4
        );
        gc.restore();
    }
    public void startDeathAnimation() {
        if (!deathAnimationStarted) {
            deathAnimationStarted = true;
            deathAnimationTimer = 0;
        }
    }

    public void updateDeathAnimation(double delta) {
        if (deathAnimationStarted) {
            deathAnimationTimer += delta;
        }
    }

    public boolean isDeathAnimationFinished() {
        return deathAnimationTimer >= deathAnimationDuration;
    }

    public boolean isDying() {
        return deathAnimationStarted;
    }
    public void applyKnockback(double bulletX, double bulletY) {

        double dx = x - bulletX;
        double dy = y - bulletY;

        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance < 0.001) {
            return;
        }

        double force;

        if (type == Type.RUNNER) {
            force = 150;
        } else if (type == Type.TANK) {
            force = 45;
        } else {
            force = 100;
        }

        knockbackX = (dx / distance) * force;
        knockbackY = (dy / distance) * force;

        knockbackTimer = knockbackDuration;
    }
    public void takeDamage(int amount) {
        health = Math.max(0, health - amount);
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

    public Type getType() {
        return type;
    }
    public void hearNoise(double soundX, double soundY) {

        double dx = soundX - x;
        double dy = soundY - y;

        double distance = Math.sqrt(dx * dx + dy * dy);

        if (distance <= hearingRange) {

            noiseX = soundX;
            noiseY = soundY;

            investigateTimer = 8;
        }
    }
}
