package pricehikealert;

/**
 * ProfitAnalyzer - does every calculation in the program with plain loops:
 * latest cost, profit margin, price-hike alerts, pricing simulation and
 * the latest price from each supplier. The AI never does any of this maths.
 */
public class ProfitAnalyzer {

    /** How many earlier purchases are averaged when checking for a price hike. */
    public static final int EARLIER_PURCHASES = 3;

    private Store store;

    public ProfitAnalyzer(Store store) {
        this.store = store;
    }

    /** Returns true if the product has at least one purchase record. */
    public boolean hasPurchases(String productId) {
        return getLatestCost(productId) > 0;
    }

    /**
     * Returns the unit cost of the most recent purchase of this product,
     * or 0 if it has never been bought. Searches from the newest record backwards.
     */
    public double getLatestCost(String productId) {
        PurchaseRecord[] purchases = store.getPurchases();
        for (int i = store.getPurchaseCount() - 1; i >= 0; i--) {
            if (purchases[i].getProductId().equalsIgnoreCase(productId)) {
                return purchases[i].getUnitCost();
            }
        }
        return 0;
    }

    /**
     * Profit margin in percent = (selling price - latest cost) / selling price x 100.
     * Throws InvalidInputException if the product has no purchase yet (no cost to compare).
     */
    public double getMarginPercent(Product product) throws InvalidInputException {
        double cost = getLatestCost(product.getId());
        if (cost <= 0) {
            throw new InvalidInputException(product.getName() + " has no purchase yet, so its cost is unknown.");
        }
        return (product.getSellingPrice() - cost) / product.getSellingPrice() * 100;
    }

    /** Returns true if the product's margin is below the owner's target margin. */
    public boolean isBelowTarget(Product product) throws InvalidInputException {
        return getMarginPercent(product) < store.getTargetMarginPercent();
    }

    /**
     * Checks one product for a price hike.
     * The latest cost is compared with the average of up to 3 purchases before it.
     * Returns a CostAlert if the rise is more than the alert threshold, otherwise null.
     * A product with fewer than 2 purchases can never be alerted.
     */
    public CostAlert checkForAlert(Product product) {
        PurchaseRecord[] purchases = store.getPurchases();
        double latestCost = 0;
        double earlierTotal = 0;
        int earlierCount = 0;
        boolean foundLatest = false;

        // Walk backwards: the first match is the latest, the next matches are the earlier ones.
        for (int i = store.getPurchaseCount() - 1; i >= 0 && earlierCount < EARLIER_PURCHASES; i--) {
            if (purchases[i].getProductId().equalsIgnoreCase(product.getId())) {
                if (!foundLatest) {
                    latestCost = purchases[i].getUnitCost();
                    foundLatest = true;
                } else {
                    earlierTotal = earlierTotal + purchases[i].getUnitCost();
                    earlierCount++;
                }
            }
        }

        if (earlierCount == 0) {
            return null;
        }
        double earlierAverage = earlierTotal / earlierCount;
        double increasePercent = (latestCost - earlierAverage) / earlierAverage * 100;
        if (increasePercent > store.getAlertThresholdPercent()) {
            return new CostAlert(product, earlierAverage, latestCost);
        }
        return null;
    }

    /** Returns every current price-hike alert, one per product, in product order. */
    public CostAlert[] getAllAlerts() {
        // First pass: count, so the array is exactly the right size.
        int count = 0;
        for (int i = 0; i < store.getProductCount(); i++) {
            if (checkForAlert(store.getProducts()[i]) != null) {
                count++;
            }
        }
        CostAlert[] alerts = new CostAlert[count];
        int index = 0;
        for (int i = 0; i < store.getProductCount(); i++) {
            CostAlert alert = checkForAlert(store.getProducts()[i]);
            if (alert != null) {
                alerts[index] = alert;
                index++;
            }
        }
        return alerts;
    }

    /**
     * Pricing simulation: the selling price needed to reach a target margin.
     * Selling price = cost / (1 - target margin).
     */
    public double suggestPrice(double cost, double targetMarginPercent) throws InvalidPriceException {
        if (cost <= 0) {
            throw new InvalidPriceException("Cost must be more than RM0.");
        }
        if (targetMarginPercent < 0 || targetMarginPercent >= 100) {
            throw new InvalidPriceException("Target margin must be from 0% to below 100%.");
        }
        return cost / (1 - targetMarginPercent / 100);
    }

    /**
     * For one product, returns the latest purchase from each supplier that has sold it to us,
     * so the owner can compare supplier prices. Suppliers who never supplied it are left out.
     */
    public PurchaseRecord[] getLatestPricePerSupplier(String productId) {
        PurchaseRecord[] latest = new PurchaseRecord[store.getSupplierCount()];
        int count = 0;
        for (int s = 0; s < store.getSupplierCount(); s++) {
            String supplierId = store.getSuppliers()[s].getId();
            for (int i = store.getPurchaseCount() - 1; i >= 0; i--) {
                PurchaseRecord record = store.getPurchases()[i];
                if (record.getProductId().equalsIgnoreCase(productId)
                        && record.getSupplierId().equalsIgnoreCase(supplierId)) {
                    latest[count] = record;
                    count++;
                    break; // newest one for this supplier found
                }
            }
        }
        PurchaseRecord[] result = new PurchaseRecord[count];
        for (int i = 0; i < count; i++) {
            result[i] = latest[i];
        }
        return result;
    }

    /** A short status for one product: "OK", "Below target", plus ", price hike" if alerted. */
    public String getStatus(Product product) {
        if (!hasPurchases(product.getId())) {
            return "No purchase yet";
        }
        String status;
        try {
            status = isBelowTarget(product) ? "Below target" : "OK";
        } catch (InvalidInputException e) {
            return "No purchase yet";
        }
        if (checkForAlert(product) != null) {
            status = status + ", price hike";
        }
        return status;
    }

    /** Returns the supplier record with the lowest latest price for this product, or null if never bought. */
    public PurchaseRecord getCheapestLatestPrice(String productId) {
        PurchaseRecord[] bySupplier = getLatestPricePerSupplier(productId);
        PurchaseRecord cheapest = null;
        for (int i = 0; i < bySupplier.length; i++) {
            if (cheapest == null || bySupplier[i].getUnitCost() < cheapest.getUnitCost()) {
                cheapest = bySupplier[i];
            }
        }
        return cheapest;
    }

    /** Total units of this product sold, from all sale records. */
    public int getUnitsSold(String productId) {
        int total = 0;
        for (int i = 0; i < store.getSaleCount(); i++) {
            if (store.getSales()[i].getProductId().equalsIgnoreCase(productId)) {
                total = total + store.getSales()[i].getQuantity();
            }
        }
        return total;
    }

    /** Total money received for this product, from all sale records. */
    public double getRevenue(String productId) {
        double total = 0;
        for (int i = 0; i < store.getSaleCount(); i++) {
            if (store.getSales()[i].getProductId().equalsIgnoreCase(productId)) {
                total = total + store.getSales()[i].getTotal();
            }
        }
        return total;
    }
}
