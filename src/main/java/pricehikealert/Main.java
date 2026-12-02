package pricehikealert;

import pricehikealert.gui.LoginFrame;
import pricehikealert.gui.Theme;

/**
 * Main - starting point of PriceHikeAlert.
 * Builds the back-end objects (data, calculations, reports, AI) once, then opens
 * the Swing GUI. Run with the argument "console" (or run ConsoleMain) for the text menu.
 * Data files are in the "data" folder, reports in "reports", AI settings in config.txt.
 */
public class Main {

    public static void main(String[] args) {
        Store store = new Store(new FileManager("data"));
        ProfitAnalyzer analyzer = new ProfitAnalyzer(store);
        ReportGenerator reports = new ReportGenerator(store, analyzer, "reports");
        AIHelper ai = new AIHelper("config.txt");
        NegotiationAssistant assistant = new NegotiationAssistant(store, analyzer, ai, "ai_log.txt");

        if (args.length > 0 && args[0].equalsIgnoreCase("console")) {
            new ConsoleMenu(store, analyzer, reports, assistant).run();
        } else {
            Theme.install();
            new LoginFrame(store, analyzer, reports, assistant).setVisible(true);
        }
    }
}
