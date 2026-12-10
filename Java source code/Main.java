package pricehikealert;

import java.awt.Desktop;
import java.net.BindException;
import java.net.URI;
import pricehikealert.web.WebServer;

/**
 * Main - starting point of PriceHikeAlert.
 * Starts the web version (WebServer builds the back-end objects once) and opens it in the
 * browser at http://localhost:8080. Run with the argument "console" (or run ConsoleMain) for the text menu.
 * Data files are in the "data" folder, reports in "reports", AI settings in config.txt.
 */
public class Main {

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equalsIgnoreCase("console")) {
            FileManager files = new FileManager("data");
            Store store = new Store(files);
            if (files.getSkippedLines() > 0) {
                System.out.println("Skipped " + files.getSkippedLines() + " line(s) while loading:\n" + files.getSkipNotes());
            }
            ProfitAnalyzer analyzer = new ProfitAnalyzer(store);
            ReportGenerator reports = new ReportGenerator(store, analyzer, "reports");
            AIHelper ai = new AIHelper("config.txt");
            NegotiationAssistant assistant = new NegotiationAssistant(store, analyzer, ai, "ai_log.txt");
            new ConsoleMenu(store, analyzer, reports, assistant).run();
            return;
        }
        String port = System.getenv("PORT") != null ? System.getenv("PORT").trim() : "8080"; // same rule as WebServer
        try {
            WebServer.main(args);
        } catch (BindException e) {
            // The port is taken: the program is most likely already running, so just open the page again.
            System.out.println("Port " + port + " is already in use (is PriceHikeAlert already running?). Opening the page.");
        }
        String url = "http://localhost:" + port;
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            Desktop.getDesktop().browse(new URI(url));
        } else {
            System.out.println("Open " + url + " in your browser.");
        }
    }
}
