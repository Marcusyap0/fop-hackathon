# Text file formats

All data files are in `data/`, UTF-8, one record per line, fields separated by `|`.
Empty lines and lines starting with `#` are ignored. A line with the wrong number of fields
or a bad number is skipped (counted, never crashes the program). Names may not contain `|`.
Every file is rewritten after each change.

| File | Fields (in order) | Example line |
|---|---|---|
| `users.txt` | role (`OWNER` or `STAFF`), username, password | `OWNER\|owner\|owner123` |
| `products.txt` | product ID, name, selling price (RM), stock | `P001\|Milo 1kg\|32.9\|40` |
| `suppliers.txt` | supplier ID, name, contact | `S001\|Borong Jaya Trading\|012-3456789` |
| `purchases.txt` | product ID, supplier ID, quantity, unit cost (RM), date (yyyy-mm-dd) | `P001\|S001\|20\|28.5\|2026-11-25` |
| `sales.txt` | product ID, quantity, unit price (RM), date | `P001\|5\|32.9\|2026-11-26` |
| `settings.txt` | `name=value` lines: `targetMargin` (%), `alertThreshold` (%) | `targetMargin=20.0` |
| `history.txt` | time (yyyy-mm-dd hh:mm, Malaysia time), username, what was done; oldest first, at most 5000 lines (the oldest is dropped) | `2026-12-03 14:05\|staff\|Sale: 2 x Milo 1kg (P001) at RM32.90 each` |

Purchases and sales are kept in the order they happened: the last purchase of a product is its latest cost.

`demo-data/` holds a clean copy of the same files in the same formats (no `history.txt`, so a reset starts an empty
history whose first line is the reset itself). The Owner's "Reset demo data" (web version) copies it over `data/`.

## Output files

| File | Written by | Content |
|---|---|---|
| `reports/profit_report.txt` | "View profit report" > Save | One row per product: price, latest cost, margin, units sold, revenue; `! below target` flag |
| `reports/alert_report.txt` | "View price-hike alerts" > Save | Each alerted product: earlier average cost, latest cost, rise %, latest price from each supplier |
| `ai_log.txt` | Every AI reply shown | Header `=== date-time \| user \| product \| language ===`, then the full reply, then a blank line |
| `config.txt` | You (not in GitHub) | `apiUrl=...`, `model=...`, `key=...`, optional `maxCallsPerHour=30` |
