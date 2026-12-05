---
name: PriceHikeAlert
description: A shop-counter ledger for a small Malaysian grocery owner - plain grey pages, white cards, dark buttons, and orange only where a supplier's price went up.
colors:
  page-grey: "#f1f1f1"
  card-white: "#ffffff"
  raised-grey: "#f7f7f7"
  pressed-grey: "#f3f3f3"
  chip-grey: "#e3e3e3"
  hairline: "#ebebeb"
  line-strong: "#d4d4d4"
  bevel-grey: "#b5b5b5"
  dot-grey: "#a3a3a3"
  ink: "#303030"
  ink-2: "#4a4a4a"
  muted: "#616161"
  primary: "#303030"
  primary-hover: "#1a1a1a"
  secondary-hover: "#2b2b2b"
  bar-black: "#1a1a1a"
  shadow-black: "#000000"
  rise-orange: "#e8590c"
  rise-text: "#8a3a00"
  rise-soft: "#fff1e3"
  rise-badge: "#ffd6a4"
  rise-badge-text: "#5e4200"
  banner-icon: "#8a6100"
  warn-result-text: "#7a2610"
  logo-orange: "#ff8a3d"
  info-soft: "#e0f0ff"
  info-text: "#00527c"
  focus-blue: "#005bd3"
  negative: "#c70a24"
  error-soft: "#fef2f2"
  error-text: "#7f1d1d"
  positive: "#0c5132"
  success-soft: "#f0fdf4"
  success-text: "#14532d"
  toast-ok-dot: "#4ade80"
  toast-warn-dot: "#fb923c"
  toast-error-dot: "#f87171"
  success-edge: "rgba(22, 163, 74, .2)"
  rise-edge: "rgba(199, 58, 22, .2)"
  error-edge: "rgba(220, 38, 38, .2)"
typography:
  display:
    fontFamily: "Inter, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "40px"
    fontWeight: 700
    lineHeight: 1.15
    letterSpacing: "-0.02em"
  headline:
    fontFamily: "Inter, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "32px"
    fontWeight: 700
    lineHeight: 1.15
    letterSpacing: "-0.02em"
  figure-lg:
    fontFamily: "Inter, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "28px"
    fontWeight: 700
    lineHeight: 1.3
    fontFeature: "\"tnum\""
  figure:
    fontFamily: "Inter, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "24px"
    fontWeight: 700
    lineHeight: 1.3
    fontFeature: "\"tnum\""
  title:
    fontFamily: "Inter, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "20px"
    fontWeight: 700
    lineHeight: 1.3
  subtitle:
    fontFamily: "Inter, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "16px"
    fontWeight: 650
    lineHeight: 1.45
  input:
    fontFamily: "Inter, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "15px"
    fontWeight: 400
    lineHeight: 1.45
  body:
    fontFamily: "Inter, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "14px"
    fontWeight: 400
    lineHeight: 1.45
    fontFeature: "\"cv11\""
  label:
    fontFamily: "Inter, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "13px"
    fontWeight: 500
    lineHeight: 1.45
  caption:
    fontFamily: "Inter, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "12px"
    fontWeight: 550
    lineHeight: 1.45
  micro:
    fontFamily: "Inter, system-ui, -apple-system, Segoe UI, sans-serif"
    fontSize: "11px"
    fontWeight: 400
    lineHeight: 1.45
  report-mono:
    fontFamily: "ui-monospace, SFMono-Regular, Menlo, monospace"
    fontSize: "12px"
    fontWeight: 400
    lineHeight: 1.6
rounded:
  control: "6px"
  sm: "8px"
  card: "12px"
  sheet: "16px"
  dot: "50%"
spacing:
  xs: "4px"
  sm: "8px"
  md: "12px"
  lg: "16px"
  xl: "24px"
  xxl: "32px"
  huge: "48px"
components:
  button-primary:
    backgroundColor: "{colors.primary}"
    textColor: "{colors.card-white}"
    rounded: "{rounded.sm}"
    padding: "0 14px"
    height: "36px"
  button-primary-hover:
    backgroundColor: "{colors.primary-hover}"
  button-ghost:
    backgroundColor: "{colors.card-white}"
    textColor: "{colors.ink}"
    rounded: "{rounded.sm}"
    padding: "0 14px"
    height: "36px"
  button-danger:
    backgroundColor: "{colors.card-white}"
    textColor: "{colors.negative}"
    rounded: "{rounded.sm}"
    padding: "0 14px"
    height: "36px"
  input:
    backgroundColor: "{colors.card-white}"
    textColor: "{colors.ink}"
    typography: "{typography.input}"
    rounded: "{rounded.sm}"
    padding: "8px 12px"
    height: "40px"
  card:
    backgroundColor: "{colors.card-white}"
    rounded: "{rounded.card}"
    padding: "16px"
  badge-rise:
    backgroundColor: "{colors.rise-badge}"
    textColor: "{colors.rise-badge-text}"
    typography: "{typography.caption}"
    rounded: "{rounded.sm}"
    padding: "2px 8px"
  top-bar:
    backgroundColor: "{colors.bar-black}"
    textColor: "{colors.card-white}"
    height: "56px"
  toast:
    backgroundColor: "{colors.ink}"
    textColor: "{colors.card-white}"
    rounded: "{rounded.sm}"
    padding: "12px 16px 12px 28px"
---

# Design System: PriceHikeAlert

## Overview

**Creative North Star: "The Shop Counter Ledger"**

PriceHikeAlert is the ledger book that sits next to the till, made digital. A shop owner opens it on a phone between deliveries, so every screen reads like a well-kept page of that book: plain grey paper, white cards for each record, numbers lined up in columns, and nothing decorative competing with the figures. The look follows the familiar shop-admin pattern (after Shopify Polaris) on purpose: owners and staff already know how such tools behave, so they spend their attention on the numbers, not on learning the interface.

Colour is almost absent. The one strong colour, orange, means exactly one thing: a supplier's price went up. When orange appears, the owner should feel "look here"; everywhere else the page stays quiet so that signal is never diluted. Money is always shown in ringgit with tabular figures, and the biggest number on the home screen is the extra money paid because of price hikes.

Density is moderate: comfortable 56px rows on phones, a bottom tab bar for the thumb, and a left sidebar from 1024px. The record sheet slides up from the bottom on phones and becomes a centred dialog on a computer.

The Java Swing desktop windows of the same project use an older navy-and-orange theme (`src/main/java/pricehikealert/gui/Theme.java`, with the dark `MeshPanel` hero). They share the rule that orange marks price rises, but their colours and fonts are defined in Theme.java, not here. This file describes the web page (`web/`).

**Key Characteristics:**
- Grey page, white cards, dark text and dark primary buttons.
- Orange only for price rises (lines, badges, the warning banner).
- Ringgit first, tabular figures for every amount.
- Phone first: bottom tab bar, slide-up record sheet; sidebar from 1024px.
- Inter throughout, weights 400 to 700.

## Colors

A near-monochrome grey ledger with one warning colour, plus small semantic reds and greens for errors and success.

### Primary
- **Ledger Ink** (`primary`): filled buttons (Save, Record) and the selected-row marker. The same value as body text, so actions feel like part of the page, not an advert.

### Secondary
- **Price-Rise Orange** (`rise-orange`): the latest point and line in the cost chart, the status dot of a product whose cost rose. Its darker partner **Rise Text** (`rise-text`) is used for rise numbers on white so they stay readable; **Rise Wash** (`rise-soft`) and **Rise Badge** (`rise-badge` / `rise-badge-text`) carry the warning banner and the "+14%" badges.

### Tertiary
- **Information Blue** (`info-soft` / `info-text`): neutral information badges only (for example "cheapest supplier"). Never used for buttons.
- **Focus Blue** (`focus-blue`): the keyboard focus ring.

### Neutral
- **Counter Grey** (`page-grey`): the page background and the desktop sidebar.
- **Card White** (`card-white`): cards, lists, inputs, the tab bar.
- **Raised Grey** (`raised-grey`) and **Pressed Grey** (`pressed-grey`): hover and the selected table row; **Chip Grey** (`chip-grey`) for count chips and sidebar hover.
- **Hairline** (`hairline`) and **Strong Line** (`line-strong`): dividers between rows, input borders; **Bevel Grey** (`bevel-grey`) and **Dot Grey** (`dot-grey`) for the ghost-button bottom edge, dotted labels and neutral status dots.
- **Ink**, **Ink 2** and **Muted** (`ink`, `ink-2`, `muted`): main text, secondary text, captions.
- **Bar Black** (`bar-black`): the sticky top bar.

### Semantic
- **Negative** (`negative`, `error-soft`, `error-text`): errors, low stock, the danger button and the armed "tap again" state.
- **Positive** (`positive`, `success-soft`, `success-text`): "on target" status dots and success results.
- Faint 1px edges around result and error boxes (`success-edge`, `rise-edge`, `error-edge`).
- Toast dots (`toast-ok-dot`, `toast-warn-dot`, `toast-error-dot`): the small coloured dot on the dark toast.

**The One Signal Rule.** Orange appears only where a cost went up. If something is orange and no price rose, it is a bug.

**The Ink Button Rule.** Primary buttons are the text colour, not a brand colour, so the only coloured thing on a screen is the warning.

## Typography

**Body Font:** Inter (with system-ui, -apple-system, Segoe UI, sans-serif)
**Report Font:** ui-monospace (only for the saved text report, which mirrors the .txt file)

**Character:** One sturdy, highly legible sans for everything, with tabular figures so columns of ringgit line up like a ledger.

### Hierarchy
- **Display** (700, 40px, 1.15, -0.02em): the login headline on a computer only.
- **Headline** (700, 32px): the login headline on a phone.
- **Figure** (700, 24px to 28px, tabular): the key money figure on the home screen and the login preview.
- **Title** (700, 20px, 1.3): page titles ("Price-hike alerts", "History").
- **Subtitle** (650, 16px): sheet and card headings, alert titles.
- **Body** (400, 14px, 1.45): rows, messages, explanations.
- **Input** (400, 15px): typed values, slightly larger for thumbs.
- **Label** (500, 13px): form labels, row details, small buttons.
- **Caption** (550, 12px): table headers, badges, chart legend, toast titles.
- **Micro** (400, 11px): chart axis text and the exception name under an error.

**The Ledger Column Rule.** Every money or count value uses tabular figures (`font-variant-numeric: tabular-nums`), so digits line up down a column.

## Layout

Phone first, single column, 16px side padding, content up to 760px wide. A fixed bottom tab bar (64px plus the safe area) holds Home, Stock, Record and More. From 700px the key figures sit in one row (the key figure 1.6 times wider). From 1024px the tab bar becomes a 240px left sidebar with grouped items, the Record button moves to the top of the sidebar, and content may widen to 1200px; the home page splits into the alert table and a sticky detail panel.

Spacing steps are 4, 8, 12, 16, 24, 32 and 48px. Rows are at least 56px tall. Groups of rows sit in one white card with hairline dividers, under a small grey group title.

## Elevation & Depth

Flat, with a hairline. Cards and lists use one soft "ring" shadow that reads as a 1px edge rather than a lift. Real depth is reserved for things that float above the page: the record sheet (with a dark backdrop), the toast, and the login preview card.

**The Paper Rule.** Content sits on the page like paper on a desk; only temporary layers (sheet, toast) cast a shadow.

## Shapes

Gently rounded rectangles throughout: 8px for buttons, inputs, badges and toasts; 12px for cards, lists and banners; 16px for the top corners of the phone sheet; 6px inside segmented controls. Status markers are 6px round dots. No pills, no sharp corners.

## Components

### Buttons
- **Shape:** gently rounded (8px), 36px tall, 13px semibold text.
- **Primary:** Ledger Ink fill with white text and a faint inner highlight; darker on hover; shrinks slightly (0.98) when pressed.
- **Ghost:** white with a 1px grey ring and bevelled bottom edge, for secondary actions like Save report.
- **Danger:** white with red text, for Cancel and Reset; destructive ones need a second tap ("Tap again to ...").
- **Small:** 32px tall for inline actions (Copy, Cancel in a list).

### Cards / Containers
- **Corner Style:** 12px.
- **Background:** Card White on Counter Grey.
- **Shadow Strategy:** the hairline ring only (see Elevation & Depth).
- **Internal Padding:** 16px.

### Inputs / Fields
- **Style:** white, 1px Strong Line border, 8px corners, 40px tall, label above in 13px.
- **Focus:** border turns Ink with a faint grey glow; keyboard focus shows the blue ring.
- **Error:** the message box sits inside the form above the button, red wash, plain title first, exception name in 11px under it.

### Navigation
- **Phone:** bottom tab bar, icon over 12px label, active item in Ink, others Muted; Record always Ink.
- **Computer:** left sidebar on Counter Grey; the active item is a white card with the ring shadow; locked owner-only items stay visible in Muted.

### Price-Rise Badge
A small orange-wash badge with dark text ("+14.0%"), tabular figures, right-aligned in its table row.

### Cost Chart (signature)
One small line chart per alert: the three earlier deliveries in grey, a dashed line for their average, and the latest delivery as an orange point with its rise labelled. It draws left to right once; with reduced motion it appears at once.

### Record Sheet (signature)
A bottom sheet on phones (dialog on a computer) with a Purchase | Sale switch, product, supplier ("Choose supplier..." until picked), quantity and cost. Under the product it shows stock, selling price and "Last paid RM.. to .. on .." so a typo stands out.

### Toast
Dark Ink box above the tab bar with a coloured dot (green saved, orange price rise, red error) and a 12px title. After saving a record it carries an Undo button and stays for 12 seconds.

## Do's and Don'ts

### Do:
- **Do** keep orange (`rise-orange`, `rise-text`, `rise-soft`, `rise-badge`) for price rises only.
- **Do** show money as "RM12.50" with tabular figures.
- **Do** keep rows at least 56px tall and tap targets at least 36px (44px for new controls).
- **Do** put errors next to the form that caused them, with a plain title and the exception name in small print.
- **Do** ask for a second tap before anything that deletes records.

### Don't:
- **Don't** use orange for buttons, links or decoration.
- **Don't** add a second brand colour; primary actions stay Ledger Ink.
- **Don't** lift cards with large shadows; only the sheet and toast float.
- **Don't** let the web page calculate money; every number comes from the Java back end.
- **Don't** copy the Swing navy theme into the web page, or the web greys into Theme.java, without changing this file first.
