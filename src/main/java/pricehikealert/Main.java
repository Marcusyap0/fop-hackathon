package pricehikealert;

/**
 * Main - starting point of PriceHikeAlert.
 * Builds the back-end objects (data, calculations, reports, AI) once,
 * then hands them to the user interface.
 * Data files are in the "data" folder, reports in "reports", AI settings in config.txt.
 */
public class Main {

    public static void main(String[] args) {
        Store store = new Store(new FileManager("data"));
        ProfitAnalyzer analyzer = new ProfitAnalyzer(store);
        ReportGenerator reports = new ReportGenerator(store, analyzer, "reports");
        AIHelper ai = new AIHelper("config.txt");
        NegotiationAssistant assistant = new NegotiationAssistant(store, analyzer, ai, "ai_log.txt");

        ConsoleMenu menu = new ConsoleMenu(store, analyzer, reports, assistant);
        menu.run();
    }
}
