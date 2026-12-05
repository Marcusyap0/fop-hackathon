# Design: DreamsPOS style

The web look of PriceHikeAlert, chosen 2026-12-05 (after trying Ringgit Note in purple and teal).
It follows the style of the DreamsPOS Figma kit: white shell, warm orange actions, solid coloured
figure tiles. Swing (gui/Theme.java) keeps its own look.

Files: `web/style.css` (structure and shared parts), `web/dreams.css` (this look, loaded after it),
`web/fonts/` (Archivo, self-hosted).

## Palette

| Role | Value | Use |
|------|-------|-----|
| Orange | `#e8650c` (hover `#cf5708`) | primary buttons, active nav, the "extra paid" tile, staff hero |
| Navy | `#092c4c` | "Price hikes" tile, secondary button on the hero |
| Teal | `#0e9384` | "Below target margin" tile |
| Blue | `#155eef` | "Low stock" tile |
| Ground / card | `#f7f7f8` / `#fff` | page / cards |
| Text / muted | `#212b36` / `#6b7280` | body / secondary |

## Type

Archivo (variable), one family. Tabular figures for every number.

## Owner home

1. Welcome line with the number of price hikes, and a Record purchase button.
2. A low-stock strip when something is running low.
3. Four solid tiles (extra paid, price hikes, below target, low stock); each opens its page.
4. Four small white figure cards (products, units, target margin, alert threshold).
5. Three short lists side by side: price hikes, low stock, below target.
6. The chosen hike: chart on the left, figures and the Draft message button on the right
   (stacked on a phone).

## Do not

- Letter-avatar tiles (M, B, T) next to names. There are no product photos; show the name only.
- Gradients, glows, emoji icons.
- Recompute any number in JS.
