package pricehikealert;

/**
 * HistoryRecord - one line of the shop's history: who did what, and when.
 * Store adds one for every login and every change (purchase, sale, price, settings ...),
 * so the Owner can see who keyed in a wrong delivery or price.
 */
public class HistoryRecord {

    private String time;
    private String username;
    private String action;

    /** "|" and line breaks are replaced, so one record always stays one line in history.txt. */
    public HistoryRecord(String time, String username, String action) {
        this.time = clean(time);
        this.username = clean(username);
        this.action = clean(action);
    }

    private static String clean(String text) {
        return text.replace(FileManager.SEPARATOR, "/").replace("\n", " ").replace("\r", " ");
    }

    /** Date and time, e.g. "2026-12-03 14:05" (Malaysia time). */
    public String getTime() {
        return time;
    }

    public String getUsername() {
        return username;
    }

    /** What was done, e.g. "Purchase: 10 x Milo 1kg (P001) from S001 at RM26.00 each". */
    public String getAction() {
        return action;
    }
}
