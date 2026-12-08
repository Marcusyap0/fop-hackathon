package pricehikealert;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Scanner;

/**
 * FileManager - reads and writes every data file in the data folder.
 * Each line holds one object, with fields separated by "|".
 * The exact format of each file is documented in FILE_FORMATS.md.
 */
public class FileManager {

    public static final String SEPARATOR = "|";

    private String folder;
    /** Lines that could not be read during the last load (wrong format). */
    private int skippedLines = 0;
    private String skipNotes = "";

    /** Creates a FileManager that works inside the given folder, e.g. "data". */
    public FileManager(String folder) {
        this.folder = folder;
    }

    public int getSkippedLines() {
        return skippedLines;
    }

    /** Why the skipped lines were skipped: the exception name and message of each (up to 5). */
    public String getSkipNotes() {
        return skipNotes;
    }

    /** Counts a line that could not be loaded and keeps the reason, e.g. a DuplicateIdException. */
    private void skip(Exception e) {
        skippedLines++;
        if (skippedLines <= 5) {
            skipNotes = skipNotes + e.getClass().getSimpleName() + ": " + e.getMessage() + "\n";
        }
    }

    // ---------- loading ----------

    /**
     * Loads every data file into the store. A missing file is treated as empty.
     * A broken line is skipped and counted, so one bad line cannot crash the program.
     */
    public void loadAll(Store store) {
        skippedLines = 0;
        skipNotes = "";
        loadUsers(store);
        loadProducts(store);
        loadSuppliers(store);
        loadPurchases(store);
        loadSales(store);
        loadSettings(store);
        loadHistory(store);
    }

    private void loadHistory(Store store) {
        String[] lines = readLines("history.txt");
        for (int i = 0; i < lines.length; i++) {
            try {
                String[] f = splitLine(lines[i], 3);
                store.addHistoryRecord(new HistoryRecord(f[0], f[1], f[2]));
            } catch (Exception e) {
                skip(e);
            }
        }
    }

    private void loadUsers(Store store) {
        String[] lines = readLines("users.txt");
        for (int i = 0; i < lines.length; i++) {
            try {
                String[] f = splitLine(lines[i], 3);
                User user;
                if (f[0].equals("OWNER")) {
                    user = new Owner(f[1], f[2]);
                } else if (f[0].equals("STAFF")) {
                    user = new Staff(f[1], f[2]);
                } else {
                    throw new InvalidInputException("Unknown role: " + f[0]);
                }
                store.addUser(user);
            } catch (Exception e) {
                skip(e);
            }
        }
    }

    private void loadProducts(Store store) {
        String[] lines = readLines("products.txt");
        for (int i = 0; i < lines.length; i++) {
            try {
                String[] f = splitLine(lines[i], 4);
                store.addProduct(new Product(f[0], f[1], Double.parseDouble(f[2]), Integer.parseInt(f[3])));
            } catch (Exception e) {
                skip(e);
            }
        }
    }

    private void loadSuppliers(Store store) {
        String[] lines = readLines("suppliers.txt");
        for (int i = 0; i < lines.length; i++) {
            try {
                String[] f = splitLine(lines[i], 3);
                store.addSupplier(new Supplier(f[0], f[1], f[2]));
            } catch (Exception e) {
                skip(e);
            }
        }
    }

    private void loadPurchases(Store store) {
        String[] lines = readLines("purchases.txt");
        for (int i = 0; i < lines.length; i++) {
            try {
                String[] f = splitLine(lines[i], 5);
                store.addPurchaseRecord(new PurchaseRecord(f[0], f[1],
                        Integer.parseInt(f[2]), Double.parseDouble(f[3]), f[4]));
            } catch (Exception e) {
                skip(e);
            }
        }
    }

    private void loadSales(Store store) {
        String[] lines = readLines("sales.txt");
        for (int i = 0; i < lines.length; i++) {
            try {
                String[] f = splitLine(lines[i], 4);
                store.addSaleRecord(new SaleRecord(f[0], Integer.parseInt(f[1]),
                        Double.parseDouble(f[2]), f[3]));
            } catch (Exception e) {
                skip(e);
            }
        }
    }

    /** settings.txt has lines like "targetMargin=20". Unknown or broken lines are skipped. */
    private void loadSettings(Store store) {
        double target = store.getTargetMarginPercent();
        double threshold = store.getAlertThresholdPercent();
        String[] lines = readLines("settings.txt");
        for (int i = 0; i < lines.length; i++) {
            int equalsAt = lines[i].indexOf("=");
            try {
                if (equalsAt < 0) {
                    throw new InvalidInputException("No '=' in settings line");
                }
                String name = lines[i].substring(0, equalsAt).trim();
                double value = Double.parseDouble(lines[i].substring(equalsAt + 1).trim());
                if (name.equals("targetMargin")) {
                    target = value;
                } else if (name.equals("alertThreshold")) {
                    threshold = value;
                } else {
                    throw new InvalidInputException("Unknown setting: " + name);
                }
            } catch (Exception e) {
                skip(e);
            }
        }
        store.loadSettings(target, threshold);
    }

    // ---------- saving ----------

    /** Writes every data file from the store, replacing the old contents. */
    public void saveAll(Store store) throws IOException {
        String[] lines;

        lines = new String[store.getUserCount()];
        for (int i = 0; i < lines.length; i++) {
            User u = store.getUsers()[i];
            lines[i] = u.getRole() + SEPARATOR + u.getUsername() + SEPARATOR + u.getPassword();
        }
        writeLines("users.txt", lines);

        lines = new String[store.getProductCount()];
        for (int i = 0; i < lines.length; i++) {
            Product p = store.getProducts()[i];
            lines[i] = p.getId() + SEPARATOR + p.getName() + SEPARATOR
                    + p.getSellingPrice() + SEPARATOR + p.getStock();
        }
        writeLines("products.txt", lines);

        lines = new String[store.getSupplierCount()];
        for (int i = 0; i < lines.length; i++) {
            Supplier s = store.getSuppliers()[i];
            lines[i] = s.getId() + SEPARATOR + s.getName() + SEPARATOR + s.getContact();
        }
        writeLines("suppliers.txt", lines);

        lines = new String[store.getPurchaseCount()];
        for (int i = 0; i < lines.length; i++) {
            PurchaseRecord r = store.getPurchases()[i];
            lines[i] = r.getProductId() + SEPARATOR + r.getSupplierId() + SEPARATOR
                    + r.getQuantity() + SEPARATOR + r.getUnitCost() + SEPARATOR + r.getDate();
        }
        writeLines("purchases.txt", lines);

        lines = new String[store.getSaleCount()];
        for (int i = 0; i < lines.length; i++) {
            SaleRecord r = store.getSales()[i];
            lines[i] = r.getProductId() + SEPARATOR + r.getQuantity() + SEPARATOR
                    + r.getUnitPrice() + SEPARATOR + r.getDate();
        }
        writeLines("sales.txt", lines);

        lines = new String[2];
        lines[0] = "targetMargin=" + store.getTargetMarginPercent();
        lines[1] = "alertThreshold=" + store.getAlertThresholdPercent();
        writeLines("settings.txt", lines);

        lines = new String[store.getHistoryCount()];
        for (int i = 0; i < lines.length; i++) {
            HistoryRecord h = store.getHistoryRecords()[i];
            lines[i] = h.getTime() + SEPARATOR + h.getUsername() + SEPARATOR + h.getAction();
        }
        writeLines("history.txt", lines);
    }

    // ---------- small helpers ----------

    /**
     * Splits one line at "|" and checks it has exactly the expected number of fields.
     * "\\|" is needed because split() treats a plain "|" as a special symbol.
     */
    private String[] splitLine(String line, int expectedFields) throws InvalidInputException {
        String[] fields = line.split("\\|", -1);
        if (fields.length != expectedFields) {
            throw new InvalidInputException("Expected " + expectedFields + " fields but found "
                    + fields.length + ": " + line);
        }
        for (int i = 0; i < fields.length; i++) {
            fields[i] = fields[i].trim();
        }
        return fields;
    }

    /** Every data file name, used when copying the demo data. */
    public static final String[] DATA_FILES = {
        "users.txt", "products.txt", "suppliers.txt", "purchases.txt", "sales.txt", "settings.txt", "history.txt"
    };

    /** Copies every data file from another folder (e.g. the clean demo data) into this folder. */
    public void copyAllFrom(String otherFolder) throws IOException {
        for (int i = 0; i < DATA_FILES.length; i++) {
            writeLines(DATA_FILES[i], readFile(new File(otherFolder, DATA_FILES[i])));
        }
    }

    /** Reads all non-empty lines of a data file in this folder. */
    private String[] readLines(String fileName) {
        return readFile(new File(folder, fileName));
    }

    /** Reads all non-empty lines of a file (lines starting with # are comments). */
    private String[] readFile(File file) {
        if (!file.exists()) {
            return new String[0];
        }
        // First pass counts the lines so the array can be the right size.
        int count = 0;
        try {
            Scanner counter = new Scanner(file, "UTF-8");
            while (counter.hasNextLine()) {
                String line = counter.nextLine().trim();
                if (line.length() > 0 && !line.startsWith("#")) {
                    count++;
                }
            }
            counter.close();

            String[] lines = new String[count];
            Scanner reader = new Scanner(file, "UTF-8");
            int index = 0;
            while (reader.hasNextLine() && index < count) {
                String line = reader.nextLine().trim();
                if (line.length() > 0 && !line.startsWith("#")) {
                    lines[index] = line;
                    index++;
                }
            }
            reader.close();
            return lines;
        } catch (FileNotFoundException e) {
            return new String[0];
        }
    }

    /** Writes the lines to a file, creating the folder if needed. */
    private void writeLines(String fileName, String[] lines) throws IOException {
        File dir = new File(folder);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        PrintWriter writer = new PrintWriter(new File(folder, fileName), "UTF-8");
        for (int i = 0; i < lines.length; i++) {
            writer.println(lines[i]);
        }
        writer.close();
    }
}
