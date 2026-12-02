package pricehikealert;

/**
 * Main - starting point of PriceHikeAlert.
 * For now it runs a short demo of the data classes; the menus come in later steps.
 */
public class Main {

    public static void main(String[] args) {
        // Polymorphism: both objects are stored as "User", but each runs its own overridden methods.
        User[] users = new User[2];
        users[0] = new Owner("aminah", "owner123");
        users[1] = new Staff("ravi", "staff123");
        for (int i = 0; i < users.length; i++) {
            System.out.println(users[i] + " can manage pricing: " + users[i].canManagePricing()
                    + ", menu items: " + users[i].getMenuOptions().length);
        }

        // A custom exception being thrown and caught.
        Product milo = new Product("P001", "Milo 1kg", 32.90, 5);
        try {
            milo.removeStock(8);
        } catch (InsufficientStockException e) {
            System.out.println("Caught: " + e.getMessage());
        }

        CostAlert alert = new CostAlert(milo, 25.00, 28.50);
        System.out.printf("%s cost up %.1f%%%n", alert.getProduct().getName(), alert.getIncreasePercent());
    }
}
