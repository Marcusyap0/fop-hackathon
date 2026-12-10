# PriceHikeAlert

WIX1002 FOP Hackathon - Track 5: Business & Productivity - SDG 8 (Decent Work and Economic Growth).

A Java program for small retail shops. Java works out which products are losing profit because a
supplier raised the price; AI explains the numbers in plain words and drafts a message to the supplier.

Project report: [PDF](Report/G04_T5_PriceHikeAlert_Report.pdf) / [Word](Report/G04_T5_PriceHikeAlert_Report.docx). Demo video: https://drive.google.com/file/d/1p87H6WeouJUECSpNRSqnsbcFPZ8ZbIM3/view?usp=sharing

All Java files in one folder: [`Java source code/`](Java%20source%20code/) (copy for reading; NetBeans uses `src/main/java`).

## How to run (NetBeans)

1. File > Open Project, choose this folder (it is a Maven project, no extra libraries).
2. Run the project (F6). `Main` starts the Java web server and opens http://localhost:8080 in your browser
   (if the browser does not open, open that address yourself). Type a username and password (there is no
   one-click login, so Staff cannot get into the Owner side). Demo accounts:
   - Owner: `owner` / `owner123` (all 12 features, including "View history": every login and change with
     the time and who did it, so a wrong delivery or price can be traced)
   - Staff: `staff` / `staff123` (purchase, sale, stock; Owner-only items are locked)
   - Home shows the extra money paid because of price hikes, the price hikes as a list with each product's
     cost trend, and the AI button. Purchases and sales are recorded with the Record button.
   - Typo protection: the Record page shows the last price paid, the supplier must be chosen every time,
     and Undo cancels a wrong record (stock goes back, and the history keeps both lines).
     The Owner can also cancel any recent purchase or sale from History.
   - When input is wrong, the message names the custom exception Java threw and caught, in small print.
3. Stop the program with the red Stop button in NetBeans (the server keeps running until then).
4. Text menu instead of the web page: right-click `ConsoleMain.java` > Run File.

The program reads and writes files relative to this folder, so always run it from here
(NetBeans does this by default). Java 17 or newer is needed.

## Console version (second project, terminal only)

`console-version/` is a separate NetBeans project with only the Java back end and the Scanner text menu
(no web page), so the code is short to read and everything runs in the terminal. Open that folder in
NetBeans and press F6, or see `console-version/README.md` to run it with `javac` / `java`. It is made from this
project's classes by `./make-console-version.sh`; run the script again after changing the back end.

## How the web page uses the Java back end

`pricehikealert.web.WebServer` uses Java's built-in `HttpServer` to serve the page in `web/` and answer its
requests under `/api/` by calling the back-end classes. The page only shows data and sends input; all rules and
calculations stay in Java.

Online it runs on Render from the `Dockerfile` (`render.yaml` sets it up). The API key is given to Render as the
environment variable `ILMU_API_KEY` and written into `config.txt` when the server starts; it is never in GitHub.
On the free plan the server sleeps after 15 idle minutes and starts again from the demo data. The Owner's
"Load demo data" button (under More on a phone, at the bottom of the sidebar on a computer, and it needs a second tap to confirm) restores the demo data at any time, and AI requests are limited
to 30 per hour to protect the API credit.

The look is a "route map": navy sidebar, yellow for the open page, red only for the chosen price hike (see `web/style.css` and `DESIGN.md`).

## Setting up the AI (for evaluators)

1. Copy `config.example.txt` to `config.txt` (same folder).
2. Replace `PASTE_YOUR_KEY_HERE` with an ILMU API key (create one at https://console.ilmu.ai/dashboard/keys).
3. Run the program, log in as `owner`, pick a price hike on Home and press "Draft supplier message".

`config.txt` is listed in `.gitignore` and is never uploaded. Without a key or internet the program still
runs: `AIHelper` throws `AIServiceException`, the page shows a ready-made fallback message, and every other
feature keeps working. Every AI reply shown to the user is appended to `ai_log.txt`.

## Folders and files

| Path | What it holds |
|---|---|
| `src/main/java/pricehikealert/` | Back end: data classes, rules, calculations, file I/O, AI, text menu |
| `src/main/java/pricehikealert/web/WebServer.java` | Connects the web page to the back end |
| `web/` | The web page (HTML, CSS, JavaScript): only shows data and sends input |
| `src/test/java/pricehikealert/SelfCheck.java` | Checks every rule with the demo data (prints PASS/FAIL) |
| `data/` | Saved data (`.txt`), loaded again when the program restarts |
| `reports/` | Profit and alert reports saved from the program |
| `ai_log.txt` | Every AI reply shown to the user |
| `FILE_FORMATS.md` | The format of every `.txt` file |

To put the demo data back after testing: `git checkout -- data`.
