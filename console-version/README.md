# PriceHikeAlert - console version

The same Java back end as the main PriceHikeAlert project, with only the text menu (Scanner), so the code
is easy to read and everything runs in the terminal. No Swing and no web page.

## How to run

**NetBeans:** File > Open Project, choose this `console-version` folder, then Run (F6). The menu appears in the Output window.

**Terminal** (Java 17 or newer), from this folder:

```
javac -d out src/main/java/pricehikealert/*.java
java -cp out pricehikealert.Main
```

Log in as `owner` / `owner123` (all 12 menu items) or `staff` / `staff123` (purchase, sale, stock).

Check every business rule: `javac -d out src/main/java/pricehikealert/*.java src/test/java/pricehikealert/SelfCheck.java`
then `java -cp out pricehikealert.SelfCheck` (prints PASS/FAIL for each rule).

## Files

| Path | What it is |
|---|---|
| `src/main/java/pricehikealert/` | All back-end classes: User/Owner/Staff, Product, Supplier, records, Store, FileManager, ProfitAnalyzer, ReportGenerator, AIHelper, NegotiationAssistant, ConsoleMenu, the 6 custom exceptions |
| `data/*.txt` | The shop's data (format in `FILE_FORMATS.md`), saved after every change |
| `reports/` | Profit and alert reports, made by menu items 8 and 9 |
| `ai_log.txt` | Every AI reply (menu item 11) |
| `config.txt` | AI settings; copy `config.example.txt` and add the key. Without it, AI shows a fallback and everything else works |

This folder is made by `make-console-version.sh` in the main project; change the main project's back end and run it again.
