---
name: PriceHikeAlert
description: Catch the supplier price hike, then write the message for you.
colors:
  navy: "#13203b"
  navy-2: "#1f2f52"
  on-navy: "#ffffff"
  on-navy-2: "#c3cbdb"
  yellow: "#ffc72c"
  on-yellow: "#13203b"
  bg: "#ffffff"
  raised: "#f3f5f8"
  line: "#e2e6ed"
  line-strong: "#c5ccd8"
  text: "#13203b"
  text-2: "#39445c"
  muted: "#5b6579"
  red: "#c8281e"
  red-bg: "#fdecea"
  amber: "#9a4f00"
  amber-bg: "#fff3d9"
  green: "#15734a"
  green-bg: "#e5f5ec"
  line-blue: "#2563c9"
  line-green: "#1d8a4e"
  line-orange: "#e2770d"
  line-purple: "#7d3fa8"
  line-teal: "#00849b"
  line-brown: "#8a5a2b"
typography:
  display:
    fontFamily: "Overpass, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "48px"
    fontWeight: 800
    lineHeight: 1.05
    letterSpacing: "-0.03em"
    fontFeature: "tnum"
  headline:
    fontFamily: "Overpass, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "30px"
    fontWeight: 800
    lineHeight: 1.15
    letterSpacing: "-0.025em"
  title:
    fontFamily: "Overpass, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "20px"
    fontWeight: 800
    letterSpacing: "-0.01em"
  body:
    fontFamily: "Overpass, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "15px"
    fontWeight: 400
    lineHeight: 1.5
    fontFeature: "tnum"
  label:
    fontFamily: "Overpass, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "13px"
    fontWeight: 700
    letterSpacing: "0.01em"
rounded:
  badge: "4px"
  control: "6px"
  seg: "8px"
  pill: "18px"
  bubble: "12px"
  sheet: "14px"
spacing:
  xs: "8px"
  sm: "12px"
  md: "16px"
  lg: "24px"
  xl: "32px"
  xxl: "40px"
components:
  button-primary:
    backgroundColor: "{colors.navy}"
    textColor: "{colors.on-navy}"
    rounded: "{rounded.control}"
    padding: "0 16px"
    height: "40px"
  button-primary-hover:
    backgroundColor: "{colors.navy-2}"
  button-ghost:
    backgroundColor: "{colors.bg}"
    textColor: "{colors.text}"
    rounded: "{rounded.control}"
    padding: "0 16px"
    height: "40px"
  button-ghost-hover:
    backgroundColor: "{colors.raised}"
  button-danger:
    backgroundColor: "{colors.bg}"
    textColor: "{colors.red}"
    rounded: "{rounded.control}"
    padding: "0 16px"
    height: "40px"
  input:
    backgroundColor: "{colors.bg}"
    textColor: "{colors.text}"
    rounded: "{rounded.control}"
    padding: "8px 12px"
    height: "44px"
  nav-item-active:
    backgroundColor: "{colors.yellow}"
    textColor: "{colors.on-yellow}"
    rounded: "{rounded.control}"
    height: "40px"
  pill-active:
    backgroundColor: "{colors.yellow}"
    textColor: "{colors.on-yellow}"
    rounded: "{rounded.pill}"
    padding: "0 14px"
    height: "36px"
  badge-rise:
    backgroundColor: "{colors.red-bg}"
    textColor: "{colors.red}"
    rounded: "{rounded.badge}"
    padding: "2px 8px"
  badge-low:
    backgroundColor: "{colors.amber-bg}"
    textColor: "{colors.amber}"
    rounded: "{rounded.badge}"
    padding: "2px 8px"
---

# Design System: PriceHikeAlert

## Overview

**Creative North Star: "The Route Map"**

The shop's suppliers read like a transit network. Each supplier is a coloured line. Each delivery is a station. A price hike is the one segment painted signal red.

A deep navy rail holds the navigation. The work area is plain white, split by thin hairlines, with no floating cards. Signage yellow marks only the thing you have selected. One typeface, Overpass, does all the work, with tabular figures so numbers line up.

This is the web look only. The Swing desktop app (`gui/Theme.java`) keeps its own look and does not follow this file.

**Key Characteristics:**
- Navy rail on the left (computer) or navy top bar plus bottom tab bar (phone).
- White work area split by hairlines. No cards with shadows.
- Yellow means "selected". Red means "price went up". Amber means "low stock". Green means "on target".
- The cost chart is a route line: navy stations, the last segment red.
- Big figures, tight tracking, right-aligned numbers.

## Colors

A navy and white base, one yellow for selection, and three status colours that each mean one thing.

### Primary
- **Transit Navy** (`navy`): the rail, the top bar on phones, primary buttons, the route line in the chart, the toast. Hover goes to **Navy Two** (`navy-2`).
- **Signage Yellow** (`yellow`): the active nav item, the chosen product pill, the chosen segmented option, text selection. Text on it is navy (`on-yellow`).

### Neutral
- **White** (`bg`): the work area and every form field.
- **Raised Grey** (`raised`): hover rows, search box, count chips, notes.
- **Hairline** (`line`) and **Strong Hairline** (`line-strong`): row splits, and borders on fields and ghost buttons. A block's top edge uses the text colour as a darker rule.
- **Ink** (`text`), **Ink Two** (`text-2`), **Muted** (`muted`): headings and figures, secondary text, helper text. Muted is 5.9:1 on white.
- **On Navy** (`on-navy`, `on-navy-2`): text on the rail and the login preview.

### Status
- **Signal Red** (`red` on `red-bg`): a price went up, the extra paid, a margin below target. Also the armed reset.
- **Low-Stock Amber** (`amber` on `amber-bg`): low stock only.
- **On-Target Green** (`green` on `green-bg`): on target, success results.

### Supplier lines
Six line colours in a fixed order: blue, green, orange, purple, teal, brown (`line-*`). `app.js` (`LINE_COLORS`) gives supplier 1 the first colour, and so on. They show up only as short rounded line bullets next to a supplier name.

### Named Rules
**The Yellow Means Selected Rule.** Yellow marks the current selection and nothing else. Never use it for a status, a warning or decoration.

**The One Red Rule.** Red always means "price went up" or "money lost". Low stock is amber, never red.

## Typography

**Display Font:** Overpass, self-hosted (`web/fonts/overpass-*.woff2`), with system-ui as fallback.
**Body Font:** Overpass.

**Character:** A highway-signage grotesk. Heavy weight (800) for figures and headings, plain weight for text.

### Hierarchy
- **Display** (800, 40–56px, tight tracking): the extra paid figure and the hike figure. Always red when it is money lost.
- **Headline** (800, 30px; login 34–44px): page titles.
- **Title** (800, 17–20px): section and block headings.
- **Body** (400, 15px, line height 1.5): text. Fields use 16px so phones do not zoom.
- **Label** (700, 12–13px, slight letter spacing): table heads, figure labels, nav group titles. Sentence case.

### Named Rules
**The Tabular Rule.** Every number uses tabular figures and lines up on the right in tables and lists.

**The Tracking Follows Size Rule.** Small labels open up a little (+0.01em). Large figures close up (down to -0.03em).

## Layout

- **Phone (under 700px):** navy top bar (56px), content in one column (max 760px), bottom tab bar (64px) with four tabs. Record is in the middle as the one filled icon.
- **Tablet (700–1023px):** same as phone, wider page (max 960px).
- **Computer (1024px and up):** navy rail on the left (248px). Record sits at the top of the rail as a white button. Content max 1200px wide.
- **Owner home:** a figure strip first (extra paid first and largest, then three more), then two columns: Price hikes (wide, 8 parts) and Needs action (4 parts).
- **Spacing:** steps of 8, 12, 16, 24, 32, 40px. Sections start 32px below the last.
- **Touch:** on phones and touch screens every control is at least 44px tall.

## Elevation & Depth

Flat. Depth comes from hairlines and the navy rail, not shadows. Only things that float above the page get a shadow.

### Shadow Vocabulary
- **Sheet** (`box-shadow: 0 -8px 32px rgba(19, 32, 59, .18)`): the record sheet.
- **Toast** (`box-shadow: 0 10px 30px rgba(19, 32, 59, .25)`): the toast.
- **Field focus** (`box-shadow: 0 0 0 3px rgba(19, 32, 59, .14)`): a focused field.

### Named Rules
**The Hairline Rule.** Blocks are split by 1px lines, not boxed in cards. A block starts with a dark top rule (text colour); rows inside it use the light hairline.

## Shapes

Small, square-ish corners. Buttons, fields and nav items 6px. Status badges 4px. Segmented control 8px. Product pills fully round (18px). The supplier message bubble is 12px with one sharp corner (bottom left, 4px), like a chat bubble. The record sheet is 14px on top (phone) and 10px (computer). Supplier line bullets are 16x6px rounded bars.

## Components

### Buttons
- **Shape:** 6px corners, 40px tall (44px on touch), 14px bold text.
- **Primary:** navy with white text. Hover navy two. Press scales to 0.97.
- **Ghost:** white with a strong hairline border. Hover raised grey.
- **Danger:** white with red text. Hover red-bg.
- **Busy:** a small turning ring after the label while a request runs.

### Chips and pills
- **Product pills:** round, white with a border. The chosen one is yellow.
- **Segmented control:** grey track, the chosen option yellow (Malay / English / Manglish, Purchase / Sale).
- **Badges:** 4px corners, bold 12.5px. Red = rise, amber = low, green = on target. A badge always means a status.

### Cards / Containers
- No floating cards. A block is white, opens with a dark 1px top rule, and its rows are split by light hairlines.

### Inputs / Fields
- **Style:** white, strong hairline border, 6px corners, 44px tall, 16px text.
- **Focus:** border turns navy with a soft navy ring.
- **Search:** raised grey with a search icon, white when focused.

### Navigation
- **Computer:** navy rail. Items are 40px rows with an icon and a count on the right. Hover navy two. The active item is yellow with navy text. Group titles (Daily work, Reports, Settings) are small grey labels. Reset demo data sits at the bottom in light red and needs a second tap (it turns solid red when armed).
- **Phone:** frosted white tab bar. The active tab's icon sits in a yellow pill. Record's icon sits in a navy pill.

### Route-line chart
The cost of each delivery drawn as a transit line. Navy line, 5px wide, white station dots. The last segment and the latest station are red. The earlier average is a dashed grey line with a small tag. The line draws itself left to right once, then the latest station lands.

### Figure strip
Four figures in one row split by hairlines (computer). Extra paid comes first, widest and in red. Each figure is a button that opens its page.

### Record sheet
Slides up from the bottom on a phone (drag to close). A centred 460px dialog on a computer. Leaves the way it came in.

### Toast
Navy, bottom right on a computer, above the tab bar on a phone. A coloured dot shows the kind (green ok, red warning). Can carry an Undo button.

## Do's and Don'ts

### Do:
- **Do** take every figure from Java already formatted. JS only shows it.
- **Do** keep yellow for the current selection only.
- **Do** use red only for price rises and money lost, amber only for low stock.
- **Do** split blocks with hairlines and start each block with a dark top rule.
- **Do** use the supplier's line colour (in `LINE_COLORS` order) as a short line bullet next to its name.
- **Do** use tabular figures and right-align numbers.
- **Do** keep controls at least 44px tall on phones and touch screens.
- **Do** turn off animation when the user asks for reduced motion.

### Don't:
- **Don't** recompute any number in JS.
- **Don't** put a second Record button on the owner home page. The rail and the tab bar already have one.
- **Don't** use letter-avatar tiles next to names. There are no product photos; show the name only.
- **Don't** use emoji icons. Icons are inline line SVGs (18px, 1.75 stroke).
- **Don't** put white cards with shadows on the work area.
- **Don't** use pills under figures that only describe them. Use plain muted text; a badge means a status.
- **Don't** use soft gradients or glows. (The computer top bar's hard navy-to-white split is a rail edge, not a gradient.)
