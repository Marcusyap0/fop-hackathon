# Product

<!-- impeccable:product-schema 1 -->

## Platform

web

## Users

- **Story user:** the owner of a small Malaysian retail shop (kedai runcit), and the shop's staff. The owner checks the app between customers to see which supplier raised a price and by how much; staff record deliveries and sales.
- **Who the design must win first (confirmed 2026-12-05):** the WIX1002 lecturer and judges, who watch a demo on a laptop or projector and grade the project. The first screen must read as professional and clear at a glance. The shop owner story must still hold up on a phone.

## Product Purpose

PriceHikeAlert spots supplier price hikes. It compares the cost of each new delivery with the earlier deliveries, shows how much extra the shop paid, and shows how the hike cuts the product's margin. AI then drafts a polite WhatsApp message to the supplier in Malay, English or Manglish. Success means the owner sees a hike within seconds and has a ready message to send.

## Positioning

The core of the product (confirmed): **catch the price hike, then write the message for you.** Ordinary inventory or POS apps record stock. This one notices a supplier quietly raising a price, puts the extra ringgit in front of the owner, and drafts the reply. The Java back end does all of the calculating; the AI only writes the words.

## Operating Context

- A demo of the live site (https://pricehikealert.onrender.com) during the WIX1002 FOP Hackathon (Track 5) viva. Due 2026-12-10.
- Two roles: Owner (all tools) and Staff (record purchases and sales, view stock). The login is typed, with no one-tap demo login.
- A Swing desktop version of the same Java back end exists, with its own theme (gui/Theme.java). This web page does not have to match it.

## Capabilities and Constraints

- The back end is Java (course Weeks 1–10 only). All data lives in .txt files. The web page uses plain HTML, CSS and JS served by WebServer.java, with no framework and no build step.
- JS does no business calculations. Every number comes from Java already formatted.
- The AI goes only through AIHelper, and the app must work with the AI off. When the AI is off, the user gets a ready-made template message.
- Features: home overview, price-hike alerts with a cost chart, AI supplier message, stock list, a record sheet (purchase or sale, with undo), add product or supplier, change price, margin and alert settings, profit report, pricing simulation, history, and reset of the demo data.

## Brand Commitments

- Name: **PriceHikeAlert** (keep it).
- The interface is written in English. Only the supplier message switches between Malay, English and Manglish.
- The site must work well on both phone and computer.

## Evidence on Hand

- Demo data covers 6 products and 3 suppliers (demo-data/). There are no real shop customers, testimonials or usage numbers, so none may be invented.
- There are no product photos. Do not fake them.

## Product Principles

1. The hike comes first. The extra ringgit paid and the product behind it must be the first thing anyone sees.
2. Every screen ends in an action, such as drafting the message, recording a delivery, or checking stock.
3. The numbers are Java's. Show them faithfully and never recompute them in the page.
4. Plain words a shop owner would use, with no jargon.
5. Mistakes can be undone and are traceable.
