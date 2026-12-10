package pricehikealert;

/**
 * User - the abstract parent class of every person who can log in.
 * Owner and Staff extend it and override the abstract methods,
 * so the rest of the program can treat both as a "User" (polymorphism).
 */
public abstract class User {

    /** Every menu item in the program. Staff sees the first STAFF_ITEMS, Owner sees all. */
    protected static final String[] ALL_MENU_ITEMS = {
        "Record a purchase",
        "Record a sale",
        "View stock",
        "Add a product",
        "Add a supplier",
        "Change selling price",
        "Set target margin and alert threshold",
        "View price-hike alerts",
        "View profit report",
        "Pricing simulation",
        "Ask AI about an alert",
        "View history (who did what)"
    };

    /** How many menu items (from the start of ALL_MENU_ITEMS) Staff may use. */
    protected static final int STAFF_ITEMS = 3;

    private String username;
    private String password;

    /** Creates a user with a login name and password. */
    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    /** Returns true if the given password matches this user's password. */
    public boolean checkPassword(String attempt) {
        return password.equals(attempt);
    }

    /** Returns a copy of every menu item in the program (used to show locked items too). */
    public static String[] getAllMenuItems() {
        String[] copy = new String[ALL_MENU_ITEMS.length];
        for (int i = 0; i < ALL_MENU_ITEMS.length; i++) {
            copy[i] = ALL_MENU_ITEMS[i];
        }
        return copy;
    }

    /** Returns the role name saved in users.txt, e.g. "OWNER" or "STAFF". */
    public abstract String getRole();

    /** Returns true if this user may change prices, target margin and alert threshold. */
    public abstract boolean canManagePricing();

    /** Returns the menu items this user is allowed to see, in order. */
    public abstract String[] getMenuOptions();

    @Override
    public String toString() {
        return username + " (" + getRole() + ")";
    }
}
