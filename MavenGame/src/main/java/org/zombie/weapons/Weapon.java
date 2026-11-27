
package org.zombie.weapons;

public class Weapon {

    private final String name;
    private final int damage;
    private final int pellets;
    private final double bulletSpeed;
    private final double spread;

    private int magazineAmmo;
    private int reserveAmmo;

    private final int magazineCapacity;
    private boolean reloading = false;
    private double reloadTimer = 0;

    public Weapon(String name, int damage, int magazineCapacity,
                  int pellets, double bulletSpeed, double spread) {

        this.name = name;
        this.damage = damage;
        this.magazineCapacity = magazineCapacity;
        this.magazineAmmo = magazineCapacity;
        this.reserveAmmo = magazineCapacity * 3;

        this.pellets = pellets;
        this.bulletSpeed = bulletSpeed;
        this.spread = spread;
    }

    public String getName() {
        return name;
    }

    public int getDamage() {
        return damage;
    }

    public int getAmmo() {
        return magazineAmmo;
    }

    public int getReserveAmmo() {
        return reserveAmmo;
    }

    public int getMagazineCapacity() {
        return magazineCapacity;
    }

    public int getPellets() {
        return pellets;
    }

    public double getBulletSpeed() {
        return bulletSpeed;
    }

    public double getSpread() {
        return spread;
    }

    public boolean useAmmo() {

        if (reloading || magazineAmmo <= 0) {
            return false;
        }

        magazineAmmo--;
        return true;
    }

    public void addAmmo(int amount) {
        reserveAmmo += amount;
    }

    public boolean startReload() {

        if (reloading ||
                magazineAmmo == magazineCapacity ||
                reserveAmmo <= 0) {
            return false;
        }

        reloading = true;
        reloadTimer = 1.5;

        return true;
    }

    public void updateReload(double delta) {

        if (!reloading) return;

        reloadTimer -= delta;

        if (reloadTimer <= 0) {

            int needed = magazineCapacity - magazineAmmo;
            int transferred = Math.min(needed, reserveAmmo);

            magazineAmmo += transferred;
            reserveAmmo -= transferred;

            reloading = false;
        }
    }

    public boolean isReloading() {
        return reloading;
    }

    public double getReloadTimer() {
        return Math.max(0, reloadTimer);
    }
}
