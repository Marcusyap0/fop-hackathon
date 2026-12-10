package pricehikealert;

/**
 * Staff - a shop assistant. Can record purchases and sales and view stock,
 * but cannot change prices or settings.
 */
public class Staff extends User {

    public Staff(String username, String password) {
        super(username, password);
    }

    @Override
    public String getRole() {
        return "STAFF";
    }

    @Override
    public boolean canManagePricing() {
        return false;
    }

    /** Staff only sees the first STAFF_ITEMS menu items. */
    @Override
    public String[] getMenuOptions() {
        String[] options = new String[STAFF_ITEMS];
        for (int i = 0; i < STAFF_ITEMS; i++) {
            options[i] = ALL_MENU_ITEMS[i];
        }
        return options;
    }
}
