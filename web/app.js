// PriceHikeAlert web page.
// This file only shows data from the Java back end and sends the user's input to it.
// It does no business calculations and checks no rules: Java does all of that and replies
// with ready-to-show text, or with the name and message of the exception it caught.
// (The cost trend line is only drawn here from the cost values Java sends.)

let token = sessionStorage.getItem("token") || "";
let data = null;      // the last /api/state reply
let view = "home";    // home | stock | more | item-<menu number>

const $ = (id) => document.getElementById(id);

// ---------- icons (inline SVG, Lucide-style outlines) ----------
const ICONS = {
  warn: '<path d="m21.73 18-8-14a2 2 0 0 0-3.46 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3"/><path d="M12 9v4M12 17h.01"/>',
  home: '<path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><path d="M9 22V12h6v10"/>',
  box: '<path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"/><path d="M3.3 7 12 12l8.7-5M12 22V12"/>',
  plus: '<path d="M12 5v14M5 12h14"/>',
  grid: '<rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/>',
  up: '<path d="M7 17 17 7M8 7h9v9"/>',
  message: '<path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>',
  search: '<circle cx="11" cy="11" r="7"/><path d="m20 20-3.5-3.5"/>',
  lock: '<rect x="4" y="11" width="16" height="10" rx="2"/><path d="M8 11V7a4 4 0 0 1 8 0v4"/>',
  right: '<path d="m9 18 6-6-6-6"/>',
  left: '<path d="m15 18-6-6 6-6"/>',
  logout: '<path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4M16 17l5-5-5-5M21 12H9"/>',
  close: '<path d="M18 6 6 18M6 6l12 12"/>',
  copy: '<rect x="9" y="9" width="13" height="13" rx="2"/><path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/>',
  addbox: '<rect x="3" y="3" width="18" height="18" rx="3"/><path d="M12 8v8M8 12h8"/>',
  truck: '<path d="M10 17h4V5H2v12h3M20 17h2v-3.3a4 4 0 0 0-1.2-2.9L19 9h-5v8h1"/><circle cx="7.5" cy="17.5" r="2.5"/><circle cx="17.5" cy="17.5" r="2.5"/>',
  tag: '<path d="M20.6 13.4 13.4 20.6a2 2 0 0 1-2.8 0L2 12V2h10l8.6 8.6a2 2 0 0 1 0 2.8z"/><path d="M7 7h.01"/>',
  sliders: '<path d="M4 21v-7M4 10V3M12 21v-9M12 8V3M20 21v-5M20 12V3M1 14h6M9 8h6M17 16h6"/>',
  bell: '<path d="M6 8a6 6 0 0 1 12 0c0 7 3 9 3 9H3s3-2 3-9M10.3 21a1.9 1.9 0 0 0 3.4 0"/>',
  file: '<path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/><path d="M14 2v6h6M16 13H8M16 17H8"/>',
  calc: '<rect x="4" y="2" width="16" height="20" rx="2"/><path d="M8 6h8M8 10h.01M12 10h.01M16 10h.01M8 14h.01M12 14h.01M16 14v4M8 18h.01M12 18h.01"/>',
  clock: '<circle cx="12" cy="12" r="9"/><path d="M12 7v5l3 2"/>',
  reset: '<path d="M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8"/><path d="M3 3v5h5"/>',
};
function icon(name) {
  return `<svg class="i" viewBox="0 0 24 24" aria-hidden="true">${ICONS[name]}</svg>`;
}

// Icon for each owner menu item number in User.ALL_MENU_ITEMS.
const ITEM_ICONS = { 4: "addbox", 5: "truck", 6: "tag", 7: "sliders", 8: "bell", 9: "file", 10: "calc", 11: "message", 12: "clock" };

// One name per menu item on every screen (sidebar, More list, page title); the rest use Java's menu text.
const ITEM_LABELS = { 7: "Margin and alert settings", 11: "Ask AI about an alert", 12: "History" };
const itemLabel = (n) => ITEM_LABELS[n] || data.menu[n - 1];

// Short button labels for NegotiationAssistant.LANGUAGES (same order).
const SHORT_LANG = ["Malay", "English", "Manglish"];

// Shows "20.0" as "20" (display only).
const pct = (v) => String(v).replace(/\.0$/, "");

// Message language for every AI request (index into NegotiationAssistant.LANGUAGES), remembered on this device.
let msgLang = Number(localStorage.getItem("msgLang") || 0);   // Malay until the owner picks another
let selectedAlert = "";   // product ID shown in the detail panel on wide screens
const aiReplies = {};     // last AI reply per product ID, so it stays when switching alerts

// Wide screens (computer, iPad landscape) get a full sidebar and a two-column home page.
const wideQuery = window.matchMedia("(min-width: 1024px)");
const isWide = () => wideQuery.matches;

// Makes text safe to put inside HTML (names typed by visitors could contain "<").
function esc(text) {
  return String(text).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

// Sends one request to the Java server. Throws {error, message} when Java caught an exception.
async function api(action, params = {}) {
  const body = new URLSearchParams({ ...params, token });
  // A free server that was asleep can take up to a minute: tell the visitor instead of looking frozen.
  const slow = action === "ai" ? null : setTimeout(() => toast("info", "The free server may take up to a minute to wake up.", "Still working..."), 1500);
  let res;
  try {
    res = await fetch("/api/" + action, { method: "POST", body });
  } catch (e) {
    throw { error: "Network", message: "Cannot reach the server. Check your connection and try again." };
  } finally {
    clearTimeout(slow);
  }
  const json = await res.json();
  if ($("toast").classList.contains("info")) $("toast").classList.add("hidden");
  if (json.error) {
    if (json.message === "Please log in again.") showLogin();
    throw json;
  }
  return json;
}

// extra: { code: exception name shown small, undo: record Java said can be cancelled }
function toast(kind, text, title, extra = {}) {
  const t = $("toast");
  t.className = "toast " + kind;
  t.innerHTML = (title ? "<b>" + esc(title) + "</b>" : "") + esc(text)
    + (extra.code ? `<small class="code">${esc(extra.code)}</small>` : "")
    + (extra.undo ? `<button class="toast-undo" type="button" id="undoBtn">Undo</button>` : "");
  if (extra.undo) $("undoBtn").addEventListener("click", () => cancelRecord(extra.undo));
  clearTimeout(toast.timer);
  // a save with Undo, or a warning, stays long enough to read and act on
  toast.timer = setTimeout(() => t.classList.add("hidden"), extra.undo || kind === "warn" ? 12000 : kind === "ok" ? 4000 : 7000);
}

// Java sends the exception's class name; people see a plain title, with the name kept in small print.
const ERROR_TITLES = {
  InvalidInputException: "Please check what you typed",
  InvalidPriceException: "Please check the price",
  InsufficientStockException: "Not enough stock",
  PermissionDeniedException: "Owner only",
  DuplicateIdException: "Already exists",
  AIServiceException: "AI is not available",
};

function errorTitle(e) {
  if (e.message === "Please log in again.") return "Signed out";
  return ERROR_TITLES[e.error] || "Something went wrong";
}

function showError(e) {
  toast("error", e.message || "Something went wrong.", errorTitle(e), { code: e.error });
}

async function cancelRecord(record) {
  try {
    toast("ok", (await api("cancel", record)).message, "Cancelled");
    await refresh();
    if (view === "item-12") drawHistory();
  } catch (e) {
    showError(e);
  }
}

// ---------- count-up animation ----------

const calm = window.matchMedia("(prefers-reduced-motion: reduce)");

// Rolls a figure like "RM203.00", "+14.0%" or "3" up from 0. It only changes what is shown while it runs;
// the last frame puts back Java's exact text.
function countUp(el, delay) {
  const text = el.textContent;
  const m = text.match(/^(\D*?)(\d+(?:\.\d+)?)(.*)$/);
  if (!m || calm.matches) return;
  const target = parseFloat(m[2]);
  const decimals = (m[2].split(".")[1] || "").length;
  const time = 900;
  let start = null;
  el.textContent = m[1] + (0).toFixed(decimals) + m[3];
  const step = (now) => {
    if (start === null) start = now + (delay || 0);
    const t = Math.min(1, Math.max(0, (now - start) / time));
    const eased = 1 - Math.pow(1 - t, 3);
    el.textContent = t < 1 ? m[1] + (target * eased).toFixed(decimals) + m[3] : text;
    if (t < 1) requestAnimationFrame(step);
  };
  requestAnimationFrame(step);
}

// Plays once per visit: the key figures and the rise in each table row.
let homeCounted = false;
function countFigures(root) {
  root.querySelectorAll(".kpi-value, .trow .num").forEach((el, i) => countUp(el, i * 60));
}

// ---------- login ----------

function showLogin() {
  token = "";
  sessionStorage.removeItem("token");
  closeSheet();
  $("app").classList.add("hidden");
  $("login").classList.remove("hidden");
  homeCounted = false;   // the home figures count up again after the next login
}

$("loginForm").addEventListener("submit", async (event) => {
  event.preventDefault();
  const form = new FormData(event.target);
  try {
    const reply = await api("login", { username: form.get("username"), password: form.get("password") });
    token = reply.token;
    sessionStorage.setItem("token", token);
    view = "home";
    history.replaceState(null, "", "#home");
    await loadState();
  } catch (e) {
    showError(e);
  }
});

$("logout").innerHTML = icon("logout");
$("logout").addEventListener("click", async () => {
  try { await api("logout"); } catch (e) { /* already logged out */ }
  stockQuery = ""; // the next person starts with the full stock list
  for (const id in aiReplies) delete aiReplies[id];
  showLogin();
});

// ---------- app shell ----------

async function loadState() {
  data = await api("state");
  $("login").classList.add("hidden");
  $("app").classList.remove("hidden");
  $("who").innerHTML = `<b>${esc(data.user.name)}</b>&nbsp;· ${data.user.owner ? "Owner" : "Staff"}`;
  render();
}

async function refresh() {
  data = await api("state");
  render();
}

const TABS = [
  { id: "home", label: "Home", icon: "home" },
  { id: "stock", label: "Stock", icon: "box" },
  { id: "record", label: "Record", icon: "plus" },
  { id: "more", label: "More", icon: "grid" },
];

function drawTabs() {
  const active = view.startsWith("item-") ? "more" : view;
  const tab = (id, label, ic, on) => `<button class="tab ${on ? "active" : ""}" data-tab="${id}" type="button" ${on ? 'aria-current="page"' : ""}>${icon(ic)}<span>${label}</span></button>`;
  const record = `<button class="tab tab-record" data-tab="record" type="button">${icon("plus")}<span>Record</span></button>`;
  if (!isWide()) {
    $("tabs").innerHTML = tab("home", "Home", "home", active === "home") + tab("stock", "Stock", "box", active === "stock")
      + record + tab("more", "More", "grid", active === "more");
  } else {
    // Full sidebar: every feature is one click away; Owner tools show a lock for Staff.
    const item = (n) => {
      const locked = n > data.allowed;
      const on = view === "item-" + n;
      const text = itemLabel(n);
      return `<button class="tab ${on ? "active" : ""} ${locked ? "locked" : ""}" data-item="${n}" type="button">${icon(locked ? "lock" : ITEM_ICONS[n])}<span>${esc(text)}</span></button>`;
    };
    $("tabs").innerHTML = record + tab("home", "Home", "home", active === "home") + tab("stock", "Stock", "box", active === "stock")
      + `<p class="nav-title">${data.user.owner ? "Owner tools" : "Owner tools (locked)"}</p>`
      + [4, 5, 6, 7, 8, 9, 10, 12].map(item).join("")
      + (data.user.owner ? `<button class="tab tab-reset" id="navReset" type="button">${icon("reset")}<span>Reset demo data</span></button>` : "");
    $("tabs").querySelectorAll("[data-item]").forEach((b) => b.addEventListener("click", () => openItem(Number(b.dataset.item))));
    if (data.user.owner) $("navReset").addEventListener("click", (e) => confirmReset(e.currentTarget));
  }
  $("tabs").querySelectorAll("[data-tab]").forEach((b) => b.addEventListener("click", () => {
    if (b.dataset.tab === "record") openRecord("purchase");
    else go(b.dataset.tab);
  }));
}

// For actions that destroy data: the first tap only asks, a second tap within 4 seconds does it.
function confirmThen(button, question, action) {
  if (button.dataset.armed) return action();
  const label = button.querySelector("b") || button.querySelector("span") || button;
  const before = label.textContent;
  button.dataset.armed = "1";
  button.classList.add("armed");
  label.textContent = question;
  setTimeout(() => {
    delete button.dataset.armed;
    button.classList.remove("armed");
    label.textContent = before;
  }, 4000);
}

function confirmReset(button) {
  confirmThen(button, "Tap again to erase all records", resetDemo);
}

async function resetDemo() {
  try {
    toast("ok", (await api("reset")).message);
    Object.keys(aiReplies).forEach((k) => delete aiReplies[k]);
    selectedAlert = "";
    await refresh();
  } catch (e) {
    showError(e);
  }
}

// Changes page and records it in the address bar so the phone's back button works.
function go(next) {
  if ($("toast").classList.contains("error")) $("toast").classList.add("hidden");   // an old error belongs to the old page
  if (next === view) return render();
  view = next;
  history.pushState(null, "", "#" + next);
  render();
  window.scrollTo(0, 0);
}

wideQuery.addEventListener("change", () => { if (data) render(); });

window.addEventListener("popstate", () => {
  view = location.hash.slice(1) || "home";
  if (data) render();
});

function render() {
  if (view.startsWith("item-") && !data.user.owner) view = "more";
  if (view === "more" && isWide()) view = "home";   // the sidebar already lists everything
  drawTabs();
  if (view === "home") return data.user.owner ? drawOwnerHome() : drawStaffHome();
  if (view === "stock") return drawStock();
  if (view === "more") return drawMore();
  const n = Number(view.slice(5));
  if (ITEM_PAGES[n]) return ITEM_PAGES[n]();
  view = "home";
  render();
}

// The server decides whether this user may open the item (PermissionDeniedException if not).
async function openItem(n) {
  try {
    await api("check", { item: n });
    if (n === 1 || n === 2) return openRecord(n === 1 ? "purchase" : "sale");
    if (n === 3) return go("stock");
    if (n === 11) return go("item-8");   // the AI button lives on each alert
    go("item-" + n);
  } catch (e) {
    showError(e);
  }
}

// ---------- home ----------

// The navy card at the top of home: the one number that matters most, and where to go next.
function hero(label, value, note, target, cta) {
  return `<section class="hero"><p class="hero-label">${esc(label)}</p>
    <p class="hero-value kpi-value">${esc(value)}</p><p class="hero-note">${note}</p>
    ${target ? `<button class="hero-cta" type="button" data-go="${target}">${esc(cta)} ${icon("right")}</button>` : ""}</section>`;
}

// One key figure: label, number in mono, and what it is measured against. Clicking opens the page behind it.
function kpi(label, value, note, target, cls, iconName, tone) {
  const tag = target ? "button" : "div";
  return `<${tag} class="kpi ${cls || ""}" ${target ? `type="button" data-go="${target}"` : ""}>
    ${iconName ? `<span class="kpi-icon ${tone || ""}">${icon(iconName)}</span>` : ""}
    <span class="kpi-label">${esc(label)}</span><span class="kpi-value ${cls === "bad" ? "bad" : ""}">${esc(value)}</span>
    <span class="kpi-note">${esc(note)}</span></${tag}>`;
}

function bindStats() {
  document.querySelectorAll("[data-go]").forEach((b) => b.addEventListener("click", () => {
    const target = b.dataset.go;
    if (target.startsWith("item-")) openItem(Number(target.slice(5)));
    else go(target);
  }));
}

function drawOwnerHome() {
  const layout = HOME_LAYOUTS[sessionStorage.getItem("look")];
  if (layout) {
    $("page").innerHTML = layout();
    bindStats();
    bindAlerts();
    bindLayoutExtras();
    if (!homeCounted) {
      homeCounted = true;
      countFigures($("page"));
    }
    return;
  }
  const d = data.dashboard;
  const n = data.products.length;
  $("page").innerHTML = `
    <header class="page-head"><h1 class="page-title">Overview</h1>
      <p class="page-sub">Cost of each product's latest delivery, compared with the three deliveries before it</p></header>
    ${hero("Extra paid on the latest deliveries", d.extraCost,
      d.alerts > 0 ? `${icon("up")} ${d.alerts === 1 ? "1 product" : d.alerts + " products"} came in above the earlier average. Choose one below to draft a message to the supplier`
        : "No price hikes right now", d.alerts > 0 ? "item-8" : "", "See price hikes")}
    <div class="stat-cards">
      ${kpi("Price hikes", d.alerts, "rise above " + pct(data.settings.threshold) + "%", "item-8", "", "up", "orange")}
      ${kpi("Below target margin", d.belowTarget, "target " + pct(data.settings.target) + "%, of " + n, "stock", "", "tag", "red")}
      ${kpi("Low stock", d.lowStock, d.lowLevel + " or fewer left", "stock", d.lowStock > 0 ? "bad" : "", "box", "blue")}
    </div>
    ${alertsSection("h2")}
    ${marginSection()}`;
  bindStats();
  bindAlerts();
  if (!homeCounted) {
    homeCounted = true;
    countFigures($("page"));
  }
}

// ---------- home layout previews (?look=...): four arrangements of the same data, to pick one ----------
// They only rearrange what Java already worked out; the price-hike detail and AI flow are the same alertCard everywhere.

let novaFilter = "all";   // nova: which chip is on
let novaPick = "";        // nova: product shown in the side panel

function avatar(name, i) {
  return `<span class="av av${i % 5}" aria-hidden="true">${esc(name.charAt(0))}</span>`;
}

function pickFirstAlert() {
  if (!data.alerts.some((a) => a.id === selectedAlert)) selectedAlert = data.alerts.length ? data.alerts[0].id : "";
  return data.alerts.find((a) => a.id === selectedAlert);
}

// A short list inside a card: avatar, name, a line under it, a value on the right.
function miniList(items, sub, side, empty) {
  if (!items.length) return `<p class="mini-empty">${esc(empty)}</p>`;
  return `<ul class="mini">${items.map((p, i) => `<li>${avatar(p.name, i)}<span class="mini-main"><b>${esc(p.name)}</b><small>${sub(p)}</small></span>
    <span class="mini-side">${side(p)}</span></li>`).join("")}</ul>`;
}

function shopFacts() {
  const d = data.dashboard;
  return `<dl class="kv">
    <div><dt>Products</dt><dd class="num">${d.products}</dd></div>
    <div><dt>Units in stock</dt><dd class="num">${d.totalStock}</dd></div>
    <div><dt>Target margin</dt><dd class="num">${esc(pct(data.settings.target))}%</dd></div>
    <div><dt>Alert when cost rises over</dt><dd class="num">${esc(pct(data.settings.threshold))}%</dd></div>
    <div><dt>Low stock means</dt><dd class="num">${d.lowLevel} or fewer</dd></div></dl>`;
}

const lowProducts = () => data.products.filter((p) => p.low);
const belowProducts = () => data.products.filter((p) => p.below);

// 1. SuperMart: four figures in a row, one big card with product tabs and the cost chart, a summary card beside it, two lists under.
function homeSupermart() {
  const d = data.dashboard;
  const chosen = pickFirstAlert();
  const fig = (label, value, unit, target, ic, bad) => `<button class="sm-kpi" type="button" data-go="${target}">
      <span class="sm-kpi-label">${esc(label)}</span><span class="sm-kpi-row"><b class="kpi-value ${bad ? "bad" : ""}">${esc(value)}</b> <small>${esc(unit)}</small></span>
      <span class="sm-kpi-icon">${icon(ic)}</span></button>`;
  return `<header class="sm-head"><h1 class="page-title">Dashboard</h1>${data.alerts.length ? languageSeg() : ""}</header>
    <div class="sm-kpis">
      ${fig("Extra paid on latest deliveries", d.extraCost, "", "item-8", "up")}
      ${fig("Price hikes", d.alerts, "products", "item-8", "bell")}
      ${fig("Below target", d.belowTarget, "of " + d.products, "stock", "tag")}
      ${fig("Low stock", d.lowStock, d.lowLevel + " or fewer left", "stock", "box", d.lowStock > 0)}
    </div>
    <div class="sm-grid">
      <section class="card sm-main">
        ${data.alerts.length ? `<div class="sm-tabs" role="tablist" aria-label="Products with a price hike">${data.alerts.map((a) =>
          `<button type="button" role="tab" aria-selected="${a.id === selectedAlert}" data-pick="${esc(a.id)}">${esc(a.product)}</button>`).join("")}</div>
          ${chosen ? alertCard(chosen) : ""}` : `<p class="mini-empty">No price hikes right now</p>`}
      </section>
      <aside class="card sm-side"><h3>Shop summary</h3>${shopFacts()}</aside>
    </div>
    <div class="sm-grid2">
      <section class="card"><h3>Below target margin</h3>${miniList(belowProducts(), (p) => `sells at RM${esc(p.price)}`, (p) => `<span class="num bad">${esc(p.margin)}</span>`, "Every product is on target")}</section>
      <section class="card"><h3>Running low</h3>${miniList(lowProducts(), (p) => esc(p.id), (p) => `<span class="num bad">${p.stock} left</span>`, "Nothing is running low")}</section>
    </div>`;
}

// 2. DreamsPOS: welcome line, a low-stock strip, solid colour tiles, small white figures, then three lists side by side.
function homeDreams() {
  const d = data.dashboard;
  const low = lowProducts();
  if (!data.alerts.some((a) => a.id === selectedAlert)) selectedAlert = isWide() && data.alerts.length ? data.alerts[0].id : "";
  const chosen = data.alerts.find((a) => a.id === selectedAlert);
  const detail = chosen ? `<section class="dr-detail-wrap"><div class="section"><h2>${esc(chosen.product)}</h2>${languageSeg()}</div><div class="card dr-detail">${alertCard(chosen)}</div></section>` : "";
  const tile = (cls, label, value, target, ic) => `<button class="dr-tile ${cls}" type="button" data-go="${target}">
      <span class="dr-tile-icon">${icon(ic)}</span><span><small>${esc(label)}</small><b class="kpi-value">${esc(value)}</b></span></button>`;
  const mini = (label, value, ic, cls, target) => `<button class="dr-mini" type="button" data-go="${target}"><span><b class="num">${esc(value)}</b><small>${esc(label)}</small></span>
      <span class="dr-mini-icon ${cls}">${icon(ic)}</span><span class="dr-mini-foot">View all</span></button>`;
  return `<header class="dr-head"><div><h1 class="page-title">Welcome, ${esc(data.user.name)}</h1>
      <p class="page-sub">You have <b>${d.alerts} price ${d.alerts === 1 ? "hike" : "hikes"}</b> to check today</p></div>
      <button class="primary" type="button" data-rec="purchase">${icon("plus")} Record purchase</button></header>
    ${low.length ? `<div class="dr-strip" role="status">${icon("warn")}<span>Your product <b>${esc(low[0].name)}</b> is running low, only ${low[0].stock} left.
      <button class="dr-link" type="button" data-rec="purchase">Record a purchase</button></span></div>` : ""}
    <div class="dr-tiles">
      ${tile("t-orange", "Extra paid on latest deliveries", d.extraCost, "item-8", "up")}
      ${tile("t-navy", "Price hikes", d.alerts, "item-8", "bell")}
      ${tile("t-teal", "Below target margin", d.belowTarget, "stock", "tag")}
      ${tile("t-blue", "Low stock", d.lowStock, "stock", "box")}
    </div>
    <div class="dr-minis">
      ${mini("Products", d.products, "grid", "c1", "stock")}
      ${mini("Units in stock", d.totalStock, "box", "c2", "stock")}
      ${mini("Target margin", pct(data.settings.target) + "%", "sliders", "c3", "item-7")}
      ${mini("Alert threshold", pct(data.settings.threshold) + "%", "bell", "c4", "item-7")}
    </div>
    <div class="dr-cols">
      <section class="card dr-col"><header><h3><span class="dr-h-icon c1">${icon("up")}</span>Price hikes</h3><button class="dr-link" type="button" data-go="item-8">View all</button></header>
        ${data.alerts.length ? `<ul class="mini">${data.alerts.map((a, i) => `<li><button class="mini-btn ${a.id === selectedAlert ? "on" : ""}" type="button" data-pick="${esc(a.id)}">${avatar(a.product, i)}
          <span class="mini-main"><b>${esc(a.product)}</b><small>${esc(a.supplier)} · ${esc(a.extra)} extra</small></span><span class="badge">${esc(a.rise)}</span></button></li>`).join("")}</ul>`
          : `<p class="mini-empty">No price hikes right now</p>`}</section>
      ${isWide() ? "" : detail}
      <section class="card dr-col"><header><h3><span class="dr-h-icon c2">${icon("warn")}</span>Low stock products</h3><button class="dr-link" type="button" data-go="stock">View all</button></header>
        ${miniList(low, (p) => "ID: " + esc(p.id), (p) => `<small>In stock</small><b class="num warn-num">${String(p.stock).padStart(2, "0")}</b>`, "Nothing is running low")}</section>
      <section class="card dr-col"><header><h3><span class="dr-h-icon c3">${icon("tag")}</span>Below target margin</h3><button class="dr-link" type="button" data-go="stock">View all</button></header>
        ${miniList(belowProducts(), (p) => `sells at RM${esc(p.price)}`, (p) => `<small>Margin</small><b class="num bad">${esc(p.margin)}</b>`, "Every product is on target")}</section>
    </div>
    ${isWide() ? detail : ""}`;
}

// 3. POSNova: filter chips, a grid of product cards (like a POS menu), and a side panel for the chosen product.
function homeNova() {
  const d = data.dashboard;
  const filters = [["all", "All products", data.products.length, "grid"], ["hike", "Price hikes", d.alerts, "up"],
    ["below", "Below target", d.belowTarget, "tag"], ["low", "Low stock", d.lowStock, "box"]];
  const alertOf = (id) => data.alerts.find((a) => a.id === id);
  const shown = data.products.filter((p) => novaFilter === "all" || (novaFilter === "hike" && alertOf(p.id))
    || (novaFilter === "below" && p.below) || (novaFilter === "low" && p.low));
  if (!data.products.some((p) => p.id === novaPick)) novaPick = data.alerts.length ? data.alerts[0].id : (data.products[0] || {}).id || "";
  const picked = data.products.find((p) => p.id === novaPick);
  const pickedAlert = picked && alertOf(picked.id);
  if (pickedAlert) selectedAlert = pickedAlert.id;
  const panel = !picked ? "" : pickedAlert ? alertCard(pickedAlert) : `<article class="nv-product">
      <header>${avatar(picked.name, 0)}<div><h3>${esc(picked.name)}</h3><p>${esc(picked.id)} · no price hike</p></div></header>
      <dl class="kv">
        <div><dt>Sells at</dt><dd class="num">RM${esc(picked.price)}</dd></div>
        <div><dt>Latest cost</dt><dd class="num">${picked.cost === "-" ? "Not bought yet" : "RM" + esc(picked.cost)}</dd></div>
        <div><dt>Margin</dt><dd class="num ${picked.below ? "bad" : ""}">${esc(picked.margin)}</dd></div>
        <div><dt>In stock</dt><dd class="num ${picked.low ? "bad" : ""}">${picked.stock}</dd></div></dl>
      ${picked.lastPaid ? `<p class="hint">${esc(picked.lastPaid)}</p>` : ""}
      <div class="nv-actions"><button class="primary" type="button" data-rec="purchase">${icon("plus")} Record purchase</button>
      <button class="ghost" type="button" data-rec="sale">Record sale</button></div></article>`;
  return `<header class="nv-head"><div><h1 class="page-title">Products</h1><p class="page-sub">Extra paid on the latest deliveries: <b class="num">${esc(d.extraCost)}</b></p></div>
      ${data.alerts.length ? languageSeg() : ""}</header>
    <div class="nv-chips" role="radiogroup" aria-label="Show">${filters.map(([key, label, count, ic]) =>
      `<button type="button" role="radio" aria-checked="${novaFilter === key}" data-filter="${key}"><span class="nv-chip-icon">${icon(ic)}</span>
        <span><b>${esc(label)}</b><small>${count} ${count === 1 ? "item" : "items"}</small></span></button>`).join("")}</div>
    <div class="nv-layout">
      <div class="nv-grid">${shown.length ? shown.map((p, i) => {
        const a = alertOf(p.id);
        return `<button class="nv-card ${p.id === novaPick ? "on" : ""}" type="button" data-nv="${esc(p.id)}">
          ${avatar(p.name, i)}<b>${esc(p.name)}</b><span class="nv-price num">RM${esc(p.price)}</span>
          <span class="nv-tags">${a ? `<span class="badge">${esc(a.rise)}</span>` : ""}${p.below ? `<span class="nv-tag red">${esc(p.margin)}</span>` : ""}
          <span class="nv-tag ${p.low ? "red" : ""}">${p.stock} left</span></span></button>`;
      }).join("") : `<p class="mini-empty">Nothing in this group</p>`}</div>
      <aside class="card nv-panel" id="nvPanel">${panel}</aside>
    </div>`;
}

// 4. Untitled UI: a welcome header with actions, one wide chart card with bars and side figures, a product table, then the price-hike list.
function homeUntitled() {
  const d = data.dashboard;
  // bar lengths only scale the drawing to the biggest amount; the amounts themselves come from Java
  const amounts = data.alerts.map((a) => parseFloat(String(a.extra).replace(/[^0-9.]/g, "")) || 0);
  const most = Math.max(1, ...amounts);
  const statusCls = (s) => s === "OK" ? "ok" : s === "No purchase yet" ? "" : "warn";
  return `<header class="ut-head"><div><h1 class="page-title">Welcome back, ${esc(data.user.name)}</h1>
      <p class="page-sub">Track supplier costs, margins and stock in one place</p></div>
      <div class="ut-actions"><button class="ghost" type="button" data-go="item-9">${icon("file")} Profit report</button>
      <button class="primary" type="button" data-rec="purchase">${icon("plus")} Record</button></div></header>
    <div class="ut-tabs"><button type="button" class="on">Overview</button><button type="button" data-go="item-8">Price hikes</button>
      <button type="button" data-go="stock">Stock</button><button type="button" data-go="item-12">History</button></div>
    <section class="card ut-chart">
      <div class="ut-chart-main"><p class="ut-label">Extra paid on the latest deliveries</p>
        <p class="ut-big"><b class="kpi-value">${esc(d.extraCost)}</b><span class="ut-delta">${icon("up")} ${d.alerts} ${d.alerts === 1 ? "product" : "products"}</span></p>
        <div class="ut-bars">${data.alerts.map((a, i) => `<div class="ut-bar"><span class="ut-bar-name">${esc(a.product)}</span>
          <span class="ut-bar-track"><span style="width:${(amounts[i] / most * 100).toFixed(0)}%"></span></span><span class="num">${esc(a.extra)}</span></div>`).join("")
          || `<p class="mini-empty">No price hikes right now</p>`}</div></div>
      <div class="ut-side">
        <button type="button" data-go="item-8"><small>Price hikes</small><b class="kpi-value">${d.alerts}</b></button>
        <button type="button" data-go="stock"><small>Below target margin</small><b class="kpi-value">${d.belowTarget}</b></button>
        <button type="button" data-go="stock"><small>Low stock</small><b class="kpi-value ${d.lowStock ? "bad" : ""}">${d.lowStock}</b></button></div>
    </section>
    <section class="card ut-table"><header><h3>Products <span class="count">${d.products}</span></h3><button class="ghost small" type="button" data-go="stock">View all</button></header>
      <div class="ut-row ut-th"><span>Product</span><span>Stock</span><span>Margin</span><span>Status</span></div>
      ${data.products.map((p, i) => `<div class="ut-row"><span class="ut-prod">${avatar(p.name, i)}<span><b>${esc(p.name)}</b><small>${esc(p.id)}</small></span></span>
        <span class="num ${p.low ? "bad" : ""}">${p.stock}</span><span class="num">${esc(p.margin)}</span><span><span class="status ${statusCls(p.status)}">${esc(p.status)}</span></span></div>`).join("")}
    </section>
    ${alertsSection("h2")}`;
}

const HOME_LAYOUTS = { supermart: homeSupermart, dreams: homeDreams, nova: homeNova, untitled: homeUntitled };

function bindLayoutExtras() {
  document.querySelectorAll("[data-rec]").forEach((b) => b.addEventListener("click", () => openRecord(b.dataset.rec)));
  document.querySelectorAll("[data-filter]").forEach((b) => b.addEventListener("click", () => { novaFilter = b.dataset.filter; render(); }));
  document.querySelectorAll("[data-nv]").forEach((b) => b.addEventListener("click", () => {
    novaPick = b.dataset.nv;
    render();
    if (!isWide()) $("nvPanel").scrollIntoView({ block: "start", behavior: "smooth" });
  }));
}

function drawStaffHome() {
  const d = data.dashboard;
  const low = data.products.filter((p) => p.low);
  $("page").innerHTML = `
    <header class="page-head"><h1 class="page-title">Overview</h1>
      <p class="page-sub">Record every delivery and sale so the owner's numbers stay right</p></header>
    ${hero("Stock in the shop", d.totalStock + " units", "across " + d.products + " products", "stock", "View stock")}
    <div class="stat-cards two">
      ${kpi("Products", d.products, "in the shop", "stock", "", "grid", "blue")}
      ${kpi("Low stock", d.lowStock, d.lowLevel + " or fewer left", "stock", d.lowStock > 0 ? "bad" : "", "box", "orange")}
    </div>
    <div class="actions" style="margin-top:16px">
      <button class="primary" type="button" id="recBuy">${icon("plus")} Record a purchase</button>
      <button class="ghost" type="button" id="recSell">Record a sale</button>
    </div>
    <div class="section"><h2>Running low<span class="count">${low.length}</span></h2></div>
    ${low.length === 0 ? `<div class="card empty"><b>Nothing is running low</b>Every product has more than ${d.lowLevel} units</div>`
      : `<ul class="list">${low.map(productRow).join("")}</ul>`}`;
  bindStats();
  $("recBuy").addEventListener("click", () => openRecord("purchase"));
  $("recSell").addEventListener("click", () => openRecord("sale"));
}

// ---------- price hikes: table + detail with the cost chart and the AI draft ----------

// The one chart: the cost of each recent delivery, the earlier average (dashed) and the latest delivery in orange.
// Every value comes from Java; this only places them on the screen.
function costChart(a) {
  const v = a.trend;
  if (v.length < 2) return "";
  const avg = parseFloat(a.before.replace("RM", ""));
  // Drawn at about the width it is shown at, so the labels keep their real size.
  const w = Math.max(300, Math.min(720, ($("page").clientWidth || 360) - (isWide() ? 520 : 64))), h = 200, left = 44, right = 12, top = 12, bottom = 28;
  const lo = Math.min(avg, ...v), hi = Math.max(avg, ...v);
  const padY = (hi - lo) * 0.15 || 1;
  const y = (c) => top + (hi + padY - c) / (hi - lo + 2 * padY) * (h - top - bottom);
  const x = (i) => left + i * (w - left - right) / (v.length - 1);
  const pts = v.map((c, i) => x(i).toFixed(1) + "," + y(c).toFixed(1));
  const last = v.length - 1;
  const grid = [hi, (hi + lo) / 2, lo].map((c) => `<line x1="${left}" x2="${w - right}" y1="${y(c).toFixed(1)}" y2="${y(c).toFixed(1)}" stroke="rgba(23,23,23,.07)"/>
      <text x="${left - 8}" y="${(y(c) + 4).toFixed(1)}" text-anchor="end">${c.toFixed(2)}</text>`).join("");
  const xs = v.map((c, i) => `<text x="${x(i).toFixed(1)}" y="${h - 8}" text-anchor="${i === 0 ? "start" : i === last ? "end" : "middle"}">${i === last ? "Latest" : "#" + (i + 1)}</text>`).join("");
  // Animation timing (seconds): the earlier deliveries draw first, then the hike rises to the latest cost.
  const drawTime = 0.7, hikeAt = 0.75, hikeTime = 0.55;
  const dots = v.map((c, i) => `<circle class="pt ${i === last ? "now" : ""}" style="animation-delay:${i === last ? hikeAt + hikeTime : i * drawTime / Math.max(1, last - 1)}s"
      cx="${x(i).toFixed(1)}" cy="${y(c).toFixed(1)}" r="${i === last ? 4 : 3}" fill="${i === last ? "#c73a16" : "#fff"}" stroke="${i === last ? "#c73a16" : "#a3a3a3"}" stroke-width="1.5"/>`).join("");
  const riseLabel = `<text class="rise-label" style="animation-delay:${hikeAt + hikeTime}s" x="${(x(last) - 10).toFixed(1)}" y="${(y(v[last]) + 4).toFixed(1)}" text-anchor="end">${esc(a.rise)}</text>`;
  return `<div class="chart">
    <svg viewBox="0 0 ${w} ${h}" role="img" aria-label="Cost of the last ${v.length} deliveries: RM${v.map((c) => c.toFixed(2)).join(", RM")}. Earlier average ${esc(a.before)}.">
      ${grid}
      <line x1="${left}" x2="${w - right}" y1="${y(avg).toFixed(1)}" y2="${y(avg).toFixed(1)}" stroke="#525252" stroke-dasharray="4 4" vector-effect="non-scaling-stroke"/>
      <polyline class="draw" pathLength="1" style="animation-duration:${drawTime}s" points="${pts.slice(0, last).join(" ")}" fill="none" stroke="#a3a3a3" stroke-width="2"/>
      <polyline class="draw" pathLength="1" style="animation-delay:${hikeAt}s;animation-duration:${hikeTime}s" points="${pts[last - 1]} ${pts[last]}" fill="none" stroke="#c73a16" stroke-width="2"/>
      ${dots}${riseLabel}${xs}
    </svg></div>
    <div class="chart-legend"><span><i></i>Cost per delivery (RM)</span><span><i class="avg"></i>Average of the 3 before: ${esc(a.before)}</span><span><i class="now"></i>Latest: ${esc(a.latest)}</span></div>`;
}

// One Malay | English | Manglish switch for every AI request; the choice is remembered.
function languageSeg() {
  return `<div class="lang-pick"><span>Message language</span><div class="seg" role="radiogroup" aria-label="Message language">${data.languages.map((l, i) =>
    `<button type="button" role="radio" aria-checked="${i === msgLang}" data-lang="${i}">${esc(SHORT_LANG[i] || l)}</button>`).join("")}</div></div>`;
}

function bindLanguage() {
  document.querySelectorAll("[data-lang]").forEach((b) => b.addEventListener("click", () => {
    msgLang = Number(b.dataset.lang);
    localStorage.setItem("msgLang", msgLang);
    document.querySelectorAll("[data-lang]").forEach((x) => x.setAttribute("aria-checked", String(Number(x.dataset.lang) === msgLang)));
    document.querySelectorAll(".ai-go .lang-name").forEach((x) => { x.textContent = SHORT_LANG[msgLang]; });
  }));
}

function aiButtonText(again) {
  return `${icon("message")}<span>${again ? "Draft again" : "Draft supplier message"} in <span class="lang-name">${esc(SHORT_LANG[msgLang])}</span></span>`;
}

function alertCard(a) {
  return `
    <article class="alert-card" data-id="${esc(a.id)}">
      <header>
        <div><h3>${esc(a.product)}</h3><p>Latest delivery from ${esc(a.supplier)}</p></div>
        <span class="rise badge">${esc(a.rise)}</span>
      </header>
      ${a.cheapest === "-" ? "" : `<p class="cheap"><span class="badge info">Cheapest latest price ${esc(a.cheapest)}</span></p>`}
      ${costChart(a)}
      <dl class="facts">
        <div><dt>Cost, earlier average to latest</dt><dd class="num">${esc(a.before)} &rarr; ${esc(a.latest)}</dd></div>
        <div><dt>Extra paid on this delivery</dt><dd class="num key">${esc(a.extra)}</dd></div>
        <div><dt>Margin now</dt><dd class="num">${esc(a.margin)}</dd></div>
      </dl>
      <button class="primary ai-go" type="button">${aiButtonText(!!aiReplies[a.id])}</button>
      <div class="ai-out ${aiReplies[a.id] ? "" : "hidden"}">${aiReplies[a.id] ? replyHtml(aiReplies[a.id]) : ""}</div>
    </article>`;
}

// The price-hike table. On a computer the chosen row's detail sits on the right;
// on a phone or iPad in portrait it opens under the row.
function alertsSection(headTag) {
  const count = data.alerts.length;
  const head = `<div class="section"><${headTag}>Price hikes<span class="count">${count}</span></${headTag}>${count ? languageSeg() : ""}</div>`;
  if (count === 0) {
    return head + `<div class="card empty"><b>No price hikes right now</b>Every latest delivery is within ${esc(pct(data.settings.threshold))}% of the ones before it</div>`;
  }
  // a computer always shows one detail panel; a phone starts with every row closed
  if (!data.alerts.some((a) => a.id === selectedAlert)) selectedAlert = isWide() ? data.alerts[0].id : "";
  const chosen = data.alerts.find((a) => a.id === selectedAlert);
  const rows = data.alerts.map((a) => {
    const on = a.id === selectedAlert;
    return `<button class="trow ${on ? "on" : ""}" type="button" aria-expanded="${on}" data-pick="${esc(a.id)}">
        <span><b>${esc(a.product)}</b><small>${esc(a.supplier)}</small></span>
        <span class="r"><span class="badge">${esc(a.rise)}</span></span><span class="r num">${esc(a.extra)}</span></button>`
      + (on && !isWide() ? `<div class="detail-inline">${alertCard(a)}</div>` : "");
  }).join("");
  const table = `<div class="table"><div class="thead"><span>Product</span><span class="r">Rise</span><span class="r">Extra paid</span></div>${rows}</div>`;
  return head + (isWide() ? `<div class="split">${table}<div class="card detail">${alertCard(chosen)}</div></div>` : table);
}

function bindAlerts() {
  bindLanguage();
  document.querySelectorAll("[data-pick]").forEach((b) => b.addEventListener("click", () => {
    const id = b.dataset.pick;
    selectedAlert = id === selectedAlert && !isWide() ? "" : id;   // tapping an open row on a phone closes it
    render();
    const row = document.querySelector(`[data-pick="${CSS.escape(id)}"]`);
    if (row && selectedAlert && !isWide()) row.scrollIntoView({ block: "nearest", behavior: "smooth" });
  }));
  document.querySelectorAll(".alert-card").forEach((card) => {
    card.querySelector(".ai-go").addEventListener("click", () => askAI(card));
    bindCopy(card);
  });
}

function replyHtml(reply) {
  if (!reply.ok) {
    return `<div class="ai-note"><b>AI is off right now, so here is a ready message you can edit</b>
      It uses the same numbers. Everything else in the app still works.<small class="code">AIServiceException: ${esc(reply.reason)}</small></div>
      <div class="msg-head"><p class="ai-label">Message for the supplier</p>
      <button class="ghost small copy" type="button">${icon("copy")} Copy</button></div>
      <div class="msg">${esc(reply.message)}</div>`;
  }
  return `<p class="ai-label">What happened</p><p class="explain">${esc(reply.explain)}</p>
    <div class="msg-head"><p class="ai-label">Message for the supplier</p>
    <button class="ghost small copy" type="button">${icon("copy")} Copy</button></div>
    <div class="msg">${esc(reply.message)}</div>`;
}

function bindCopy(card) {
  const copy = card.querySelector(".copy");
  if (!copy) return;
  copy.addEventListener("click", async () => {
    try {
      await navigator.clipboard.writeText(aiReplies[card.dataset.id].message);
      toast("ok", "Copied. Paste it into WhatsApp.");
    } catch (e) {
      toast("warn", "Copy is blocked here. Select the text and copy it by hand.");
    }
  });
}

async function askAI(card) {
  const button = card.querySelector(".ai-go");
  const out = card.querySelector(".ai-out");
  button.disabled = true;
  button.innerHTML = `${icon("message")}<span>Writing in ${esc(SHORT_LANG[msgLang])}...</span>`;
  out.classList.remove("hidden");
  out.innerHTML = `<div class="ai-note">Writing your message to the supplier. This takes a few seconds.</div>`;
  try {
    const reply = await api("ai", { product: card.dataset.id, language: msgLang });
    aiReplies[card.dataset.id] = reply;
    out.innerHTML = replyHtml(reply);
    bindCopy(card);
    if (reply.ok) toast("ok", "The message is also saved in the AI log.", "Message ready");
  } catch (e) {
    out.classList.add("hidden");
    showError(e);
  }
  button.disabled = false;
  button.innerHTML = aiButtonText(true);
}

// ---------- stock ----------

function productRow(p) {
  const owner = data.user.owner;
  let side = `<span class="num ${p.low ? "low" : ""}">${p.stock} left</span>`;
  let sub = `${esc(p.id)} · sells at <span class="num">RM${esc(p.price)}</span>`;
  if (owner) {
    const cls = p.status === "OK" ? "ok" : p.status === "No purchase yet" ? "" : "warn";
    side += `<span class="status ${cls}">${esc(p.status)}</span>`;
    sub += p.cost === "-" ? "" : ` · cost <span class="num">RM${esc(p.cost)}</span> · margin <span class="num">${esc(p.margin)}</span>`;
  }
  return `<li class="row"><div class="row-main"><b>${esc(p.name)}</b><span>${sub}</span></div><div class="row-side">${side}</div></li>`;
}

// Products selling below the owner's target margin. Java decides which ones ("below"); JS only lists them.
function marginSection() {
  const below = data.products.filter((p) => p.below);
  if (below.length === 0) return "";
  return `<div class="section"><h2>Below your ${esc(pct(data.settings.target))}% target margin<span class="count">${below.length}</span></h2></div>
    <ul class="list">${below.map(productRow).join("")}</ul>`;
}

let stockQuery = "";

function drawStock() {
  $("page").innerHTML = `<header class="page-head"><h1 class="page-title">Stock</h1>
    <p class="page-sub">${data.products.length} products. Red means ${data.dashboard.lowLevel} or fewer left${data.user.owner ? ". Margin uses the latest delivery cost" : ""}</p></header>
    <label class="search">${icon("search")}<input id="stockSearch" type="search" placeholder="Search by name or ID" value="${esc(stockQuery)}" autocomplete="off" aria-label="Search products"></label>
    <ul class="list" id="stockList">${data.products.map(productRow).join("")}</ul>`;
  let timer;
  $("stockSearch").addEventListener("input", (e) => {
    clearTimeout(timer);
    timer = setTimeout(() => searchStock(e.target.value), 250);
  });
  if (stockQuery) searchStock(stockQuery);
}

// The search itself runs in Java (Store.searchProducts loops over the products); the page shows the IDs it returns.
async function searchStock(q) {
  stockQuery = q;
  try {
    const reply = await api("search", { q });
    if (!$("stockList")) return;
    const found = data.products.filter((p) => reply.ids.includes(p.id));
    $("stockList").innerHTML = found.length ? found.map(productRow).join("")
      : `<li class="empty"><b>No product matches "${esc(q)}"</b>Try part of the name, like "milo", or an ID like P001</li>`;
  } catch (e) {
    showError(e);
  }
}

// ---------- more ----------

function drawMore() {
  const owner = data.user.owner;
  const row = (n) => {
    const locked = n > data.allowed;
    return `<li><button class="row ${locked ? "locked" : ""}" type="button" data-item="${n}">
      ${icon(locked ? "lock" : ITEM_ICONS[n])}
      <span class="row-main"><b>${esc(itemLabel(n))}</b>${locked ? "<span>Owner only</span>" : ""}</span>
      <span class="chev">${icon("right")}</span></button></li>`;
  };
  $("page").innerHTML = `<header class="page-head"><h1 class="page-title">More</h1>
    <p class="page-sub">${owner ? "Shop settings, reports and tools" : "These are for the owner. Staff can see them but not open them"}</p></header>
    <p class="group-title">Products and prices</p><ul class="list">${[4, 5, 6, 7].map(row).join("")}</ul>
    <p class="group-title">Insights</p><ul class="list">${[8, 9, 10, 11, 12].map(row).join("")}</ul>
    ${owner ? `<p class="group-title">Demo</p><ul class="list"><li><button class="row" type="button" id="reset">
      ${icon("reset")}<span class="row-main"><b>Reset demo data</b><span>Puts the shop back to how it started</span></span></button></li></ul>` : ""}`;
  document.querySelectorAll("[data-item]").forEach((b) => b.addEventListener("click", () => openItem(Number(b.dataset.item))));
  if (owner) {
    $("reset").addEventListener("click", (e) => confirmReset(e.currentTarget));
  }
}

// ---------- owner sub pages ----------

function subPage(heading, sub, body) {
  $("page").innerHTML = `<button class="back" type="button" id="back">${icon("left")} More</button>
    <header class="page-head"><h1 class="page-title">${esc(heading)}</h1><p class="page-sub">${esc(sub)}</p></header>${body}`;
  $("back").addEventListener("click", () => go("more"));
}

function productOptions() {
  return data.products.map((p) => `<option value="${esc(p.id)}">${esc(p.name)} (${esc(p.id)})</option>`).join("");
}

function supplierOptions(placeholder) {
  return (placeholder ? `<option value="">${esc(placeholder)}</option>` : "") + data.suppliers.map((s) => `<option value="${esc(s.id)}">${esc(s.name)}</option>`).join("");
}

// A form whose fields are sent to one API action; Java's reply is shown under it.
function formPage(heading, sub, fields, buttonText, action) {
  subPage(heading, sub, `<form class="card" id="f">${fields}<button class="primary wide" type="submit">${esc(buttonText)}</button>
    <div class="result hidden" id="result" role="status"></div></form>`);
  $("f").addEventListener("submit", async (event) => {
    event.preventDefault();
    const button = event.target.querySelector("button[type=submit]");
    button.disabled = true;
    try {
      const reply = await api(action, Object.fromEntries(new FormData(event.target)));
      $("result").className = "result" + (reply.warning ? " warn" : "");
      $("result").textContent = reply.message;
      // adding a product or supplier, or changing a price, is done: empty the boxes so it is not saved twice
      if (["product", "supplier", "price"].includes(action)) event.target.querySelectorAll("input").forEach((i) => { i.value = ""; });
      data = await api("state");
    } catch (e) {
      // the error stays next to the form that caused it
      $("result").className = "result error";
      $("result").setAttribute("role", "alert");
      $("result").innerHTML = `<b>${esc(errorTitle(e))}</b>${esc(e.message || "Something went wrong.")}`
        + (e.error ? `<small class="code">${esc(e.error)}</small>` : "");
    }
    button.disabled = false;
  });
}

const ITEM_PAGES = {
  4: () => formPage("Add a product", "New products start with 0 stock. Record a purchase to add stock",
    `<p class="sheet-info">The product ID (like P007) is made for you, so nobody can type it wrong</p>
     <label>Product name <input name="name" autocomplete="off"></label>
     <label>Selling price (RM) <input name="price" inputmode="decimal" autocomplete="off"></label>`, "Add product", "product"),
  5: () => formPage("Add a supplier", "Suppliers appear in the purchase form and the price comparison",
    `<p class="sheet-info">The supplier ID (like S004) is made for you</p>
     <label>Supplier name <input name="name" autocomplete="off"></label>
     <label>Phone number <input name="contact" type="tel" inputmode="tel" placeholder="e.g. 012-3456789" autocomplete="off"></label>`, "Add supplier", "supplier"),
  6: () => formPage("Change selling price", "Only the owner can change prices. The stock page shows cost and margin",
    `<label>Product <select name="product">${productOptions()}</select></label>
     <label>New selling price (RM) <input name="price" inputmode="decimal" autocomplete="off"></label>`, "Save price", "price"),
  7: () => formPage(itemLabel(7),
    "Products below the target margin are flagged. A cost rise above the threshold creates a price-hike alert",
    `<label>Target margin (%) <input name="target" inputmode="decimal" value="${esc(data.settings.target)}"></label>
     <label>Alert threshold (%) <input name="threshold" inputmode="decimal" value="${esc(data.settings.threshold)}"></label>`, "Save settings", "settings"),
  8: () => {
    subPage("Price-hike alerts", "Latest cost more than " + pct(data.settings.threshold) + "% above the average of the 3 deliveries before it",
      alertsSection("h2"));
    bindAlerts();
  },
  9: drawReport,
  12: drawHistory,
  10: () => formPage("Pricing simulation", "Try a target margin and see the price you would need. Nothing is changed",
    `<label>Product <select name="product">${productOptions()}</select></label>
     <label>Target margin to test (%) <input name="target" inputmode="decimal" value="${esc(data.settings.target)}"></label>`, "Calculate", "simulate"),
};

async function drawReport() {
  subPage("Profit report", "Margin = (selling price - latest cost) / selling price. Target margin " + pct(data.settings.target) + "%",
    `<div class="actions"><button class="secondary" type="button" id="save">${icon("file")} Save reports to file</button></div>
     <p class="group-title" id="repSummary">Loading...</p><ul class="list" id="repRows"></ul>
     <details class="text-version"><summary>Text version (what is saved to the file)</summary>
     <pre class="report" id="rep"></pre><pre class="report" id="rep2"></pre></details>`);
  $("save").addEventListener("click", async () => {
    try { toast("ok", (await api("save-reports")).message); } catch (e) { showError(e); }
  });
  try {
    const reply = await api("report");
    if (!$("repRows")) return;
    $("repSummary").textContent = `${reply.below} of ${reply.rows.length} products are below the target margin`;
    // row: ID, name, price, cost, margin, sold, revenue, below ("yes"/"no"), all formatted by Java
    $("repRows").innerHTML = reply.rows.map((r) => `<li class="row"><div class="row-main"><b>${esc(r[1])}</b>
      <span class="num">${esc(r[0])} · sells at RM${esc(r[2])} · cost ${r[3] === "-" ? "not bought yet" : "RM" + esc(r[3])}</span></div>
      <div class="row-side"><span class="num ${r[7] === "yes" ? "low" : ""}">${esc(r[4])}</span>
      <span class="status ${r[7] === "yes" ? "warn-text" : "ok"}">${r[7] === "yes" ? "Below target" : "On target"}</span>
      <span class="num muted">${esc(r[5])} sold · RM${esc(r[6])}</span></div></li>`).join("");
    $("rep").textContent = reply.profit;
    $("rep2").textContent = reply.alerts;
  } catch (e) {
    showError(e);
  }
}

// Who logged in and who changed what, newest first. Java writes each line; the page only lists them.
async function drawHistory() {
  subPage("History", "Every login and change, newest first, so you can see who keyed in a wrong delivery or price",
    `<p class="group-title">Recent purchases and sales</p><ul class="list" id="recent"><li class="empty">Loading...</li></ul>
    <p class="group-title">Who did what</p><ul class="list" id="hist"><li class="empty">Loading...</li></ul>`);
  try {
    const reply = await api("history");
    if (!$("hist")) return;
    $("recent").innerHTML = reply.records.length ? reply.records.map((r, i) => `<li class="row"><div class="row-main">
      <b>${esc(r.text)}</b></div><button class="small danger" type="button" data-cancel="${i}">Cancel</button></li>`).join("")
      : `<li class="empty"><b>No purchases or sales yet</b>Recorded deliveries and sales appear here</li>`;
    $("recent").querySelectorAll("[data-cancel]").forEach((b) => b.addEventListener("click", () => {
      const r = reply.records[Number(b.dataset.cancel)];
      const { text, ...record } = r; // everything Java sent except the display text
      confirmThen(b, "Tap again to cancel", () => cancelRecord(record));
    }));
    $("hist").innerHTML = reply.history.length ? reply.history.map((h) => `<li class="row"><div class="row-main">
      <b>${esc(h.action)}</b><span><span class="num">${esc(h.time)}</span> · ${esc(h.user)}</span></div></li>`).join("")
      : `<li class="empty"><b>No history yet</b>Logins and changes will appear here</li>`;
  } catch (e) {
    showError(e);
  }
}

// ---------- record sheet (purchase | sale) ----------

let sheetMode = "purchase";

let sheetOpener = null;   // the button that opened the sheet gets focus back when it closes

function openRecord(mode) {
  sheetMode = mode;
  sheetOpener = document.activeElement;
  $("sheet").classList.remove("hidden");
  drawSheet();
  $("recProduct").focus();
}

function closeSheet() {
  if ($("sheet").classList.contains("hidden")) return;
  $("sheet").classList.add("hidden");
  if (sheetOpener && document.contains(sheetOpener)) sheetOpener.focus();
}

// While the sheet is open, Tab and Shift+Tab move only between its own controls.
$("sheet").addEventListener("keydown", (e) => {
  if (e.key !== "Tab") return;
  const items = [...$("sheetPanel").querySelectorAll("button, select, input")].filter((el) => !el.disabled);
  const first = items[0];
  const last = items[items.length - 1];
  if (e.shiftKey && document.activeElement === first) { e.preventDefault(); last.focus(); }
  else if (!e.shiftKey && document.activeElement === last) { e.preventDefault(); first.focus(); }
});

$("sheet").querySelector("[data-close]").addEventListener("click", closeSheet);
document.addEventListener("keydown", (e) => { if (e.key === "Escape") closeSheet(); });

function drawSheet(keepProduct) {
  const buy = sheetMode === "purchase";
  $("sheetPanel").innerHTML = `
    <div class="sheet-head"><h2 id="sheetTitle">Record</h2>
      <button class="icon-btn" type="button" id="sheetClose" aria-label="Close">${icon("close")}</button></div>
    <div class="seg full" role="radiogroup" aria-label="Record type">
      <button type="button" role="radio" aria-checked="${buy}" data-mode="purchase">Purchase (stock in)</button>
      <button type="button" role="radio" aria-checked="${!buy}" data-mode="sale">Sale (stock out)</button>
    </div>
    <form id="recordForm">
      <label>Product <select name="product" id="recProduct">${productOptions()}</select></label>
      <p class="sheet-info" id="recInfo"></p>
      ${buy ? `<label>Supplier <select name="supplier">${supplierOptions("Choose supplier…")}</select></label>` : ""}
      <label>Quantity <input name="quantity" inputmode="numeric" placeholder="${buy ? "e.g. 10" : "e.g. 3"}" autocomplete="off"></label>
      ${buy ? `<label>Unit cost (RM) <input name="cost" inputmode="decimal" placeholder="e.g. 12.50" autocomplete="off"></label>` : ""}
      <p class="sheet-error hidden" id="recError" role="alert"></p>
      <button class="primary wide" type="submit">${buy ? "Save purchase" : "Save sale"}</button>
      <p class="hint">${buy ? "We compare the new cost with the last 3 deliveries and warn you about a price hike."
        : "Uses the current selling price. You cannot sell more than you have."}</p>
    </form>`;
  if (keepProduct) $("recProduct").value = keepProduct;
  const info = () => {
    const p = data.products.find((x) => x.id === $("recProduct").value);
    $("recInfo").textContent = p ? `${p.stock} in stock · sells at RM${p.price}` + (sheetMode === "purchase" ? `\n${p.lastPaid}` : "") : "";
  };
  info();
  $("recProduct").addEventListener("change", info);
  $("sheetClose").addEventListener("click", closeSheet);
  $("sheetPanel").querySelectorAll("[data-mode]").forEach((b) => b.addEventListener("click", () => {
    sheetMode = b.dataset.mode;
    drawSheet($("recProduct").value);
    $("sheetPanel").querySelector(`[data-mode="${sheetMode}"]`).focus();
  }));
  $("recordForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const button = event.target.querySelector("button[type=submit]");
    button.disabled = true;
    try {
      const reply = await api(sheetMode, Object.fromEntries(new FormData(event.target)));
      closeSheet();
      toast(reply.warning ? "warn" : "ok", reply.message, reply.warning ? "Price-hike alert" : "Saved", { undo: reply.undo });
      await refresh();
    } catch (e) {
      // shown inside the sheet, so it never covers the Save button on a phone
      $("recError").innerHTML = `<b>${esc(errorTitle(e))}</b>${esc(e.message || "Something went wrong.")}`
        + (e.error ? `<small class="code">${esc(e.error)}</small>` : "");
      $("recError").classList.remove("hidden");
      button.disabled = false;
    }
  });
}

// ---------- start ----------
view = location.hash.slice(1) || "home";
if (token) {
  loadState().catch(showLogin);
} else {
  showLogin();
}

// Login preview: replays the demo shop's November deliveries in date order. Rises above the 10% alert threshold
// add to the total, which ends at the dashboard's RM203.00. Numbers are demo-data (latest cost vs the 3 before it).
(function previewFeed() {
  const feed = document.getElementById("previewFeed"), total = document.getElementById("previewTotal");
  if (!feed || !total || matchMedia("(prefers-reduced-motion: reduce)").matches) return;   // static card stays
  const deliveries = [
    ["Milo 1kg", "Borong Jaya Trading", 14.0, 70.00],
    ["Beras Wangi 10kg", "Ah Seng Wholesale", 2.3, 7.67],
    ["Serbuk Teh 1kg", "Ah Seng Wholesale", 1.7, 2.40],
    ["Minyak Masak 5kg", "Pemborong Seri Murni", 17.1, 70.00],
    ["Telur Gred A (30 biji)", "Borong Jaya Trading", 16.0, 63.00]];
  let i = 0, sum = 0;
  const show = v => { total.textContent = "RM" + v.toFixed(2); };
  function countTo(to) {
    const from = sum, t0 = performance.now();
    sum = to;
    requestAnimationFrame(function step(t) {
      const k = Math.min((t - t0) / 700, 1);
      show(from + (to - from) * k);
      if (k < 1) requestAnimationFrame(step);
    });
  }
  function leave(row) { row.classList.remove("in"); row.classList.add("out"); setTimeout(() => row.remove(), 600); }
  function tick() {
    if (feed.offsetParent === null) return;   // hidden: phone layout or logged in
    if (i === deliveries.length) {            // end of the month: clear and start again
      i = 0; sum = 0; show(0);
      feed.querySelectorAll(".trow").forEach(leave);
      setTimeout(tick, 700);   // don't sit on an empty card for a whole beat
      return;
    }
    const [name, supplier, rise, extra] = deliveries[i++], hike = rise >= 10;
    const row = document.createElement("div");
    row.className = "trow in";
    row.innerHTML = `<span><b>${name}</b><small>${supplier}</small></span>`
      + `<span class="r"><span class="badge${hike ? "" : " info"}">+${rise.toFixed(1)}%</span></span>`
      + (hike ? `<span class="r num">RM${extra.toFixed(2)}</span>` : `<span class="r num quiet">No alert</span>`);
    feed.prepend(row);
    [...feed.querySelectorAll(".trow:not(.out)")].slice(3).forEach(leave);
    if (hike) countTo(sum + extra);
  }
  feed.replaceChildren(); show(0);
  tick();
  setInterval(tick, 2400);
})();
