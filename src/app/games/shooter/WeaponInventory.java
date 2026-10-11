package app.games.shooter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Quản lý danh mục vũ khí (Inventory) của người chơi theo nguyên lý Đa hình (Polymorphism) và OCP.
 * Đóng gói logic chuyển đổi súng xoay vòng, cập nhật thời gian hồi và kiểm tra trạng thái đạn dược.
 */
public class WeaponInventory {
    private final List<Weapon> weapons = new ArrayList<>();
    private int currentIndex = 0;

    public void addWeapon(Weapon weapon) {
        if (weapon != null) {
            weapons.add(weapon);
        }
    }

    public Weapon getCurrentWeapon() {
        if (weapons.isEmpty()) {
            return null;
        }
        return weapons.get(currentIndex);
    }

    public Weapon nextWeapon() {
        if (weapons.isEmpty()) {
            return null;
        }
        currentIndex = (currentIndex + 1) % weapons.size();
        return getCurrentWeapon();
    }

    public void update(double deltaTime) {
        for (Weapon weapon : weapons) {
            weapon.update(deltaTime);
        }
    }

    public boolean isAllOutOfAmmo() {
        if (weapons.isEmpty()) {
            return true;
        }
        for (Weapon weapon : weapons) {
            if (weapon.getCurrentAmmo() > 0 || weapon.isFiring()) {
                return false;
            }
        }
        return true;
    }

    public List<Weapon> getWeapons() {
        return Collections.unmodifiableList(weapons);
    }

    public int getWeaponCount() {
        return weapons.size();
    }

    public int getCurrentIndex() {
        return currentIndex;
    }
}
