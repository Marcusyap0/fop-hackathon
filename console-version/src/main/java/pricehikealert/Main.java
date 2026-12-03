package pricehikealert;

/**
 * Main - starting point of the console version of PriceHikeAlert.
 * Builds the back-end objects (data, calculations, reports, AI) and runs the Scanner text menu.
 * Data files are in the "data" folder, reports in "reports", AI settings in config.txt.
 */
public class Main {

    public static void main(String[] args) {
        Store store = new Store(new FileManager("data"));
        ProfitAnalyzer analyzer = new ProfitAnalyzer(store);
        ReportGenerator reports = new ReportGenerator(store, analyzer, "reports");
        AIHelper ai = new AIHelper("config.txt");
        NegotiationAssistant assistant = new NegotiationAssistant(store, analyzer, ai, "ai_log.txt");
        new ConsoleMenu(store, analyzer, reports, assistant).run();
    }
}
