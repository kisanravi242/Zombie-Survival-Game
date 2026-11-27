
package org.zombie.weapons;

import java.util.HashMap;
import java.util.Map;

import org.zombie.structures.CustomStack;

public class WeaponManager {

    private final Map<Integer, Weapon> weapons = new HashMap<>();
    private final CustomStack<Integer> history = new CustomStack<>();

    private int currentWeapon = 1;

    public WeaponManager() {

        weapons.put(1, new Weapon(
                "Pistol", 1, 30, 1, 450, 0
        ));

        weapons.put(2, new Weapon(
                "Shotgun", 1, 12, 5, 380, 0.20
        ));

        weapons.put(3, new Weapon(
                "Assault Rifle", 1, 60, 1, 600, 0
        ));
    }

    public boolean switchWeapon(int number) {

        if (!weapons.containsKey(number)) {
            return false;
        }

        if (number == currentWeapon) {
            return true;
        }

        history.push(currentWeapon);
        currentWeapon = number;

        return true;
    }

    public boolean switchToPrevious() {

        if (history.isEmpty()) {
            return false;
        }

        currentWeapon = history.pop();
        return true;
    }

    public Weapon getCurrentWeapon() {
        return weapons.get(currentWeapon);
    }

    public int getCurrentWeaponNumber() {
        return currentWeapon;
    }

    public void addAmmo(int weaponNumber, int amount) {
        Weapon weapon = weapons.get(weaponNumber);

        if (weapon != null) {
            weapon.addAmmo(amount);
        }
    }

    public boolean reloadCurrentWeapon() {
        return getCurrentWeapon().startReload();
    }

    public void updateReload(double delta) {
        getCurrentWeapon().updateReload(delta);
    }
}
