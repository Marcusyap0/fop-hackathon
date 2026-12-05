# Design: DreamsPOS style

The web look of PriceHikeAlert, chosen 2026-12-05 (after trying Ringgit Note in purple and teal).
It follows the style of the DreamsPOS Figma kit: white shell, warm orange actions, one solid orange
figure tile. Swing (gui/Theme.java) keeps its own look.

Files: `web/style.css` (structure and shared parts), `web/dreams.css` (this look, loaded after it),
`web/fonts/` (Archivo, self-hosted).

## Palette

| Role | Value | Use |
|------|-------|-----|
| Orange | `#e8650c` (hover `#cf5708`) | primary buttons, active nav, the "extra paid" tile (the only solid tile), staff hero |
| Navy | `#092c4c` | "Price hikes" figure, secondary button on the hero |
| Red | `#c70a24` | "Below target margin" figure, low margins |
| Amber | `#b54708` | "Low stock" figure |
| Ground / card | `#f7f7f8` / `#fff` | page / cards |
| Text / muted | `#212b36` / `#6b7280` | body / secondary |

## Type

Archivo (variable), one family. Tabular figures for every number.

## Owner home

1. Welcome line with the number of price hikes, and a Record purchase button.
2. A low-stock strip when something is running low.
3. Four tiles: extra paid is solid orange, the other three are white with a coloured figure.
   Each opens its page; on a computer an arrow moves on hover.
4. Four small white figure cards (products, units, target margin, alert threshold); the two settings say Edit.
5. Three short lists side by side: price hikes (each with Adjust price), low stock, below target.
6. The chosen hike: chart on the left, figures and the Draft message button on the right
   (stacked on a phone).

## Do not

- Letter-avatar tiles (M, B, T) next to names. There are no product photos; show the name only.
- More than one solid colour tile.
- Gradients, glows, emoji icons.
- Recompute any number in JS.

## Sidebar (computer)

Record, Home, Stock, then three groups: Products and suppliers, Price checks, Settings.
