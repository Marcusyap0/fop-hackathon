# Design: Ringgit Note

The web look of PriceHikeAlert, chosen 2026-12-05 (purple shell swapped for RM50 teal the same day). The shop's own money is the visual world: the
interface wears the colours of Malaysian ringgit notes, and the extra money a supplier charged sits
on a banknote band. Swing (gui/Theme.java) keeps its own look.

Files: `web/style.css` (structure and shared parts), `web/ringgit.css` (this look, loaded after it),
`web/fonts/` (Archivo, self-hosted).

## Palette

| Role | Value | Use |
|------|-------|-----|
| Note teal (RM50) | `#1f5f5c` | shell (sidebar, top bar), primary buttons, the big money figure |
| Ground | `#eef1ee` | page background |
| Card | `#fff` | cards and tables |
| Text / muted | `#16221f` / `#55615e` | body / secondary |
| Hike red | `#c8402f` (text `#a5321f`) | price rises, bad states only |
| Note colours | RM100 `#6a3d8c`, RM50 `#2b7472`, RM20 `#b5671a`, RM10 `#c13a28`, RM5 `#3a7f47`, RM1 `#2f5aa0` | only inside money tags |

Rule: note colours appear only inside a money figure (the `.note-tag` on "Extra paid"), never as
decoration. The tag colour is the largest note that fits the amount; display only, the amount is Java's.

## Type

Archivo (variable, 100–900), one family for everything. Tabular figures for every number.
Page title 26px/750; the money figure 96px/850 on a computer, 64px on a phone.

## Signature move

The banknote band on the owner home (`.rg-band`): guilloche rosettes drawn with repeating radial
gradients, a security-thread stripe (computer only; it would cross the figure on a phone), the extra
money in intaglio-weight numerals, and the three counts beside it as buttons. The login page's right
panel is the same note in full teal. Nowhere else carries the pattern.

## Layout and controls

Standard web controls only: sidebar on a computer, bottom tab bar on a phone, tables, segmented
language picker, plain buttons. The world supplies colour, type and the one band, never the layout.

## Do not

- Spread guilloche or note colours past the band and the money tags.
- Add gradients, glows, emoji icons, or product photos (there are none).
- Recompute any number in JS.
