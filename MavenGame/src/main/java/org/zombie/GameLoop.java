
package org.zombie;

import javafx.animation.AnimationTimer;
import javafx.scene.control.Label;

import org.zombie.entities.Player;
import org.zombie.entities.Zombie;
import org.zombie.entities.Bullet;
import org.zombie.entities.BloodEffect;
import org.zombie.entities.AmmoPickup;
import org.zombie.entities.HealthPickup;

import org.zombie.world.CollisionManager;
import org.zombie.weapons.Weapon;
import org.zombie.weapons.WeaponManager;
import org.zombie.npc.Civilian;
import java.util.ArrayList;

import java.util.List;
import java.util.Iterator;
import java.util.Set;
import java.util.Queue;
import java.util.ArrayDeque;
import java.util.concurrent.ThreadLocalRandom;

public class GameLoop extends AnimationTimer {

    private final Player player;
    private final CollisionManager collision;
    private final GamePanel panel;

    private final List<Zombie> zombies;
    private final List<Civilian> civilians = new ArrayList<>();
    private final List<Bullet> bullets;
    private final List<BloodEffect> effects;

    private final List<AmmoPickup> pickups;
    private final List<HealthPickup> healthPickups;

    private final WeaponManager weaponManager;

    private final Set<String> keys;

    private final Label healthLabel;
    private final Label ammoLabel;
    private final Label zombieLabel;
    private final Label waveLabel;

    private final Queue<Zombie> spawnQueue = new ArrayDeque<>();

    private int currentWave = 1;
    private int totalInWave = 0;

    private double spawnTimer = 0;
    private double breakTimer = -1;
    private int previousBulletCount = 0;

    private long lastTime = 0;
    private boolean paused = false;
    // Day and night cycle
    private double dayNightTimer = 0;

    private static final double DAY_DURATION = 240;
    private static final double SUNSET_DURATION = 30;
    private static final double NIGHT_DURATION = 180;
    private static final double SUNRISE_DURATION = 30;

    private static final double MAX_NIGHT_OPACITY = 0.65;

    public GameLoop(
            Player player,
            CollisionManager collision,
            GamePanel panel,
            Set<String> keys,
            List<Zombie> zombies,
            List<Bullet> bullets,
            List<BloodEffect> effects,
            List<AmmoPickup> pickups,
            List<HealthPickup> healthPickups,
            WeaponManager weaponManager,
            Label healthLabel,
            Label ammoLabel,
            Label zombieLabel,
            Label waveLabel) {

        this.player = player;
        this.collision = collision;
        this.panel = panel;
        this.keys = keys;

        this.zombies = zombies;
        this.bullets = bullets;
        this.effects = effects;

        this.pickups = pickups;
        this.healthPickups = healthPickups;

        this.weaponManager = weaponManager;

        this.healthLabel = healthLabel;
        this.ammoLabel = ammoLabel;
        this.zombieLabel = zombieLabel;
        this.waveLabel = waveLabel;

        prepareWave();
        spawnCivilians();
    }

    private void spawnCivilians() {

        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (int i = 0; i < 25; i++) {

            boolean placed = false;

            for (int attempt = 0; attempt < 1000; attempt++) {

                double angle = random.nextDouble(0, Math.PI * 2);
                double distance = random.nextDouble(300, 1600);

                double x = player.getX() + 11 + Math.cos(angle) * distance;
                double y = player.getY() + 13 + Math.sin(angle) * distance;

                if (x < 64 || y < 64 ||
                        x > collision.getWorldWidth() - 64 ||
                        y > collision.getWorldHeight() - 64) {
                    continue;
                }

                if (!collision.canMove(x, y, 32, 32)) {
                    continue;
                }

                boolean tooClose = false;

                for (Civilian existing : civilians) {
                    double dx = x - existing.getX();
                    double dy = y - existing.getY();

                    if (Math.sqrt(dx * dx + dy * dy) < 120) {
                        tooClose = true;
                        break;
                    }
                }

                if (!tooClose) {
                    Civilian.Role role =
                            Civilian.Role.values()[
                                    random.nextInt(Civilian.Role.values().length)
                                    ];

                    civilians.add(new Civilian(x, y, role));
                    placed = true;
                    break;
                }
            }

            if (!placed) {
                System.out.println("Could not place civilian " + i);
            }
        }
    }
    public void togglePaused() {

        paused = !paused;

        // Clear held movement keys
        keys.clear();
    }

    public boolean isPaused() {
        return paused;
    }



    private void prepareWave() {

        totalInWave = 12 + (currentWave - 1) * 5;
        spawnQueue.clear();

        for (int i = 0; i < totalInWave; i++) {

            double[] position = randomSpawnPosition();
            if (position[0] < 0) {
                continue;
            }

            Zombie.Type type = chooseZombieType();

            spawnQueue.add(
                    new Zombie(position[0], position[1], type)
            );
        }

        spawnTimer = 0;
        waveLabel.setText("WAVE: " + currentWave);
    }


    private Zombie.Type chooseZombieType() {

        int roll = ThreadLocalRandom.current().nextInt(100);

        int tankChance = Math.min(
                5 + (currentWave - 1) * 3, 30
        );

        int runnerChance = Math.min(
                15 + (currentWave - 1) * 3, 40
        );

        if (roll < tankChance) return Zombie.Type.TANK;

        if (roll < tankChance + runnerChance) {
            return Zombie.Type.RUNNER;
        }

        return Zombie.Type.NORMAL;
    }





    private double[] randomSpawnPosition() {

        ThreadLocalRandom random = ThreadLocalRandom.current();

        double playerX = player.getX() + 11;
        double playerY = player.getY() + 13;

        double worldWidth = collision.getWorldWidth();
        double worldHeight = collision.getWorldHeight();

        for (int i = 0; i < 5000; i++) {

            double x;
            double y;

            // 70% chance: spawn near a civilian
            if (!civilians.isEmpty() && random.nextDouble() < 0.70) {

                // Select a random civilian
                Civilian civilian = civilians.get(
                        random.nextInt(civilians.size())
                );

                // Random direction and distance from civilian
                double angle = random.nextDouble(0, Math.PI * 2);
                double distance = random.nextDouble(180, 450);

                x = civilian.getX() + 16
                        + Math.cos(angle) * distance - 16;

                y = civilian.getY() + 16
                        + Math.sin(angle) * distance - 16;

            } else {

                // 30% chance: spawn anywhere in the world
                x = random.nextDouble(64, worldWidth - 64);
                y = random.nextDouble(64, worldHeight - 64);
            }

            // Check distance from player
            double dx = x + 16 - playerX;
            double dy = y + 16 - playerY;

            double distanceFromPlayer = Math.sqrt(
                    dx * dx + dy * dy
            );

            if (distanceFromPlayer < 500) {
                continue;
            }

            // Check world boundaries
            if (x < 32 || y < 32 ||
                    x > worldWidth - 64 ||
                    y > worldHeight - 64) {
                continue;
            }

            // Avoid blocked areas
            if (!collision.canMove(x, y, 32, 32)) {
                continue;
            }

            return new double[]{x, y};
        }

        return new double[]{-1, -1};
    }




    private void updateSpawning(double delta) {

        if (spawnQueue.isEmpty()) return;

        spawnTimer -= delta;

        if (spawnTimer <= 0) {

            Zombie nextZombie = spawnQueue.poll();

            if (nextZombie != null) {
                zombies.add(nextZombie);
            }

            // Spawn a zombie every 0.8 seconds
            spawnTimer = 0.8;
        }
    }
    // Update the repeating day and night cycle
    private void updateDayNightCycle(double delta) {

        dayNightTimer += delta;

        double cycleDuration =
                DAY_DURATION +
                        SUNSET_DURATION +
                        NIGHT_DURATION +
                        SUNRISE_DURATION;

        double cycleTime = dayNightTimer % cycleDuration;

        double opacity = 0;

        // Day: normal daylight
        if (cycleTime < DAY_DURATION) {

            opacity = 0;

        }

        // Sunset: gradually become darker
        else if (cycleTime < DAY_DURATION + SUNSET_DURATION) {

            double sunsetTime = cycleTime - DAY_DURATION;

            opacity = (sunsetTime / SUNSET_DURATION)
                    * MAX_NIGHT_OPACITY;

        }

        // Night: maximum darkness
        else if (cycleTime < DAY_DURATION
                + SUNSET_DURATION + NIGHT_DURATION) {

            opacity = MAX_NIGHT_OPACITY;

        }

        // Sunrise: gradually become brighter
        else {

            double sunriseTime = cycleTime
                    - DAY_DURATION
                    - SUNSET_DURATION
                    - NIGHT_DURATION;

            opacity = MAX_NIGHT_OPACITY
                    * (1.0 - sunriseTime / SUNRISE_DURATION);
        }

        panel.setNightOpacity(opacity);
    }
    private void updateAmmoPickups() {

        for (AmmoPickup pickup : pickups) {

            if (pickup.canCollect(
                    player.getX() + 11,
                    player.getY() + 13)) {

                weaponManager.addAmmo(
                        pickup.getWeaponNumber(),
                        pickup.getAmmoAmount()
                );

                pickup.collect();

                if (pickup.getWeaponNumber()
                        == weaponManager.getCurrentWeaponNumber()) {

                    Weapon current = weaponManager.getCurrentWeapon();

                    ammoLabel.setText(
                            "AMMO: " + current.getAmmo() +
                                    " / " + current.getReserveAmmo()
                    );
                }
            }
        }
    }

    private void updateHealthPickups() {

        for (HealthPickup pickup : healthPickups) {

            if (pickup.canCollect(
                    player.getX() + 11,
                    player.getY() + 13)) {

                player.heal(pickup.getHealAmount());

                pickup.collect();

                healthLabel.setText(
                        "HEALTH: " + player.getHealth()
                );
            }
        }
    }

    // Random item drops when a zombie dies
    private void dropLoot(Zombie zombie) {

        ThreadLocalRandom random = ThreadLocalRandom.current();

        // 35% chance of dropping an item
        if (random.nextInt(100) >= 35) {
            return;
        }

        // Choose between ammunition and health
        int dropType = random.nextInt(100);

        if (dropType < 65) {

            // Ammunition drop
            int weaponNumber = random.nextInt(1, 4);

            int ammoAmount;

            if (weaponNumber == 1) {
                ammoAmount = 10;
            } else if (weaponNumber == 2) {
                ammoAmount = 4;
            } else {
                ammoAmount = 15;
            }

            pickups.add(new AmmoPickup(
                    zombie.getX(),
                    zombie.getY(),
                    weaponNumber,
                    ammoAmount
            ));

        } else {

            // Health drop
            healthPickups.add(new HealthPickup(
                    zombie.getX(),
                    zombie.getY(),
                    25
            ));
        }
    }

    @Override
    public void handle(long now) {


        if (lastTime == 0) {
            lastTime = now;
            return;
        }

        double delta = (now - lastTime) / 1_000_000_000.0;

        lastTime = now;

// Keep rendering the game, but stop gameplay updates
        if (paused) {

            panel.render(
                    zombies,
                    bullets,
                    effects,
                    pickups,
                    healthPickups,
                    civilians,
                    weaponManager.getCurrentWeapon(),
                    player.getHealth() <= 0
            );

            panel.drawPauseOverlay();

            return;
        }

        delta = Math.min(delta, 0.05);
        updateDayNightCycle(delta);

        if (player.getHealth() > 0) {
            panel.updateDamageFlash(delta);
            panel.updateBloodSplatter(delta);

            player.update(delta, keys, collision);
            // Update civilians
            // Update civilians and handle infection transformation
            Iterator<Civilian> civilianIterator = civilians.iterator();

            while (civilianIterator.hasNext()) {

                Civilian civilian = civilianIterator.next();

                civilian.update(delta, collision);

                // Remove dead civilians
                if (civilian.isDead()) {
                    civilianIterator.remove();
                    continue;
                }

                // Transform infected civilians when the hidden timer finishes
                if (civilian.shouldTransform()) {

                    zombies.add(new Zombie(
                            civilian.getX(),
                            civilian.getY(),
                            Zombie.Type.NORMAL
                    ));

                    civilianIterator.remove();
                }
            }

            updateSpawning(delta);

            updateAmmoPickups();
            updateHealthPickups();

            // Update weapon reloading
            weaponManager.updateReload(delta);

            Weapon currentWeapon = weaponManager.getCurrentWeapon();

            if (currentWeapon.isReloading()) {

                ammoLabel.setText("RELOADING...");

            } else {

                ammoLabel.setText(
                        "AMMO: " + currentWeapon.getAmmo() +
                                " / " + currentWeapon.getReserveAmmo()
                );
            }


            // Update zombies: chase player or civilians
            for (Zombie zombie : zombies) {

                if (zombie.isDying()) {
                    continue;
                }

                if (zombie.update(delta, player, civilians, collision)) {

                    player.takeDamage(10);

                    player.applyKnockback(
                            zombie.getX(),
                            zombie.getY()
                    );
                    panel.triggerDamageFlash();
                    panel.triggerBloodSplatter(player.getHealth());
                }
            }

// Detect newly fired bullets and alert nearby zombies
            if (bullets.size() > previousBulletCount) {

                double soundX = player.getX() + 11;
                double soundY = player.getY() + 13;

                for (Zombie zombie : zombies) {
                    zombie.hearNoise(soundX, soundY);
                }
            }

// Remember the current bullet count
            previousBulletCount = bullets.size();


            // Update bullets and detect zombie hits
            Iterator<Bullet> bulletIterator = bullets.iterator();

            while (bulletIterator.hasNext()) {

                Bullet bullet = bulletIterator.next();

                bullet.update(delta);

                if (!bullet.isActive()) {
                    bulletIterator.remove();
                    continue;
                }

                for (Zombie zombie : zombies) {

                    if (!zombie.isDead() && bullet.hits(zombie)) {

                        zombie.takeDamage(bullet.getDamage());
                        zombie.applyKnockback(
                                bullet.getX(),
                                bullet.getY()
                        );

                        effects.add(new BloodEffect(
                                zombie.getX(),
                                zombie.getY()
                        ));

                        bullet.deactivate();

                        break;
                    }
                }

                if (!bullet.isActive()) {
                    bulletIterator.remove();
                }
            }
        }

        // Remove dead zombies and generate their drops
        // Handle zombie death animations
        Iterator<Zombie> zombieIterator = zombies.iterator();

        while (zombieIterator.hasNext()) {

            Zombie zombie = zombieIterator.next();

            if (zombie.isDead()) {

                // Start death animation only once
                if (!zombie.isDying()) {

                    zombie.startDeathAnimation();

                    // Create blood splash
                    effects.add(new BloodEffect(
                            zombie.getX(),
                            zombie.getY()
                    ));

                    // Drop loot only once
                    dropLoot(zombie);
                }

                // Update fading animation
                zombie.updateDeathAnimation(delta);

                // Remove after animation finishes
                if (zombie.isDeathAnimationFinished()) {
                    zombieIterator.remove();
                }
            }
        }

        // Update blood effects
        Iterator<BloodEffect> effectIterator = effects.iterator();

        while (effectIterator.hasNext()) {

            BloodEffect effect = effectIterator.next();

            effect.update(delta);

            if (effect.isFinished()) {
                effectIterator.remove();
            }
        }

        // Wave management
        if (player.getHealth() > 0) {

            if (spawnQueue.isEmpty() && zombies.isEmpty()) {

                if (breakTimer < 0) {

                    breakTimer = 5;

                } else {

                    breakTimer -= delta;

                    if (breakTimer <= 0) {

                        currentWave++;

                        breakTimer = -1;

                        prepareWave();
                    }
                }
            }
        }

        // Update HUD
        healthLabel.setText(
                "HEALTH: " + player.getHealth()
        );

        zombieLabel.setText(
                "ZOMBIES: " + zombies.size()
        );

        if (breakTimer >= 0) {

            waveLabel.setText(
                    "NEXT WAVE IN: " +
                            (int) Math.ceil(breakTimer)
            );

        } else {

            waveLabel.setText(
                    "WAVE: " + currentWave +
                            " | REMAINING: " +
                            (zombies.size() + spawnQueue.size())
            );
        }

        if (player.getHealth() <= 0) {
            healthLabel.setText("HEALTH: 0");
        }

        // Render everything
        panel.render(
                zombies,
                bullets,
                effects,
                pickups,
                healthPickups,
                civilians,
                weaponManager.getCurrentWeapon(),
                player.getHealth() <= 0
        );
    }
}
