package pricehikealert;

/**
 * CostAlert - a product whose latest cost jumped above the alert threshold
 * compared with the average of its earlier purchases.
 * ProfitAnalyzer creates these; nothing is saved for them except the alert report.
 */
public class CostAlert {

    private Product product;
    private double previousAverageCost;
    private double latestCost;

    public CostAlert(Product product, double previousAverageCost, double latestCost) {
        this.product = product;
        this.previousAverageCost = previousAverageCost;
        this.latestCost = latestCost;
    }

    public Product getProduct() {
        return product;
    }

    public double getPreviousAverageCost() {
        return previousAverageCost;
    }

    public double getLatestCost() {
        return latestCost;
    }

    /** How much the cost went up, as a percentage of the earlier average. */
    public double getIncreasePercent() {
        return (latestCost - previousAverageCost) / previousAverageCost * 100;
    }
}
