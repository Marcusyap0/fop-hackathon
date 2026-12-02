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
  home: '<path d="m3 9 9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z"/><path d="M9 22V12h6v10"/>',
  box: '<path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 8v8a2 2 0 0 0 1 1.73l7 4a2 2 0 0 0 2 0l7-4A2 2 0 0 0 21 16z"/><path d="M3.3 7 12 12l8.7-5M12 22V12"/>',
  plus: '<path d="M12 5v14M5 12h14"/>',
  grid: '<rect x="3" y="3" width="7" height="7" rx="1.5"/><rect x="14" y="3" width="7" height="7" rx="1.5"/><rect x="3" y="14" width="7" height="7" rx="1.5"/><rect x="14" y="14" width="7" height="7" rx="1.5"/>',
  up: '<path d="M7 17 17 7M8 7h9v9"/>',
  sparkles: '<path d="M12 3l1.9 5.1L19 10l-5.1 1.9L12 17l-1.9-5.1L5 10l5.1-1.9z"/><path d="M19 15l.8 2.2L22 18l-2.2.8L19 21l-.8-2.2L16 18l2.2-.8z"/>',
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
  reset: '<path d="M3 12a9 9 0 1 0 9-9 9.75 9.75 0 0 0-6.74 2.74L3 8"/><path d="M3 3v5h5"/>',
};
function icon(name) {
  return `<svg class="i" viewBox="0 0 24 24" aria-hidden="true">${ICONS[name]}</svg>`;
}

// Icon for each owner menu item number in User.ALL_MENU_ITEMS.
const ITEM_ICONS = { 4: "addbox", 5: "truck", 6: "tag", 7: "sliders", 8: "bell", 9: "file", 10: "calc", 11: "sparkles" };

// Short button labels for NegotiationAssistant.LANGUAGES (same order).
const SHORT_LANG = ["Malay", "English", "Manglish"];

// Shows "20.0" as "20" (display only).
const pct = (v) => String(v).replace(/\.0$/, "");

// Message language for every AI request (index into NegotiationAssistant.LANGUAGES), remembered on this device.
let msgLang = Number(localStorage.getItem("msgLang") || 2);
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

function toast(kind, text, title) {
  const t = $("toast");
  t.className = "toast " + kind;
  t.innerHTML = (title ? "<b>" + esc(title) + "</b>" : "") + esc(text);
  clearTimeout(toast.timer);
  toast.timer = setTimeout(() => t.classList.add("hidden"), kind === "ok" ? 4000 : 7000);
}

function showError(e) {
  toast("error", e.message || "Something went wrong.", e.error || "Error");
}

// ---------- login ----------

function showLogin() {
  token = "";
  sessionStorage.removeItem("token");
  closeSheet();
  $("app").classList.add("hidden");
  $("login").classList.remove("hidden");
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

// Demo shortcut: fills the demo account in and logs in (the server still checks the password).
document.querySelectorAll(".quick-btn").forEach((b) => b.addEventListener("click", () => {
  const form = $("loginForm");
  form.username.value = b.dataset.user;
  form.password.value = b.dataset.pass;
  form.requestSubmit();
}));

$("logout").innerHTML = icon("logout");
$("logout").addEventListener("click", async () => {
  try { await api("logout"); } catch (e) { /* already logged out */ }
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
  const record = `<button class="tab tab-record" data-tab="record" type="button"><span class="plus">${icon("plus")}</span><span>Record</span></button>`;
  if (!isWide()) {
    $("tabs").innerHTML = tab("home", "Home", "home", active === "home") + tab("stock", "Stock", "box", active === "stock")
      + record + tab("more", "More", "grid", active === "more");
  } else {
    // Full sidebar: every feature is one click away; Owner tools show a lock for Staff.
    const item = (n) => {
      const locked = n > data.allowed;
      const on = view === "item-" + n;
      return `<button class="tab ${on ? "active" : ""} ${locked ? "locked" : ""}" data-item="${n}" type="button">${icon(locked ? "lock" : ITEM_ICONS[n])}<span>${esc(data.menu[n - 1])}</span></button>`;
    };
    $("tabs").innerHTML = record + tab("home", "Home", "home", active === "home") + tab("stock", "Stock", "box", active === "stock")
      + `<p class="nav-title">${data.user.owner ? "Owner tools" : "Owner tools (locked)"}</p>`
      + [4, 5, 6, 7, 8, 9, 10].map(item).join("")
      + (data.user.owner ? `<button class="tab tab-reset" id="navReset" type="button">${icon("reset")}<span>Reset demo data</span></button>` : "");
    $("tabs").querySelectorAll("[data-item]").forEach((b) => b.addEventListener("click", () => openItem(Number(b.dataset.item))));
    if (data.user.owner) $("navReset").addEventListener("click", resetDemo);
  }
  $("tabs").querySelectorAll("[data-tab]").forEach((b) => b.addEventListener("click", () => {
    if (b.dataset.tab === "record") openRecord("purchase");
    else go(b.dataset.tab);
  }));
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
    if (n === 11) {
      go("home");
      const first = document.querySelector(".alert-card");
      if (first) first.scrollIntoView({ behavior: "smooth", block: "start" });
      return;
    }
    go("item-" + n);
  } catch (e) {
    showError(e);
  }
}

// ---------- home ----------

function stat(value, label, cls, target) {
  return `<button class="stat ${cls}" type="button" data-go="${target}"><b>${esc(value)}</b><span>${esc(label)}</span></button>`;
}

function bindStats() {
  document.querySelectorAll("[data-go]").forEach((b) => b.addEventListener("click", () => {
    const target = b.dataset.go;
    if (target.startsWith("item-")) openItem(Number(target.slice(5)));
    else go(target);
  }));
}

function drawOwnerHome() {
  const d = data.dashboard;
  const products = d.alerts === 1 ? "1 product" : d.alerts + " products";
  const head = `<h3 class="section"><span>Needs attention <small>${data.alerts.length} alert${data.alerts.length === 1 ? "" : "s"}</small></span>
    ${data.alerts.length ? languageSeg() : ""}</h3>`;
  let alertsHtml;
  if (data.alerts.length === 0) {
    alertsHtml = alertCards();
  } else if (isWide()) {
    if (!data.alerts.some((a) => a.id === selectedAlert)) selectedAlert = data.alerts[0].id;
    const chosen = data.alerts.find((a) => a.id === selectedAlert);
    alertsHtml = `<div class="split"><div class="alert-list" role="listbox" aria-label="Price-hike alerts">${data.alerts.map((a) => `
        <button class="alert-row ${a.id === selectedAlert ? "on" : ""}" type="button" role="option" aria-selected="${a.id === selectedAlert}" data-pick="${esc(a.id)}">
          <span class="row-main"><b>${esc(a.product)}</b><span>Extra paid ${esc(a.extra)} · ${esc(a.supplier)}</span></span>
          <span class="badge up">${icon("up")}${esc(a.rise)}</span></button>`).join("")}</div>
      <div class="detail">${alertCard(chosen, 0)}</div></div>`;
  } else {
    alertsHtml = alertCards();
  }
  $("page").innerHTML = `
    <div class="overview">
      <section class="hero mesh">
        <p class="eyebrow">Extra paid because of price hikes</p>
        <p class="big">${esc(d.extraCost)}</p>
        <p class="hero-sub">On the latest delivery of ${products}, compared with the deliveries before it.</p>
      </section>
      <div class="stats">
        ${stat(d.alerts, "Price hikes", d.alerts > 0 ? "hot" : "", "item-8")}
        ${stat(d.belowTarget, "Below " + pct(data.settings.target) + "% target", d.belowTarget > 0 ? "hot" : "", "stock")}
        ${stat(d.lowStock, "Low stock", d.lowStock > 0 ? "bad" : "", "stock")}
      </div>
    </div>
    ${head}${alertsHtml}`;
  bindStats();
  bindLanguage();
  bindAlertCards();
  document.querySelectorAll("[data-pick]").forEach((b) => b.addEventListener("click", () => {
    selectedAlert = b.dataset.pick;
    drawOwnerHome();
  }));
}

function drawStaffHome() {
  const d = data.dashboard;
  const low = data.products.filter((p) => p.low);
  $("page").innerHTML = `
    <section class="hero mesh">
      <p class="eyebrow">Stock in the shop</p>
      <p class="big">${d.totalStock} <span style="font-size:24px">units</span></p>
      <p class="hero-sub">Across ${d.products} products. Record every delivery and sale so the owner's numbers stay right.</p>
    </section>
    <div class="actions" style="margin-top:16px">
      <button class="primary" type="button" id="recBuy">${icon("plus")} Record a purchase</button>
      <button class="ghost" type="button" id="recSell">Record a sale</button>
    </div>
    <h3 class="section">Running low <small>${d.lowLevel} or fewer left</small></h3>
    ${low.length === 0 ? `<div class="card empty"><b>Nothing is running low</b>Every product has more than ${d.lowLevel} units.</div>`
      : `<ul class="list">${low.map(productRow).join("")}</ul>`}`;
  $("recBuy").addEventListener("click", () => openRecord("purchase"));
  $("recSell").addEventListener("click", () => openRecord("sale"));
}

// ---------- alert cards with inline AI ----------

function sparkline(values, label, id) {
  if (values.length < 2) return "";
  const w = 300, h = 64, pad = 6;
  const min = Math.min(...values), max = Math.max(...values);
  const span = max - min || 1;
  const pts = values.map((v, i) => [pad + i * (w - 2 * pad) / (values.length - 1), h - pad - (v - min) / span * (h - 2 * pad)]);
  const line = pts.map((p) => p[0].toFixed(1) + "," + p[1].toFixed(1)).join(" ");
  return `<svg class="spark" viewBox="0 0 ${w} ${h}" preserveAspectRatio="none" role="img" aria-label="${esc(label)}">
      <defs><linearGradient id="g-${id}" x1="0" y1="0" x2="0" y2="1"><stop offset="0" stop-color="#f0542d" stop-opacity=".25"/><stop offset="1" stop-color="#f0542d" stop-opacity="0"/></linearGradient></defs>
      <polygon points="${pad},${h} ${line} ${w - pad},${h}" fill="url(#g-${id})"/>
      <polyline points="${line}" fill="none" stroke="#f0542d" stroke-width="2.5" stroke-linejoin="round" vector-effect="non-scaling-stroke"/>
    </svg>`;
}

// One Malay | English | Manglish switch for every card; the choice is remembered.
function languageSeg() {
  return `<div class="seg lang" role="radiogroup" aria-label="Message language">${data.languages.map((l, i) =>
    `<button type="button" role="radio" aria-checked="${i === msgLang}" data-lang="${i}">${esc(SHORT_LANG[i] || l)}</button>`).join("")}</div>`;
}

function bindLanguage() {
  document.querySelectorAll("[data-lang]").forEach((b) => b.addEventListener("click", () => {
    msgLang = Number(b.dataset.lang);
    localStorage.setItem("msgLang", msgLang);
    document.querySelectorAll("[data-lang]").forEach((x) => x.setAttribute("aria-checked", String(Number(x.dataset.lang) === msgLang)));
    document.querySelectorAll(".ai-go .lang-name").forEach((x) => { x.textContent = SHORT_LANG[msgLang]; });
  }));
}

function alertCard(a, i) {
  return `
    <article class="card alert-card" data-id="${esc(a.id)}">
      <header>
        <div><h4>${esc(a.product)}</h4><p class="muted">Latest delivery from ${esc(a.supplier)}</p></div>
        <span class="badge up">${icon("up")}${esc(a.rise)}</span>
      </header>
      ${sparkline(a.trend, "Cost of the last " + a.trend.length + " deliveries: RM" + a.trend.map((v) => v.toFixed(2)).join(", RM"), i)}
      <div class="spark-labels"><span>Last ${a.trend.length} deliveries</span><span>Latest ${esc(a.latest)}</span></div>
      <dl class="facts">
        <div><dt>Cost</dt><dd>${esc(a.before)} &rarr; ${esc(a.latest)}</dd></div>
        <div><dt>Extra paid</dt><dd class="hot">${esc(a.extra)}</dd></div>
        <div><dt>Margin now</dt><dd>${esc(a.margin)}</dd></div>
        <div><dt>Cheapest latest</dt><dd>${esc(a.cheapest)}</dd></div>
      </dl>
      <button class="primary wide ai-go" type="button">${icon("sparkles")}<span>Draft message in <span class="lang-name">${esc(SHORT_LANG[msgLang])}</span></span></button>
      <div class="ai-out ${aiReplies[a.id] ? "" : "hidden"}">${aiReplies[a.id] ? replyHtml(aiReplies[a.id]) : ""}</div>
    </article>`;
}

function alertCards() {
  if (data.alerts.length === 0) {
    return `<div class="card empty"><b>No price hikes right now</b>Every latest delivery is within ${esc(pct(data.settings.threshold))}% of the ones before it.</div>`;
  }
  return `<div class="cards">` + data.alerts.map((a, i) => alertCard(a, i)).join("") + `</div>`;
}

function replyHtml(reply) {
  if (!reply.ok) return `<div class="ai-fallback"><b>AI is resting right now</b>${esc(reply.fallback)}</div>`;
  return `<p class="ai-label">What happened</p><p class="explain">${esc(reply.explain)}</p>
    <div class="bubble-head"><p class="ai-label">Message for the supplier</p>
    <button class="ghost small copy" type="button">${icon("copy")} Copy</button></div>
    <div class="bubble">${esc(reply.message)}</div>`;
}

function bindAlertCards() {
  document.querySelectorAll(".alert-card").forEach((card) => {
    card.querySelector(".ai-go").addEventListener("click", () => askAI(card));
    bindCopy(card);
  });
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
  button.innerHTML = `<span class="thinking"><i></i><i></i><i></i></span><span>Writing in ${esc(SHORT_LANG[msgLang])}...</span>`;
  out.classList.remove("hidden");
  out.innerHTML = `<div class="ai-wait">The AI is reading Java's numbers and writing your message. This takes a few seconds.</div>`;
  try {
    const reply = await api("ai", { product: card.dataset.id, language: msgLang });
    aiReplies[card.dataset.id] = reply;
    out.innerHTML = replyHtml(reply);
    bindCopy(card);
    if (reply.ok) toast("ok", "Done. This reply was saved to ai_log.txt.");
  } catch (e) {
    out.classList.add("hidden");
    showError(e);
  }
  button.disabled = false;
  button.innerHTML = `${icon("sparkles")}<span>Draft again in <span class="lang-name">${esc(SHORT_LANG[msgLang])}</span></span>`;
}

// ---------- stock ----------

function productRow(p) {
  const owner = data.user.owner;
  const stock = `<span class="pill ${p.low ? "low" : ""}">${p.stock} left</span>`;
  let side = stock;
  let sub = `${esc(p.id)} · Sells at RM${esc(p.price)}`;
  if (owner) {
    const cls = p.status === "OK" ? "ok" : p.status === "No purchase yet" ? "" : "warn";
    side = stock + `<span class="pill ${cls}">${esc(p.status)}</span>`;
    sub += p.cost === "-" ? "" : ` · Cost RM${esc(p.cost)} · Margin ${esc(p.margin)}`;
  }
  return `<li class="row"><div class="row-main"><b>${esc(p.name)}</b><span>${sub}</span></div><div class="row-side">${side}</div></li>`;
}

function drawStock() {
  $("page").innerHTML = `<h2 class="page-title">Stock</h2>
    <p class="page-sub">${data.products.length} products. Red means ${data.dashboard.lowLevel} or fewer left.${data.user.owner ? " Margin uses the latest delivery cost." : ""}</p>
    <ul class="list">${data.products.map(productRow).join("")}</ul>`;
}

// ---------- more ----------

function drawMore() {
  const owner = data.user.owner;
  const row = (n) => {
    const locked = n > data.allowed;
    return `<li><button class="row ${locked ? "locked" : ""}" type="button" data-item="${n}">
      <span class="row-icon">${icon(locked ? "lock" : ITEM_ICONS[n])}</span>
      <span class="row-main"><b>${esc(data.menu[n - 1])}</b>${locked ? "<span>Owner only</span>" : ""}</span>
      <span class="chev">${icon("right")}</span></button></li>`;
  };
  $("page").innerHTML = `<h2 class="page-title">More</h2>
    <p class="page-sub">${owner ? "Shop settings, reports and tools." : "These are for the owner. Staff can see them but not open them."}</p>
    <p class="group-title">Products and prices</p><ul class="list">${[4, 5, 6, 7].map(row).join("")}</ul>
    <p class="group-title">Insights</p><ul class="list">${[8, 9, 10, 11].map(row).join("")}</ul>
    ${owner ? `<p class="group-title">Demo</p><ul class="list"><li><button class="row" type="button" id="reset">
      <span class="row-icon">${icon("reset")}</span><span class="row-main"><b>Reset demo data</b><span>Puts the shop back to how it started</span></span></button></li></ul>` : ""}`;
  document.querySelectorAll("[data-item]").forEach((b) => b.addEventListener("click", () => openItem(Number(b.dataset.item))));
  if (owner) {
    $("reset").addEventListener("click", resetDemo);
  }
}

// ---------- owner sub pages ----------

function subPage(heading, sub, body) {
  $("page").innerHTML = `<button class="back" type="button" id="back">${icon("left")} More</button>
    <h2 class="page-title">${esc(heading)}</h2><p class="page-sub">${esc(sub)}</p>${body}`;
  $("back").addEventListener("click", () => go("more"));
}

function productOptions() {
  return data.products.map((p) => `<option value="${esc(p.id)}">${esc(p.name)} (${esc(p.id)})</option>`).join("");
}

function supplierOptions() {
  return data.suppliers.map((s) => `<option value="${esc(s.id)}">${esc(s.name)}</option>`).join("");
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
      data = await api("state");
    } catch (e) {
      $("result").className = "result hidden";
      showError(e);
    }
    button.disabled = false;
  });
}

const ITEM_PAGES = {
  4: () => formPage("Add a product", "New products start with 0 stock. Record a purchase to add stock.",
    `<label>Product ID <input name="id" placeholder="e.g. P007" autocomplete="off"></label>
     <label>Product name <input name="name" autocomplete="off"></label>
     <label>Selling price (RM) <input name="price" inputmode="decimal" autocomplete="off"></label>`, "Add product", "product"),
  5: () => formPage("Add a supplier", "Suppliers appear in the purchase form and the price comparison.",
    `<label>Supplier ID <input name="id" placeholder="e.g. S004" autocomplete="off"></label>
     <label>Supplier name <input name="name" autocomplete="off"></label>
     <label>Contact <input name="contact" placeholder="phone or email" autocomplete="off"></label>`, "Add supplier", "supplier"),
  6: () => formPage("Change selling price", "Only the owner can change prices. The stock page shows cost and margin.",
    `<label>Product <select name="product">${productOptions()}</select></label>
     <label>New selling price (RM) <input name="price" inputmode="decimal" autocomplete="off"></label>`, "Save price", "price"),
  7: () => formPage("Target margin and alert threshold",
    "Products below the target margin are flagged. A cost rise above the threshold creates a price-hike alert.",
    `<label>Target margin (%) <input name="target" inputmode="decimal" value="${esc(data.settings.target)}"></label>
     <label>Alert threshold (%) <input name="threshold" inputmode="decimal" value="${esc(data.settings.threshold)}"></label>`, "Save settings", "settings"),
  8: () => {
    subPage("Price-hike alerts", "Latest cost more than " + pct(data.settings.threshold) + "% above the average of the 3 deliveries before it.",
      (data.alerts.length ? `<h3 class="section"><span>Message language</span>${languageSeg()}</h3>` : "") + alertCards());
    bindLanguage();
    bindAlertCards();
  },
  9: drawReport,
  10: () => formPage("Pricing simulation", "Try a target margin and see the price you would need. Nothing is changed.",
    `<label>Product <select name="product">${productOptions()}</select></label>
     <label>Target margin to test (%) <input name="target" inputmode="decimal" value="${esc(data.settings.target)}"></label>`, "Calculate", "simulate"),
};

async function drawReport() {
  subPage("Profit report", "Margin = (selling price - latest cost) / selling price. \"!\" marks products below target.",
    `<div class="actions"><button class="secondary" type="button" id="save">${icon("file")} Save reports to file</button></div>
     <pre class="report" id="rep">Loading...</pre><pre class="report" id="rep2"></pre>`);
  $("save").addEventListener("click", async () => {
    try { toast("ok", (await api("save-reports")).message); } catch (e) { showError(e); }
  });
  try {
    const reply = await api("report");
    $("rep").textContent = reply.profit;
    $("rep2").textContent = reply.alerts;
  } catch (e) {
    showError(e);
  }
}

// ---------- record sheet (purchase | sale) ----------

let sheetMode = "purchase";

function openRecord(mode) {
  sheetMode = mode;
  $("sheet").classList.remove("hidden");
  drawSheet();
}

function closeSheet() {
  $("sheet").classList.add("hidden");
}

$("sheet").querySelector("[data-close]").addEventListener("click", closeSheet);
document.addEventListener("keydown", (e) => { if (e.key === "Escape") closeSheet(); });

function drawSheet(keepProduct) {
  const buy = sheetMode === "purchase";
  $("sheetPanel").innerHTML = `
    <div class="sheet-head"><h2 id="sheetTitle">Record</h2>
      <button class="icon-btn" type="button" id="sheetClose" aria-label="Close">${icon("close")}</button></div>
    <div class="seg" role="tablist" aria-label="Record type">
      <button type="button" role="tab" aria-selected="${buy}" data-mode="purchase">Purchase (stock in)</button>
      <button type="button" role="tab" aria-selected="${!buy}" data-mode="sale">Sale (stock out)</button>
    </div>
    <form id="recordForm">
      <label>Product <select name="product" id="recProduct">${productOptions()}</select></label>
      <p class="sheet-info" id="recInfo"></p>
      ${buy ? `<label>Supplier <select name="supplier">${supplierOptions()}</select></label>` : ""}
      <label>Quantity <input name="quantity" inputmode="numeric" placeholder="${buy ? "e.g. 10" : "e.g. 3"}" autocomplete="off"></label>
      ${buy ? `<label>Unit cost (RM) <input name="cost" inputmode="decimal" placeholder="e.g. 12.50" autocomplete="off"></label>` : ""}
      <p class="sheet-error hidden" id="recError" role="alert"></p>
      <button class="primary wide" type="submit">${buy ? "Save purchase" : "Save sale"}</button>
      <p class="hint">${buy ? "Java checks the new cost against the last 3 deliveries and warns you about a price hike."
        : "Uses the current selling price. You cannot sell more than you have."}</p>
    </form>`;
  if (keepProduct) $("recProduct").value = keepProduct;
  const info = () => {
    const p = data.products.find((x) => x.id === $("recProduct").value);
    $("recInfo").textContent = p ? `${p.stock} in stock · sells at RM${p.price}` : "";
  };
  info();
  $("recProduct").addEventListener("change", info);
  $("sheetClose").addEventListener("click", closeSheet);
  $("sheetPanel").querySelectorAll("[data-mode]").forEach((b) => b.addEventListener("click", () => {
    sheetMode = b.dataset.mode;
    drawSheet($("recProduct").value);
  }));
  $("recordForm").addEventListener("submit", async (event) => {
    event.preventDefault();
    const button = event.target.querySelector("button[type=submit]");
    button.disabled = true;
    try {
      const reply = await api(sheetMode, Object.fromEntries(new FormData(event.target)));
      closeSheet();
      toast(reply.warning ? "warn" : "ok", reply.message, reply.warning ? "Price-hike alert" : "Saved");
      await refresh();
    } catch (e) {
      // shown inside the sheet, so it never covers the Save button on a phone
      $("recError").innerHTML = `<b>${esc(e.error || "Error")}</b>${esc(e.message || "Something went wrong.")}`;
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
