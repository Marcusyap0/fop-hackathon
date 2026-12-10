package pricehikealert;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * NegotiationAssistant - the program's one AI feature.
 * It turns a CostAlert (numbers already worked out by ProfitAnalyzer) into a prompt,
 * asks the AI through AIHelper, splits the reply into an explanation and a message
 * for the supplier, and logs every reply shown to the user in ai_log.txt.
 */
public class NegotiationAssistant {

    /** Languages the owner can pick for the supplier message (shown in menus). */
    public static final String[] LANGUAGES = {
        "Bahasa Melayu",
        "English",
        "Manglish (WhatsApp mix)"
    };

    /** How each language is described to the AI, in the same order as LANGUAGES. */
    private static final String[] LANGUAGE_INSTRUCTIONS = {
        "Malaysian Bahasa Melayu as used in Malaysia (not Indonesian: say 'boleh', 'kedai', 'harga', never 'bisa', 'toko', 'kamu')",
        "English",
        "casual Malaysian WhatsApp Manglish: mostly English sentences with a few Malay words mixed in (e.g. boss, boleh, sikit, lah, tolong), like a real Malaysian shop owner texting"
    };

    private Store store;
    private ProfitAnalyzer analyzer;
    private AIHelper ai;
    private String logPath;

    public NegotiationAssistant(Store store, ProfitAnalyzer analyzer, AIHelper ai, String logPath) {
        this.store = store;
        this.analyzer = analyzer;
        this.ai = ai;
        this.logPath = logPath;
    }

    /** Builds the prompt from the alert's numbers. All maths is done here in Java, not by the AI. */
    public String buildPrompt(CostAlert alert, int languageIndex) throws InvalidInputException {
        if (languageIndex < 0 || languageIndex >= LANGUAGES.length) {
            throw new InvalidInputException("Please choose a language from 1 to " + LANGUAGES.length + ".");
        }
        Product p = alert.getProduct();
        double price = p.getSellingPrice();
        double oldMargin = (price - alert.getPreviousAverageCost()) / price * 100;
        double newMargin = (price - alert.getLatestCost()) / price * 100;
        Supplier latestSupplier = findLatestSupplier(p.getId());

        String prompt = "You help the owner of a small Malaysian retail shop. "
                + "Use ONLY the numbers below; do not calculate new numbers.\n\n";
        prompt = prompt + "Product: " + p.getName() + "\n";
        prompt = prompt + String.format("Average cost of the previous purchases: RM%.2f%n", alert.getPreviousAverageCost());
        prompt = prompt + String.format("Latest cost: RM%.2f (up %.1f%%)%n", alert.getLatestCost(), alert.getIncreasePercent());
        if (latestSupplier != null) {
            prompt = prompt + "Supplier of the latest delivery: " + latestSupplier.getName() + "\n";
        }
        prompt = prompt + String.format("Selling price: RM%.2f%n", price);
        prompt = prompt + String.format("Profit margin went from %.1f%% to %.1f%% (owner's target: %.1f%%)%n",
                oldMargin, newMargin, store.getTargetMarginPercent());
        prompt = prompt + "Units sold so far: " + analyzer.getUnitsSold(p.getId()) + "\n";

        // Java decides whether a cheaper supplier exists, so the AI cannot invent one.
        PurchaseRecord cheapest = analyzer.getCheapestLatestPrice(p.getId());
        boolean cheaperElsewhere = cheapest != null && latestSupplier != null
                && !cheapest.getSupplierId().equalsIgnoreCase(latestSupplier.getId())
                && cheapest.getUnitCost() < alert.getLatestCost();
        if (cheaperElsewhere) {
            prompt = prompt + String.format("Another supplier's latest price for this product: RM%.2f (lower than the new cost)%n",
                    cheapest.getUnitCost());
        } else {
            prompt = prompt + "No other supplier has a lower price for this product. Do not mention other suppliers.\n";
        }

        String supplierName = (latestSupplier == null) ? "the supplier" : latestSupplier.getName();
        prompt = prompt + "\nReply in exactly this format and nothing else:\n"
                + "EXPLAIN: 2-3 short sentences in simple English telling the owner what happened to this product's profit.\n"
                + "MESSAGE: a short, polite WhatsApp message written BY the shop owner TO " + supplierName
                + ", asking them to keep or lower the price. Rules for the message: "
                + "start by greeting " + supplierName + " by name; "
                + "write the whole message in " + LANGUAGE_INSTRUCTIONS[languageIndex] + "; "
                + "use the Latin alphabet only (no Chinese or other scripts); "
                + "mention the old and new cost; "
                + "only if a lower price from another supplier is given above, mention that price politely, without naming that supplier; "
                + "never mention the shop's selling price, profit margin or target margin (that is private to the owner); "
                + "keep it friendly, as a regular customer who wants to keep ordering; at most 5 sentences.";
        return prompt;
    }

    /**
     * A ready-made supplier message, used when the AI is off or fails, so the owner is never left with
     * nothing to send. It is filled in by Java from the alert's numbers (no AI, so it is not written to the AI log).
     */
    public String buildTemplateMessage(CostAlert alert, int languageIndex) throws InvalidInputException {
        if (languageIndex < 0 || languageIndex >= LANGUAGES.length) {
            throw new InvalidInputException("Please choose a language from 1 to " + LANGUAGES.length + ".");
        }
        Supplier supplier = findLatestSupplier(alert.getProduct().getId());
        String name = (supplier == null) ? "" : " " + supplier.getName();
        String product = alert.getProduct().getName();
        String before = String.format("RM%.2f", alert.getPreviousAverageCost());
        String now = String.format("RM%.2f", alert.getLatestCost());
        if (languageIndex == 0) {
            return "Salam" + name + ", harga " + product + " naik dari sekitar " + before + " ke " + now
                    + " untuk penghantaran terakhir. Kami pelanggan tetap dan mahu terus membeli dengan anda. "
                    + "Boleh kekalkan atau turunkan sedikit harga ini? Terima kasih.";
        }
        if (languageIndex == 1) {
            return "Hi" + name + ", the price of " + product + " went up from about " + before + " to " + now
                    + " on the last delivery. We are a regular customer and would like to keep ordering from you. "
                    + "Could you keep or lower this price a little? Thank you.";
        }
        return "Hi" + name + ", the " + product + " price went up from about " + before + " to " + now
                + " for the last delivery leh. We always order from you and want to continue. "
                + "Can keep the old price or lower a bit ah? Thanks!";
    }

    /**
     * Asks the AI about one alert. Returns {explanation, supplierMessage}.
     * Throws AIServiceException if the AI cannot be used; the caller shows a fallback message.
     */
    public String[] explain(CostAlert alert, int languageIndex, User user)
            throws AIServiceException, InvalidInputException {
        String reply = send(buildPrompt(alert, languageIndex));
        return finishReply(alert, languageIndex, user, reply);
    }

    /** Sends a prompt built by buildPrompt to the AI (the slow, network part of explain). */
    public String send(String prompt) throws AIServiceException {
        return ai.ask(prompt);
    }

    /** Splits the AI's reply into {explanation, message} and saves it to ai_log.txt. */
    public String[] finishReply(CostAlert alert, int languageIndex, User user, String reply) {
        String[] parts = splitReply(reply);
        log(user, alert.getProduct(), LANGUAGES[languageIndex], reply);
        return parts;
    }

    /**
     * Splits "EXPLAIN: ... MESSAGE: ..." into two parts with indexOf and substring.
     * If the AI ignored the format, the whole reply becomes the explanation.
     */
    static String[] splitReply(String reply) {
        String[] parts = new String[2];
        int explainAt = reply.indexOf("EXPLAIN:");
        int messageAt = reply.indexOf("MESSAGE:");
        if (explainAt >= 0 && messageAt > explainAt) {
            parts[0] = reply.substring(explainAt + 8, messageAt).trim();
            parts[1] = reply.substring(messageAt + 8).trim();
        } else {
            parts[0] = reply.trim();
            parts[1] = "(The AI did not write a separate supplier message.)";
        }
        return parts;
    }

    /** Returns the supplier of the product's most recent purchase, or null. */
    private Supplier findLatestSupplier(String productId) {
        for (int i = store.getPurchaseCount() - 1; i >= 0; i--) {
            PurchaseRecord r = store.getPurchases()[i];
            if (r.getProductId().equalsIgnoreCase(productId)) {
                return store.findSupplier(r.getSupplierId());
            }
        }
        return null;
    }

    /** Adds one AI reply to the end of ai_log.txt. A logging problem never stops the program. */
    private void log(User user, Product product, String language, String reply) {
        try {
            PrintWriter writer = new PrintWriter(new FileWriter(logPath, true));
            writer.println("=== " + java.time.LocalDateTime.now().withNano(0) + " | " + user.getUsername()
                    + " | " + product.getId() + " " + product.getName() + " | " + language + " ===");
            writer.println(reply);
            writer.println();
            writer.close();
        } catch (IOException e) {
            System.err.println("Could not write to " + logPath + ": " + e.getMessage());
        }
    }
}
