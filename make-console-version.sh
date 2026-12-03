#!/bin/bash
# Builds console-version/: a second NetBeans project with only the Java back end and the text menu
# (no Swing, no web page). It copies the back-end classes from this project, so after changing the
# back end, run this script again: ./make-console-version.sh
set -e
cd "$(dirname "$0")"
OUT=console-version
SRC=src/main/java/pricehikealert

mkdir -p "$OUT/src/main/java/pricehikealert" "$OUT/src/test/java/pricehikealert" "$OUT/data"

# Every back-end class except Main (Main opens the Swing GUI; the console version has its own Main below).
for f in "$SRC"/*.java; do
    [ "$(basename "$f")" = "Main.java" ] && continue
    cp "$f" "$OUT/src/main/java/pricehikealert/"
done
cp src/test/java/pricehikealert/SelfCheck.java "$OUT/src/test/java/pricehikealert/"
cp demo-data/*.txt "$OUT/data/"
cp config.example.txt FILE_FORMATS.md "$OUT/"
[ -f config.txt ] && cp config.txt "$OUT/" # not in GitHub: .gitignore skips config.txt in every folder

cat > "$OUT/src/main/java/pricehikealert/Main.java" <<'JAVA'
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
JAVA

cat > "$OUT/pom.xml" <<'XML'
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0" xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>
    <groupId>my.um.fop</groupId>
    <artifactId>PriceHikeAlertConsole</artifactId>
    <version>1.0</version>
    <packaging>jar</packaging>
    <properties>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <maven.compiler.release>17</maven.compiler.release>
        <exec.mainClass>pricehikealert.Main</exec.mainClass>
    </properties>
</project>
XML

cat > "$OUT/README.md" <<'MD'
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
MD

echo "console-version/ is ready"
