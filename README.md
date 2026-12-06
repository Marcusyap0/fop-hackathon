# PriceHikeAlert

WIX1002 FOP Hackathon - Track 5: Business & Productivity - SDG 8 (Decent Work and Economic Growth).

A Java program for small retail shops. Java works out which products are losing profit because a
supplier raised the price; AI explains the numbers in plain words and drafts a message to the supplier.

## How to run (NetBeans)

1. File > Open Project, choose this folder (it is a Maven project, no extra libraries).
2. Run the project (F6). The login window opens; type a username and password (there is no one-click login,
   so Staff cannot get into the Owner side). Demo accounts:
   - Owner: `owner` / `owner123` (all 12 features, including "View history": every login and change with
     the time and who did it, so a wrong delivery or price can be traced)
   - Staff: `staff` / `staff123` (purchase, sale, stock; Owner-only items are locked)
   - Home shows the extra money paid because of price hikes, and one card per alert with its cost trend
     and the AI button. Purchases and sales are recorded on one Record page.
   - Typo protection: the Record page shows the last price paid, the supplier must be chosen every time,
     and "Undo last save" cancels a wrong record (stock goes back, and the history keeps both lines).
     On the web page the Owner can also cancel any recent purchase or sale from History.
3. Text menu instead of the GUI: right-click `ConsoleMain.java` > Run File.

The program reads and writes files relative to this folder, so always run it from here
(NetBeans does this by default). Java 17 or newer is needed.

## Console version (second project, terminal only)

`console-version/` is a separate NetBeans project with only the Java back end and the Scanner text menu
(no Swing, no web page), so the code is short to read and everything runs in the terminal. Open that folder in
NetBeans and press F6, or see `console-version/README.md` to run it with `javac` / `java`. It is made from this
project's classes by `./make-console-version.sh`; run the script again after changing the back end.

## Web version (same back end, in a browser)

`pricehikealert.web.WebServer` uses Java's built-in `HttpServer` to serve the page in `web/` and answer its
requests by calling the same back-end classes. The page only shows data and sends input; all rules and
calculations stay in Java. Run it locally: right-click `web/WebServer.java` > Run File, then open http://localhost:8080.

Online it runs on Render from the `Dockerfile` (`render.yaml` sets it up). The API key is given to Render as the
environment variable `ILMU_API_KEY` and written into `config.txt` when the server starts; it is never in GitHub.
On the free plan the server sleeps after 15 idle minutes and starts again from the demo data. The Owner's
"Reset demo data" button (under More on a phone, at the bottom of the sidebar on a computer, and it needs a second tap to confirm) restores the demo data at any time, and AI requests are limited
to 30 per hour to protect the API credit.

The web page uses a calm soft-cream and light-teal style (Archivo font, cream background, white cards, teal buttons, coral for the latest price rise; see `web/dreams.css`). The Swing GUI keeps its own navy + orange theme in `gui/Theme.java`.

## Setting up the AI (for evaluators)

1. Copy `config.example.txt` to `config.txt` (same folder).
2. Replace `PASTE_YOUR_KEY_HERE` with an ILMU API key (create one at https://console.ilmu.ai/dashboard/keys).
3. Run the program, log in as `owner`, open "Ask AI about an alert".

`config.txt` is listed in `.gitignore` and is never uploaded. Without a key or internet the program still
runs: `AIHelper` throws `AIServiceException`, the AI page shows a fallback message, and every other
feature keeps working. Every AI reply shown to the user is appended to `ai_log.txt`.

## Folders and files

| Path | What it holds |
|---|---|
| `src/main/java/pricehikealert/` | Back end: data classes, rules, calculations, file I/O, AI, text menu |
| `src/main/java/pricehikealert/gui/` | Swing GUI only; every action calls the back end |
| `src/test/java/pricehikealert/SelfCheck.java` | Checks every rule with the demo data (prints PASS/FAIL) |
| `data/` | Saved data (`.txt`), loaded again when the program restarts |
| `reports/` | Profit and alert reports saved from the program |
| `ai_log.txt` | Every AI reply shown to the user |
| `FILE_FORMATS.md` | The format of every `.txt` file |

To put the demo data back after testing: `git checkout -- data`.
