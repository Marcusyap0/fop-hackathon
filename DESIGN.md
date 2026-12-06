# Design: soft cream and light teal

The web look of PriceHikeAlert, chosen 2026-12-05 after DreamsPOS orange, with teammate feedback.
The layout follows a calm SaaS dashboard: cream ground, white cards with large corners, lime active nav,
soft status badges, and one coral colour for the latest price rise. Swing (gui/Theme.java) keeps its own look.

Files: `web/style.css` (structure and shared parts), `web/dreams.css` (this look, loaded after it),
`web/fonts/` (Archivo, self-hosted).

## Palette

| Role | Value | Use |
|------|-------|-----|
| Teal | `#1f7a6a` (hover `#186456`) | buttons, links, average line in the chart |
| Lime | `#d9f2a6` with text `#1c4d42` | active nav, counts, staff hero button |
| Coral | `#f07152` (text `#b83f1f`) | the latest delivery bar |
| Ground / card | `#f4f4ef` / `#fdfdfb` | page / cards |
| Text / muted | `#13211d` / `#5f6b66` | figures and headings / secondary |
| Danger | `#b91c1c` on `#fdecec` | rise, below target margin |
| Warning | `#a14a07` on `#fdf3d3` | low stock |
| Good | `#047857` on `#e6f6ee` | on target |

Every text colour above is 4.5:1 or more on its ground.

## Type

Archivo (variable), one family. Tabular figures for every number.

## Owner home

1. "Overview" and a welcome line with the number of price hikes.
2. Today at a glance: one card with four figures split by thin lines (extra paid, price hikes,
   below target, low stock), each with a soft badge saying what it counts; the settings
   (target margin, hike alert) sit in the card header with an Edit button.
3. Price hikes (left, wider): product pills, then the chosen hike: extra paid, supplier, date,
   units, margin, a bar chart of the deliveries with the earlier average as a tagged dashed line,
   then Draft supplier message, Adjust price and the message language on one row. The rise badge sits next to the big
   figure; no legend (the chart's Avg tag and "Latest" label say it) and no hint line under the title.
4. Needs action (right): low stock rows with the count in amber text (Record purchase) and products below target
   with the margin in a red badge, the furthest below first, each with the price that gets it back to target (Change price).

Every figure comes from Java, including the gap to target, the fix price and the sort order.

## Sidebar (computer)

Record, Home, Stock, then Daily work, Reports, Settings. Reset demo data sits under Settings and needs a second tap.

## Do not

- Pills under figures that only describe them (use plain muted text; a badge means a status).
- Pastel filled blocks or icon tiles for list rows (Needs action is plain rows split by hairlines;
  the only colour is the figure that needs fixing).
- One radius on everything: cards 12px, buttons, chips and product pills 8px, chart bars 4px.
- Letter-avatar tiles next to names. There are no product photos; show the name only.
- Solid colour figure tiles, gradients, glows, emoji icons.
- A second Record button on the home page (the sidebar and tab bar already have one).
- Recompute any number in JS.
