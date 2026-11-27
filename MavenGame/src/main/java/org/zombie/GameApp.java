
package org.zombie;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.input.MouseButton;
import javafx.scene.input.KeyCode;
import javafx.geometry.Pos;
import javafx.stage.Stage;

import javafx.scene.control.Label;
import javafx.scene.control.Button;
import org.zombie.entities.AmmoPickup;
import org.zombie.entities.HealthPickup;
import org.zombie.entities.Player;
import org.zombie.entities.Zombie;
import org.zombie.entities.Bullet;
import org.zombie.entities.BloodEffect;

import org.zombie.world.GameMap;
import org.zombie.world.CollisionManager;

import org.zombie.weapons.Weapon;
import org.zombie.weapons.WeaponManager;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class GameApp extends Application {

    @Override
    public void start(Stage stage) {

        GameMap map = new GameMap();

        Player player = new Player();

        CollisionManager collision = new CollisionManager(map);

        GamePanel panel = new GamePanel(map, player);
        panel.setFocusTraversable(true);

        Set<String> keys = new HashSet<>();

        List<Zombie> zombies = new ArrayList<>();
        List<Bullet> bullets = new ArrayList<>();
        List<BloodEffect> effects = new ArrayList<>();
        List<AmmoPickup> pickups = new ArrayList<>();

        // Pistol ammunition
        pickups.add(new AmmoPickup(650, 500, 1, 15));

        // Shotgun ammunition
        pickups.add(new AmmoPickup(720, 500, 2, 6));

        // Assault rifle ammunition
        pickups.add(new AmmoPickup(790, 500, 3, 30));

        List<HealthPickup> healthPickups = new ArrayList<>();

        // Health kits
        healthPickups.add(new HealthPickup(650, 600, 25));
        healthPickups.add(new HealthPickup(800, 600, 50));
        healthPickups.add(new HealthPickup(950, 600, 35));

        WeaponManager weaponManager = new WeaponManager();

        // HUD labels
        Label health = new Label("HEALTH: 100");
        Label ammoLabel = new Label("AMMO: 30");
        Label zombieLabel = new Label("ZOMBIES: 0");
        Label weaponLabel = new Label("WEAPON: Pistol");
        Label waveLabel = new Label("WAVE: 1");
        Button pauseButton = new Button("PAUSE");

        pauseButton.setStyle(
                "-fx-background-color: #D97706;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 8 20 8 20;" +
                        "-fx-background-radius: 6;"
        );

        Label controls = new Label(
                "WASD: MOVE | MOUSE: AIM | CLICK: SHOOT | " +
                        "1/2/3: SWITCH | Q: PREVIOUS | R: RELOAD | F: FLASHLIGHT"
        );

        // Individual HUD styles
        styleHudLabel(health, "#7CFF9B");
        styleHudLabel(ammoLabel, "#FFD166");
        styleHudLabel(zombieLabel, "#FF985C");
        styleHudLabel(weaponLabel, "#62DDF5");
        styleHudLabel(waveLabel, "#FFF176");

        // First row: game statistics
        HBox statsRow = new HBox(12);

        statsRow.setAlignment(Pos.CENTER);
        statsRow.getChildren().addAll(
                health,
                ammoLabel,
                zombieLabel,
                weaponLabel,
                waveLabel
        );

        // Give every statistic equal space
        for (Label label : List.of(
                health, ammoLabel, zombieLabel, weaponLabel, waveLabel
        )) {
            label.setMaxWidth(Double.MAX_VALUE);
            label.setAlignment(Pos.CENTER);
            HBox.setHgrow(label, Priority.ALWAYS);
        }

        // Second row: controls
        controls.setTextFill(Color.LIGHTGRAY);
        controls.setStyle(
                "-fx-font-size: 11px;" +
                        "-fx-font-weight: bold;"
        );
        controls.setMaxWidth(Double.MAX_VALUE);
        controls.setAlignment(Pos.CENTER);

        // Complete HUD
        VBox hud = new VBox(9);

        hud.setAlignment(Pos.CENTER);
        hud.setStyle(
                "-fx-background-color: #111820;" +
                        "-fx-padding: 10 14 10 14;" +
                        "-fx-border-color: #303C48;" +
                        "-fx-border-width: 0 0 2 0;"
        );
        HBox controlsRow = new HBox(15);
        controlsRow.setAlignment(Pos.CENTER);
        controlsRow.getChildren().addAll(controls, pauseButton);

        hud.getChildren().addAll(statsRow, controlsRow);

        BorderPane root = new BorderPane();

        root.setTop(hud);
        root.setCenter(panel);
        root.setStyle("-fx-background-color: #101010;");

        Scene scene = new Scene(root);

        // Keyboard controls
        scene.setOnKeyPressed(event -> {

            KeyCode code = event.getCode();

            String key = code.getName().toUpperCase();

            keys.add(key);

            // Switch weapons using 1, 2 and 3
            int weaponNumber = 0;

            if (code == KeyCode.DIGIT1 || code == KeyCode.NUMPAD1) {
                weaponNumber = 1;
            }
            else if (code == KeyCode.DIGIT2 || code == KeyCode.NUMPAD2) {
                weaponNumber = 2;
            }
            else if (code == KeyCode.DIGIT3 || code == KeyCode.NUMPAD3) {
                weaponNumber = 3;
            }

            if (weaponNumber != 0) {

                if (weaponManager.switchWeapon(weaponNumber)) {

                    updateWeaponLabels(
                            weaponManager,
                            ammoLabel,
                            weaponLabel
                    );
                }
            }

            // Previous weapon using Q
            if (code == KeyCode.Q) {

                if (weaponManager.switchToPrevious()) {

                    updateWeaponLabels(
                            weaponManager,
                            ammoLabel,
                            weaponLabel
                    );
                }
            }

            // Reload using R
            if (code == KeyCode.R) // Toggle flashlight using F
                if (code == KeyCode.F) {
                    panel.toggleFlashlight();
                }

// Reload using R
            if (code == KeyCode.R) {

                if (weaponManager.reloadCurrentWeapon()) {

                    ammoLabel.setText("RELOADING...");

                } else {

                    Weapon weapon = weaponManager.getCurrentWeapon();

                    if (weapon.getAmmo() == weapon.getMagazineCapacity()) {
                        ammoLabel.setText("MAGAZINE FULL");

                    } else if (weapon.getReserveAmmo() <= 0) {
                        ammoLabel.setText("NO RESERVE AMMO");
                    }
                }
            }
        });

        scene.setOnKeyReleased(event ->
                keys.remove(event.getCode().getName().toUpperCase())
        );

        // Shooting
        panel.setOnMouseClicked(event -> {

            if (event.getButton() != MouseButton.PRIMARY ||
                    player.getHealth() <= 0) {
                return;
            }

            Weapon weapon = weaponManager.getCurrentWeapon();

            if (weapon.isReloading()) {
                ammoLabel.setText("RELOADING...");
                return;
            }

            if (!weapon.useAmmo()) {
                ammoLabel.setText("AMMO EMPTY - PRESS R");
                return;
            }

            double startX = player.getX() + 11;
            double startY = player.getY() + 13;

            double targetX = panel.screenToWorldX(event.getX());
            double targetY = panel.screenToWorldY(event.getY());

            double baseAngle = Math.atan2(
                    targetY - startY,
                    targetX - startX
            );

            int pellets = weapon.getPellets();

            for (int i = 0; i < pellets; i++) {

                double offset = 0;

                if (pellets > 1) {
                    offset = (i - (pellets - 1) / 2.0)
                            * weapon.getSpread();
                }

                double angle = baseAngle + offset;

                double shotTargetX =
                        startX + Math.cos(angle) * 500;

                double shotTargetY =
                        startY + Math.sin(angle) * 500;

                bullets.add(new Bullet(
                        startX,
                        startY,
                        shotTargetX,
                        shotTargetY,
                        weapon.getBulletSpeed(),
                        weapon.getDamage()
                ));
            }

            updateWeaponLabels(
                    weaponManager,
                    ammoLabel,
                    weaponLabel
            );
        });
        GameLoop loop = new GameLoop(
                player, collision, panel, keys,
                zombies, bullets, effects,
                pickups, healthPickups, weaponManager,
                health, ammoLabel, zombieLabel, waveLabel
        );

        stage.setTitle("Zombie Survival: The Last Escape");
        stage.setScene(scene);
        stage.setResizable(true);

// Make the game canvas fill the available screen
        panel.widthProperty().bind(scene.widthProperty());
        panel.heightProperty().bind(
                scene.heightProperty().subtract(hud.heightProperty())
        );

        stage.show();
        stage.setFullScreen(true);

        panel.requestFocus();

        loop.start();
        pauseButton.setOnAction(event -> {

            loop.togglePaused();

            if (loop.isPaused()) {
                pauseButton.setText("RESUME");
                pauseButton.setStyle(
                        "-fx-background-color: #16A34A;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-weight: bold;" +
                                "-fx-font-size: 13px;" +
                                "-fx-padding: 8 20 8 20;" +
                                "-fx-background-radius: 6;"
                );

                panel.setDisable(true);

            } else {
                pauseButton.setText("PAUSE");
                pauseButton.setStyle(
                        "-fx-background-color: #D97706;" +
                                "-fx-text-fill: white;" +
                                "-fx-font-weight: bold;" +
                                "-fx-font-size: 13px;" +
                                "-fx-padding: 8 20 8 20;" +
                                "-fx-background-radius: 6;"
                );

                panel.setDisable(false);
                panel.requestFocus();
            }
        });
    }

    private void styleHudLabel(Label label, String textColor) {

        label.setTextFill(Color.web(textColor));

        label.setStyle(
                "-fx-background-color: #202B35;" +
                        "-fx-padding: 9 5 9 5;" +
                        "-fx-background-radius: 6;" +
                        "-fx-font-size: 12px;" +
                        "-fx-font-weight: bold;"
        );
    }

    private void updateWeaponLabels(
            WeaponManager manager,
            Label ammoLabel,
            Label weaponLabel) {

        Weapon weapon = manager.getCurrentWeapon();

        weaponLabel.setText(
                "WEAPON: " + weapon.getName()
        );

        ammoLabel.setText(
                "AMMO: " + weapon.getAmmo() +
                        " / " + weapon.getReserveAmmo()
        );
    }

    public static void main(String[] args) {
        launch(args);
    }
}
