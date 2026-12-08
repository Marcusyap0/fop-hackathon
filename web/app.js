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
const NAV_GROUPS = [["Daily work", [4, 5, 6]], ["Reports", [8, 9, 10, 12]], ["Settings", [7]]];
const itemLabel = (n) => ITEM_LABELS[n] || data.menu[n - 1];

// Short button labels for NegotiationAssistant.LANGUAGES (same order).
const SHORT_LANG = ["Malay", "English", "Manglish"];

// Each supplier draws in its own line colour, by its place in Java's supplier list (display only).
const LINE_COLORS = ["#2563c9", "#1d8a4e", "#e2770d", "#7d3fa8", "#00849b", "#8a5a2b"];
function lineDot(supplierName) {
  const i = Math.max(0, data.suppliers.findIndex((s) => s.name === supplierName));
  return `<i class="line-dot" style="--line-c:${LINE_COLORS[i % LINE_COLORS.length]}" aria-hidden="true"></i>`;
}

// Shows "20.0" as "20" (display only).
const pct = (v) => String(v).replace(/\.0$/, "");

// Message language for every AI request (index into NegotiationAssistant.LANGUAGES), remembered on this device.
let msgLang = Number(localStorage.getItem("msgLang") || 0);   // Malay until the owner picks another
let selectedAlert = "";   // product ID shown in the detail panel on wide screens
const aiReplies = {};     // last AI reply per product and language ("P001:0"), so it stays when switching alerts
const replyKey = (id) => id + ":" + msgLang;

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

// extra: { undo: record Java said can be cancelled }
function toast(kind, text, title, extra = {}) {
  const t = $("toast");
  t.className = "toast " + kind;
  t.innerHTML = (title ? "<b>" + esc(title) + "</b>" : "") + esc(text) + (extra.code || "")
    + (extra.undo ? `<button class="toast-undo" type="button" id="undoBtn">Undo</button>` : "");
  if (extra.undo) $("undoBtn").addEventListener("click", () => cancelRecord(extra.undo));
  clearTimeout(toast.timer);
  // a save with Undo, or a warning, stays long enough to read and act on
  toast.timer = setTimeout(() => t.classList.add("hidden"), extra.undo || kind === "warn" ? 12000 : kind === "ok" ? 4000 : 7000);
}

// Java sends the exception's class name; people only see a plain title for it.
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

// Small print with the custom exception Java threw and caught (shown for the course demo).
function errorCode(e) {
  return e.error && e.message !== "Please log in again." ? `<span class="code">${esc(e.error)}</span>` : "";
}

function showError(e) {
  toast("error", e.message || "Something went wrong.", errorTitle(e), { code: errorCode(e) });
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
  root.querySelectorAll(".kpi-value, .trow .num, .hk-fig .num").forEach((el, i) => countUp(el, i * 60));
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
  const button = event.target.querySelector("button[type=submit]");
  button.disabled = true;
  button.setAttribute("aria-busy", "true");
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
  button.disabled = false;
  button.removeAttribute("aria-busy");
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
  // Home carries the number of price hikes (owner), Stock the number running low; Java counts both
  const counts = { home: data.user.owner ? data.dashboard.alerts : 0, stock: data.dashboard.lowStock };
  const badge = (id) => counts[id] ? `<span class="tab-count ${id === "stock" ? "amber" : ""}" aria-label="${counts[id]} ${id === "home" ? "price hikes" : "low stock"}">${counts[id]}</span>` : "";
  const tab = (id, label, ic, on) => `<button class="tab ${on ? "active" : ""}" data-tab="${id}" type="button" ${on ? 'aria-current="page"' : ""}>${icon(ic)}<span>${label}</span>${badge(id)}</button>`;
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
      + NAV_GROUPS.map((g) => `<p class="nav-title">${g[0]}${data.user.owner ? "" : " (Owner only)"}</p>` + g[1].map(item).join("")).join("")
      // reset lives under Settings, away from everyday buttons; it still needs a second tap
      + (data.user.owner ? `<button class="tab tab-reset" id="navReset" type="button">${icon("reset")}<span>Load demo data</span></button>`
        + `<button class="tab tab-reset" id="navClear" type="button">${icon("reset")}<span>Clear all data</span></button>` : "");
    $("tabs").querySelectorAll("[data-item]").forEach((b) => b.addEventListener("click", () => openItem(Number(b.dataset.item))));
    if (data.user.owner) {
      $("navReset").addEventListener("click", (e) => confirmReset(e.currentTarget));
      $("navClear").addEventListener("click", (e) => confirmClear(e.currentTarget));
    }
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
  confirmThen(button, "Tap again: your records become the demo shop", () => resetDemo("reset"));
}

function confirmClear(button) {
  confirmThen(button, "Tap again: delete every product and record", () => resetDemo("clear"));
}

// "reset" loads the demo shop, "clear" empties it; both keep the users and settings
async function resetDemo(action) {
  try {
    toast("ok", (await api(action)).message);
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

function bindStats() {
  document.querySelectorAll("[data-go]").forEach((b) => b.addEventListener("click", () => {
    const target = b.dataset.go;
    if (target.startsWith("item-")) openItem(Number(target.slice(5)));
    else go(target);
  }));
}

function drawOwnerHome() {
  $("page").innerHTML = homeDreams();
  bindStats();
  bindAlerts();
  bindRecordButtons();
  if (!homeCounted) {
    homeCounted = true;
    countFigures($("page"));
  }
}

// ---------- owner home (DreamsPOS style): coloured figure tiles, three short lists, the chosen hike's detail ----------
// It only arranges what Java already worked out; the price-hike detail and AI flow are the shared alertCard.

const lowProducts = () => data.products.filter((p) => p.low);
// Java sends the below-target IDs already sorted, the furthest below first
const belowProducts = () => (data.belowOrder || []).map((id) => data.products.find((p) => p.id === id)).filter(Boolean);
const priceBtn = (id, text) => `<button class="dr-link" type="button" data-price="${esc(id)}">${text}</button>`;

function homeDreams() {
  const d = data.dashboard;
  const low = lowProducts();
  const below = belowProducts();
  if (!data.alerts.some((a) => a.id === selectedAlert)) selectedAlert = data.alerts.length ? data.alerts[0].id : "";
  const chosen = data.alerts.find((a) => a.id === selectedAlert);
  const target = esc(pct(data.settings.target)) + "%";
  // the four figures as one line of stops above the work: each opens the page behind it
  const stat = (label, value, go, cls) => `<button class="fig ${cls || ""}" type="button" data-go="${go}">
      <b class="kpi-value">${esc(value)}</b><span>${esc(label)}</span></button>`;
  const todo = low.length + below.length;
  return `<header class="em-head"><div><h1 class="page-title">Overview</h1>
      <p class="page-sub"><b>Welcome, ${esc(data.user.name)}.</b> You have ${d.alerts} price ${d.alerts === 1 ? "hike" : "hikes"} to check today. ${d.products} products · ${d.totalStock} units in stock</p></div>
      <p class="em-settings"><span>Target margin <b>${target}</b> · Hike alert above <b>${esc(pct(data.settings.threshold))}%</b></span>
        <button class="em-chip" type="button" data-go="item-7">${icon("sliders")} Edit</button></p></header>

    <nav class="figs" aria-label="Today at a glance">
      ${stat("extra paid", d.extraCost, "item-8", "key")}
      ${stat("price " + (d.alerts === 1 ? "hike" : "hikes") + " (cost up >" + pct(data.settings.threshold) + "%)", d.alerts, "item-8")}
      ${stat("below " + target + " margin", d.belowTarget, "stock")}
      ${stat("low stock (" + d.lowLevel + " or fewer)", d.lowStock, "stock")}
    </nav>

    <section class="hk" aria-labelledby="hkTitle">
      <header class="em-card-head"><div><h2 id="hkTitle">Price hikes</h2><p>Each stop is a product whose latest delivery cost jumped. Pick one to see the route and act on it</p></div>
        <button class="em-chip" type="button" data-go="item-8">View all</button></header>
      ${chosen ? `<div class="hk-main">
        <div class="hk-list" role="group" aria-label="Products with a price hike">${data.alerts.map((a) => {
          const on = a.id === selectedAlert;
          return `<button type="button" class="hk-stop ${on ? "on" : ""}" aria-pressed="${on}" data-pick="${esc(a.id)}">
            <span class="hk-name"><b>${esc(a.product)}</b><small>${lineDot(a.supplier)}${esc(a.supplier)}</small></span>
            <span class="hk-fig"><span class="badge">${esc(a.rise)}</span><span class="num">${esc(a.extra)}</span></span></button>`;
        }).join("")}</div>
        ${hikePanel(chosen)}</div>`
        : `<p class="mini-empty">No price hikes right now. Every latest delivery is within ${esc(pct(data.settings.threshold))}% of the ones before it.</p>`}
    </section>

    <section class="todo" aria-labelledby="todoTitle">
      <header class="em-card-head"><div><h2 id="todoTitle">Needs action</h2><p>${todo ? todo + (todo === 1 ? " thing" : " things") + " to sort out" : "All clear"}</p></div>
        <button class="em-chip" type="button" data-go="stock">Stock</button></header>
      <div class="todo-cols">
        <div><p class="em-group">Low stock</p>
        ${low.length ? low.map((p) => `<div class="em-task amber">
            <span class="em-task-main"><b>${esc(p.name)}</b><small>Only ${p.stock} left · ${esc(p.id)}</small>
            <button class="dr-link" type="button" data-rec="purchase" data-product="${esc(p.id)}">Record purchase</button></span></div>`).join("")
          : `<p class="mini-empty">Nothing is running low</p>`}</div>
        <div><p class="em-group">Below target margin</p>
        ${below.length ? below.map((p) => `<div class="em-task">
            <span class="em-task-main"><b>${esc(p.name)}</b><small>${esc(p.gap)} pts below target · sell at ${esc(p.fix)} for ${target}</small>
            ${priceBtn(p.id, "Change price")}</span><span class="badge ink">${esc(p.margin)}</span></div>`).join("")
          : `<p class="mini-empty">Every product is on target</p>`}</div>
      </div>
    </section>`;
}

// The chosen hike on the home page: the extra ringgit, the deliveries as a route, then what to do about it.
function hikePanel(a) {
  return `<article class="alert-card hike-panel" data-id="${esc(a.id)}">
      <div class="hp-top"><div><small>Extra paid on the latest delivery of ${esc(a.product)}</small>
        <span class="hp-line"><b class="hp-big">${esc(a.extra)}</b><span class="hp-rise"><span class="badge">${icon("up")}${esc(a.rise)}</span> vs earlier average</span></span>
        <p><span class="sup">${lineDot(a.supplier)}${esc(a.supplier)}</span> · ${esc(a.date)} · ${a.qty} units · margin now ${esc(a.margin)}</p></div></div>
      ${costChart(a)}
      ${a.cheapest === "-" ? "" : `<p class="cheap">Cheapest latest price: <b>${esc(a.cheapest)}</b></p>`}
      <div class="hp-actions"><button class="primary ai-go" type="button">${aiButtonText(!!aiReplies[replyKey(a.id)])}</button>
        <button class="ghost" type="button" data-price="${esc(a.id)}">${icon("tag")} Adjust price</button>${languageSeg()}</div>
      <div class="ai-out ${aiReplies[replyKey(a.id)] ? "" : "hidden"}">${aiReplies[replyKey(a.id)] ? replyHtml(aiReplies[replyKey(a.id)]) : ""}</div>
    </article>`;
}

function bindRecordButtons() {
  document.querySelectorAll("[data-rec]").forEach((b) => b.addEventListener("click", () => openRecord(b.dataset.rec, b.dataset.product)));
  document.querySelectorAll("[data-price]").forEach((b) => b.addEventListener("click", () => {
    pricePick = b.dataset.price;   // the price form opens with this product chosen
    openItem(6);
  }));
}

function drawStaffHome() {
  const d = data.dashboard;
  const low = data.products.filter((p) => p.low);
  $("page").innerHTML = `<div class="staff">
    <header class="page-head"><h1 class="page-title">Overview</h1>
      <p class="page-sub">Record every delivery and sale so the owner's numbers stay right</p></header>
    <section class="glance" aria-label="Today at a glance"><div class="gl-grid">
      ${[["Units in stock", d.totalStock, "across the shop"], ["Products", d.products, "in the shop"], ["Low stock", d.lowStock, d.lowLevel + " or fewer left"]].map(([label, value, note]) =>
        `<button class="gl-item" type="button" data-go="stock"><small>${esc(label)}</small><span class="gl-row"><b class="kpi-value">${esc(value)}</b><small class="gl-note">${esc(note)}</small></span><span class="gl-go">${icon("right")}</span></button>`).join("")}
    </div></section>
    <div class="actions">
      <button class="primary" type="button" id="recBuy">${icon("plus")} Record a purchase</button>
      <button class="ghost" type="button" id="recSell">Record a sale</button>
    </div>
    <div class="section"><h2>Running low<span class="count">${low.length}</span></h2></div>
    ${low.length === 0 ? `<div class="empty"><b>Nothing is running low</b>Every product has more than ${d.lowLevel} units</div>`
      : `<ul class="list">${low.map(productRow).join("")}</ul>`}</div>`;
  bindStats();
  $("recBuy").addEventListener("click", () => openRecord("purchase"));
  $("recSell").addEventListener("click", () => openRecord("sale"));
}

// ---------- price hikes: table + detail with the cost chart and the AI draft ----------

// The one chart, drawn as a route: each delivery is a stop at its cost (Java's values, to scale),
// the earlier stops joined in navy, the ride into the latest stop in red, the earlier average dashed.
function costChart(a) {
  const v = a.trend;
  if (v.length < 2) return "";
  const avg = parseFloat(a.before.replace("RM", ""));
  // Drawn at about the width it is shown at, so the labels keep their real size.
  const w = Math.max(300, Math.min(760, ($("page").clientWidth || 360) - (isWide() ? 600 : 32))), h = 190, left = 122, right = 28, top = 30, bottom = 30;   // the left gutter holds the "Avg" tag
  const lo = Math.min(avg, ...v), hi = Math.max(avg, ...v), pad = (hi - lo) * 0.18 || 1;
  const y = (c) => top + (hi + pad * 0.3 - c) / (hi - lo + pad * 1.3) * (h - top - bottom);
  const x = (i) => left + i * (w - left - right) / (v.length - 1);
  const last = v.length - 1;
  const pts = v.map((c, i) => [x(i).toFixed(1), y(c).toFixed(1)]);
  const before = pts.slice(0, last).map((p) => p.join(",")).join(" ");
  const stops = v.map((c, i) => {
    const now = i === last, [px, py] = pts[i];
    const beforeJump = i === last - 1;   // the red segment leaves this stop upwards: label it on the left, clear of the line
    return `<circle class="stop ${now ? "now" : ""}" cx="${px}" cy="${py}" r="${now ? 9 : 6.5}"/>
      <text class="stop-val ${now ? "now" : ""}" x="${beforeJump ? (px - 12).toFixed(1) : px}" y="${(beforeJump ? +py - 10 : py - (now ? 16 : 13)).toFixed(1)}" text-anchor="${beforeJump ? "end" : "middle"}">${c.toFixed(2)}</text>
      <text class="stop-x ${now ? "now" : ""}" x="${px}" y="${h - 6}" text-anchor="middle">${now ? "Latest" : "#" + (i + 1)}</text>`;
  }).join("");
  const ya = y(avg).toFixed(1);
  return `<div class="chart">
    <svg viewBox="0 0 ${w} ${h}" role="img" aria-label="Cost of the last ${v.length} deliveries: RM${v.map((c) => c.toFixed(2)).join(", RM")}. Earlier average ${esc(a.before)}.">
      <line class="avg-line" x1="${left - 12}" x2="${w - right + 12}" y1="${ya}" y2="${ya}" stroke-dasharray="4 5"/>
      <g class="avg-tag"><rect x="0.5" y="${(ya - 11).toFixed(1)}" width="98" height="22" rx="11"/><text x="49.5" y="${(+ya + 4).toFixed(1)}" text-anchor="middle">Avg ${esc(a.before)}</text></g>
      ${last > 1 ? `<polyline class="route" points="${before}" pathLength="1"/>` : ""}
      <polyline class="route hike" points="${pts[last - 1].join(",")} ${pts[last].join(",")}" pathLength="1"/>
      ${stops}
    </svg></div>
    <div class="chart-legend"><span><i></i>Cost per unit, each delivery (RM)</span><span><i class="avg"></i>Average of the 3 before: ${esc(a.before)}</span><span><i class="now"></i>Latest: ${esc(a.latest)}</span></div>`;
}

function languageSeg() {
  return `<div class="lang-pick"><span>Message language</span><div class="seg" role="radiogroup" aria-label="Message language">${data.languages.map((l, i) =>
    `<button type="button" role="radio" aria-checked="${i === msgLang}" data-lang="${i}">${esc(SHORT_LANG[i] || l)}</button>`).join("")}</div></div>`;
}

function bindLanguage() {
  document.querySelectorAll("[data-lang]").forEach((b) => b.addEventListener("click", () => {
    msgLang = Number(b.dataset.lang);
    localStorage.setItem("msgLang", msgLang);
    render();   // shows the draft in the new language, or none yet
  }));
}

function aiButtonText(again) {
  return `${icon("message")}<span>${again ? "Draft again" : "Draft supplier message"} in <span class="lang-name">${esc(SHORT_LANG[msgLang])}</span></span>`;
}

function alertCard(a) {
  return `
    <article class="alert-card" data-id="${esc(a.id)}">
      <header>
        <div><h3>${esc(a.product)}</h3><p><span class="sup">${lineDot(a.supplier)}Latest delivery from ${esc(a.supplier)}</span></p></div>
        <span class="rise badge">${esc(a.rise)}</span>
      </header>
      ${a.cheapest === "-" ? "" : `<p class="cheap">Cheapest latest price: <b>${esc(a.cheapest)}</b></p>`}
      ${costChart(a)}
      <dl class="facts">
        <div><dt>Cost, earlier average to latest</dt><dd class="num">${esc(a.before)} &rarr; ${esc(a.latest)}</dd></div>
        <div><dt>Extra paid on this delivery</dt><dd class="num key">${esc(a.extra)}</dd></div>
        <div><dt>Margin now</dt><dd class="num">${esc(a.margin)}</dd></div>
      </dl>
      <button class="primary ai-go" type="button">${aiButtonText(!!aiReplies[replyKey(a.id)])}</button>
      <div class="ai-out ${aiReplies[replyKey(a.id)] ? "" : "hidden"}">${aiReplies[replyKey(a.id)] ? replyHtml(aiReplies[replyKey(a.id)]) : ""}</div>
    </article>`;
}

// The price-hike table. On a computer the chosen row's detail sits on the right;
// on a phone or iPad in portrait it opens under the row.
function alertsSection(headTag) {
  const count = data.alerts.length;
  const head = `<div class="section"><${headTag}>Price hikes<span class="count">${count}</span></${headTag}>${count ? languageSeg() : ""}</div>`;
  if (count === 0) {
    return head + `<div class="empty"><b>No price hikes right now</b>Every latest delivery is within ${esc(pct(data.settings.threshold))}% of the ones before it</div>`;
  }
  // a computer always shows one detail panel; a phone starts with every row closed
  if (!data.alerts.some((a) => a.id === selectedAlert)) selectedAlert = isWide() ? data.alerts[0].id : "";
  const chosen = data.alerts.find((a) => a.id === selectedAlert);
  const rows = data.alerts.map((a) => {
    const on = a.id === selectedAlert;
    return `<button class="trow ${on ? "on" : ""}" type="button" aria-expanded="${on}" data-pick="${esc(a.id)}">
        <span><b>${esc(a.product)}</b><small>${lineDot(a.supplier)}${esc(a.supplier)}</small></span>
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
    // tapping an open row on a phone closes it; home always shows one hike
    selectedAlert = id === selectedAlert && !isWide() && view !== "home" ? "" : id;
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
      It uses the same numbers. Everything else in the app still works.<small class="code">${esc(reply.reason)}</small></div>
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
      await navigator.clipboard.writeText(aiReplies[replyKey(card.dataset.id)].message);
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
  button.setAttribute("aria-busy", "true");
  button.innerHTML = `${icon("message")}<span>Writing in ${esc(SHORT_LANG[msgLang])}...</span>`;
  out.classList.remove("hidden");
  out.innerHTML = `<div class="ai-note">Writing your message to the supplier. This takes a few seconds.</div>`;
  try {
    const key = replyKey(card.dataset.id);   // the language asked for, even if the owner switches while waiting
    const reply = await api("ai", { product: card.dataset.id, language: msgLang });
    aiReplies[key] = reply;
    out.innerHTML = replyHtml(reply);
    bindCopy(card);
    if (reply.ok) toast("ok", "The message is also saved in the AI log.", "Message ready");
  } catch (e) {
    out.classList.add("hidden");
    showError(e);
  }
  button.disabled = false;
  button.removeAttribute("aria-busy");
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
    <p class="page-sub">${data.products.length} products. Amber means ${data.dashboard.lowLevel} or fewer left${data.user.owner ? ". Margin uses the latest delivery cost" : ""}</p></header>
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
    ${owner ? `<p class="group-title">Data</p><ul class="list"><li><button class="row" type="button" id="reset">
      ${icon("reset")}<span class="row-main"><b>Load demo data</b><span>Fills the shop with the sample products and records</span></span></button></li>
      <li><button class="row" type="button" id="clear">
      ${icon("reset")}<span class="row-main"><b>Clear all data</b><span>Empties the shop so you can start with your own products. Users stay</span></span></button></li></ul>` : ""}`;
  document.querySelectorAll("[data-item]").forEach((b) => b.addEventListener("click", () => openItem(Number(b.dataset.item))));
  if (owner) {
    $("reset").addEventListener("click", (e) => confirmReset(e.currentTarget));
    $("clear").addEventListener("click", (e) => confirmClear(e.currentTarget));
  }
}

// ---------- owner sub pages ----------

function subPage(heading, sub, body) {
  $("page").innerHTML = `<button class="back" type="button" id="back">${icon("left")} More</button>
    <header class="page-head"><h1 class="page-title">${esc(heading)}</h1><p class="page-sub">${esc(sub)}</p></header>${body}`;
  $("back").addEventListener("click", () => go("more"));
}

let pricePick = "";

function productOptions(chosen) {
  return data.products.map((p) => `<option value="${esc(p.id)}" ${p.id === chosen ? "selected" : ""}>${esc(p.name)} (${esc(p.id)})</option>`).join("");
}

function supplierOptions(placeholder) {
  return (placeholder ? `<option value="">${esc(placeholder)}</option>` : "") + data.suppliers.map((s) => `<option value="${esc(s.id)}">${esc(s.name)}</option>`).join("");
}

// A form whose fields are sent to one API action; Java's reply is shown under it.
function formPage(heading, sub, fields, buttonText, action, after) {
  subPage(heading, sub, `<form class="card" id="f">${fields}<button class="primary wide" type="submit">${esc(buttonText)}</button>
    <div class="result hidden" id="result" role="status"></div></form>`);
  $("f").addEventListener("submit", async (event) => {
    event.preventDefault();
    const button = event.target.querySelector("button[type=submit]");
    button.disabled = true;
    button.setAttribute("aria-busy", "true");
    try {
      const reply = await api(action, Object.fromEntries(new FormData(event.target)));
      $("result").className = "result" + (reply.warning ? " warn" : "");
      $("result").textContent = reply.message;
      // adding a product or supplier, or changing a price, is done: empty the boxes so it is not saved twice
      if (["product", "supplier", "price"].includes(action)) event.target.querySelectorAll("input").forEach((i) => { i.value = ""; });
      data = await api("state");
      if ($("nextId")) $("nextId").textContent = action === "product" ? data.nextProductId : data.nextSupplierId;
      if (after) after(reply);
    } catch (e) {
      // the error stays next to the form that caused it
      $("result").className = "result error";
      $("result").setAttribute("role", "alert");
      $("result").innerHTML = `<b>${esc(errorTitle(e))}</b>${esc(e.message || "Something went wrong.")}${errorCode(e)}`;
    }
    button.disabled = false;
    button.removeAttribute("aria-busy");
  });
}

// Under "Add a product / supplier": the ones that exist now, each with a two-tap Delete.
// (the 2nd parameter only lets it wrap the formPage call that draws the page first)
function drawDeleteList(kind) {
  const product = kind === "product";
  const items = product ? data.products : data.suppliers;
  let box = $("deleteList");
  if (!box) {
    box = document.createElement("section");
    box.id = "deleteList";
    $("page").appendChild(box);
  }
  box.innerHTML = `<p class="group-title">${product ? "Products" : "Suppliers"} in the shop (${items.length})</p>
    <p class="page-sub">${product ? "Deleting a product also deletes its purchases and sales" : "Old purchases from a deleted supplier stay in the cost history"}</p>
    <ul class="list">${items.map((x) => `<li class="row"><span class="row-main"><b>${esc(x.name)}</b><span>${esc(x.id)}</span></span>
      <button class="ghost small" type="button" data-del="${esc(x.id)}">Delete</button></li>`).join("")}</ul>`;
  box.querySelectorAll("[data-del]").forEach((b) => b.addEventListener("click", () => confirmThen(b, "Tap again", async () => {
    try {
      toast("ok", (await api("delete-" + kind, product ? { product: b.dataset.del } : { supplier: b.dataset.del })).message);
      data = await api("state");
      if ($("nextId")) $("nextId").textContent = product ? data.nextProductId : data.nextSupplierId;
      drawDeleteList(kind);
    } catch (e) {
      showError(e);
    }
  })));
}

const ITEM_PAGES = {
  4: () => drawDeleteList("product", formPage("Add a product", "New products start with 0 stock. Record a purchase to add stock",
    `<p class="sheet-info">This product will get ID <b id="nextId">${esc(data.nextProductId)}</b>. IDs are made for you, so nobody can type one wrong</p>
     <label>Product name <input name="name" placeholder="e.g. Teh Tarik 3in1" autocomplete="off"></label>
     <label>Selling price (RM) <input name="price" inputmode="decimal" placeholder="e.g. 15.90" autocomplete="off"></label>`, "Add product", "product",
    () => drawDeleteList("product"))),
  5: () => drawDeleteList("supplier", formPage("Add a supplier", "Suppliers appear in the purchase form and the price comparison",
    `<p class="sheet-info">This supplier will get ID <b id="nextId">${esc(data.nextSupplierId)}</b>. IDs are made for you</p>
     <label>Supplier name <input name="name" placeholder="e.g. Syarikat Maju Sdn Bhd" autocomplete="off"></label>
     <label>Phone number <input name="contact" type="tel" inputmode="tel" placeholder="e.g. 012-3456789" autocomplete="off"></label>`, "Add supplier", "supplier",
    () => drawDeleteList("supplier"))),
  6: () => {
    formPage("Change selling price", "Only the owner can change prices",
      `<label>Product <select name="product" id="priceProduct">${productOptions(pricePick)}</select></label>
       <p class="sheet-info" id="priceInfo"></p>
       <label>New selling price (RM) <input name="price" inputmode="decimal" placeholder="e.g. 35.90" autocomplete="off"></label>`,
      "Save price", "price", priceInfo);
    pricePick = "";
    $("priceProduct").addEventListener("change", priceInfo);
    priceInfo();
  },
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
  10: () => formPage("Pricing simulation", "Try a target margin and see the price you would need. Nothing changes until you tap the price button",
    `<label>Product <select name="product">${productOptions()}</select></label>
     <label>Target margin to test (%) <input name="target" inputmode="decimal" value="${esc(data.settings.target)}"></label>`, "Calculate", "simulate", offerApply),
};

// Under the product on the price form: what it sells at now, and its latest cost and margin (all from Java).
function priceInfo() {
  const p = data.products.find((x) => x.id === $("priceProduct").value);
  if (!p) return;
  $("priceInfo").textContent = `Sells at RM${p.price} now` + (p.cost === "-" ? " · not bought yet" : ` · latest cost RM${p.cost} · margin ${p.margin}`);
}

// After a simulation: one button that changes the selling price to the suggested one, without leaving the page.
function offerApply(reply) {
  if (!reply.apply) return;
  const name = data.products.find((p) => p.id === reply.apply.product).name;
  $("result").insertAdjacentHTML("beforeend", `<button class="primary apply-price" type="button" id="applyPrice">${icon("tag")} Sell ${esc(name)} at RM${esc(reply.apply.price)}</button>`);
  $("applyPrice").addEventListener("click", async (e) => {
    e.currentTarget.disabled = true;
    try {
      const done = await api("price", reply.apply);
      $("result").textContent = done.message;
      data = await api("state");
    } catch (err) {
      showError(err);
      e.currentTarget.disabled = false;
    }
  });
}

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
      <div class="row-side"><span class="num ${r[7] === "yes" ? "below" : ""}">${esc(r[4])}</span>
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
    `<p class="group-title">Latest purchases</p><ul class="list" id="recentBuy"><li class="empty">Loading...</li></ul>
    <p class="group-title">Latest sales</p><ul class="list" id="recentSell"><li class="empty">Loading...</li></ul>
    <p class="group-title">Who did what</p><ul class="list" id="hist"><li class="empty">Loading...</li></ul>`);
  try {
    const reply = await api("history");
    if (!$("hist")) return;
    const list = (kind, none) => {
      const rows = reply.records.map((r, i) => [r, i]).filter(([r]) => r.kind === kind);
      return rows.length ? rows.map(([r, i]) => `<li class="row"><div class="row-main">
        <b>${esc(r.text)}</b></div><button class="small danger" type="button" data-cancel="${i}">Cancel</button></li>`).join("")
        : `<li class="empty"><b>${none}</b></li>`;
    };
    $("recentBuy").innerHTML = list("purchase", "No purchases yet");
    $("recentSell").innerHTML = list("sale", "No sales yet");
    $("page").querySelectorAll("[data-cancel]").forEach((b) => b.addEventListener("click", () => {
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

function openRecord(mode, product) {
  sheetMode = mode;
  sheetOpener = document.activeElement;
  $("sheet").classList.remove("hidden", "closing");
  $("sheetPanel").style.transform = "";
  drawSheet(product);
  $("recProduct").focus();
}

function closeSheet() {
  const sheet = $("sheet");
  if (sheet.classList.contains("hidden") || sheet.classList.contains("closing")) return;
  if (!$("sheetPanel").style.transform) $("sheetPanel").classList.remove("settle");   // not a drag: play the exit animation
  sheet.classList.add("closing");   // plays the entrance backwards, then hides
  setTimeout(() => {
    sheet.classList.add("hidden");
    sheet.classList.remove("closing");
    $("sheetPanel").style.transform = "";
    $("sheetPanel").classList.remove("settle");
  }, calm.matches ? 150 : 300);
  if (sheetOpener && document.contains(sheetOpener)) sheetOpener.focus();
}

// Phones: drag the sheet's top edge down to close it. It follows the finger 1:1, resists when pulled up,
// and on release the finger's speed decides: a flick or a long pull closes, a short one springs back.
(function sheetDrag() {
  const panel = $("sheetPanel");
  let startY = 0, lastY = 0, lastT = 0, v = 0, dragging = false;
  const rubber = (d, size) => (d * size * 0.55) / (size + 0.55 * Math.abs(d));
  panel.addEventListener("pointerdown", (e) => {
    // only the top strip (grab bar and title) starts a drag, so the form inside still scrolls and taps normally
    if (isWide() || e.clientY - panel.getBoundingClientRect().top > 72 || e.target.closest("button, select, input")) return;
    dragging = true; startY = lastY = e.clientY; lastT = e.timeStamp; v = 0;
    panel.setPointerCapture(e.pointerId);
    panel.classList.remove("settle");
    $("sheet").classList.add("dragging");
  });
  panel.addEventListener("pointermove", (e) => {
    if (!dragging) return;
    const d = e.clientY - startY;
    if (e.timeStamp > lastT) v = (e.clientY - lastY) / (e.timeStamp - lastT) * 1000;   // px per second
    lastY = e.clientY; lastT = e.timeStamp;
    panel.style.transform = `translateY(${d >= 0 ? d : rubber(d, panel.offsetHeight)}px)`;
  });
  const release = (e) => {
    if (!dragging) return;
    dragging = false;
    $("sheet").classList.remove("dragging");
    const d = Math.max(0, e.clientY - startY);
    const projected = d + (v / 1000) * 0.998 / (1 - 0.998);   // where the flick would coast to
    panel.classList.add("settle");   // carry on from where the finger let go, never jump
    if (projected > panel.offsetHeight / 3) {
      panel.style.transform = "translateY(100%)";
      return closeSheet();
    }
    panel.style.transform = "";
  };
  panel.addEventListener("pointerup", release);
  panel.addEventListener("pointercancel", release);
})();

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
    button.setAttribute("aria-busy", "true");
    try {
      const reply = await api(sheetMode, Object.fromEntries(new FormData(event.target)));
      closeSheet();
      toast(reply.warning ? "warn" : "ok", reply.message, reply.warning ? "Price-hike alert" : "Saved", { undo: reply.undo });
      await refresh();
    } catch (e) {
      // shown inside the sheet, so it never covers the Save button on a phone
      $("recError").innerHTML = `<b>${esc(errorTitle(e))}</b>${esc(e.message || "Something went wrong.")}${errorCode(e)}`;
      $("recError").classList.remove("hidden");
      button.disabled = false;
      button.removeAttribute("aria-busy");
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
