package pricehikealert;

/**
 * Owner - the shop owner. Can do everything Staff can do,
 * plus manage prices, margins, alerts, reports and the AI feature.
 */
public class Owner extends User {

    public Owner(String username, String password) {
        super(username, password);
    }

    @Override
    public String getRole() {
        return "OWNER";
    }

    @Override
    public boolean canManagePricing() {
        return true;
    }

    /** The Owner sees every menu item. */
    @Override
    public String[] getMenuOptions() {
        String[] options = new String[ALL_MENU_ITEMS.length];
        for (int i = 0; i < ALL_MENU_ITEMS.length; i++) {
            options[i] = ALL_MENU_ITEMS[i];
        }
        return options;
    }
}
