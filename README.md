# PriceHikeAlert

WIX1002 FOP Hackathon - Track 5: Business & Productivity - SDG 8 (Decent Work and Economic Growth).

A Java program for small retail shops. Java works out which products are losing profit because a
supplier raised the price; AI explains the numbers in plain words and drafts a message to the supplier.

## How to run (NetBeans)

1. File > Open Project, choose this folder (it is a Maven project, no extra libraries).
2. Run the project (F6). The login window opens.
   - Owner: `owner` / `owner123` (all 11 features)
   - Staff: `staff` / `staff123` (purchase, sale, stock; Owner-only items are locked)
3. Text menu instead of the GUI: right-click `ConsoleMain.java` > Run File.

The program reads and writes files relative to this folder, so always run it from here
(NetBeans does this by default). Java 17 or newer is needed.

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
