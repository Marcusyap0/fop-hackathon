// PriceHikeAlert web page.
// This file only shows data from the Java back end and sends the user's input to it.
// It does no calculations and checks no rules: Java does all of that and replies
// with ready-to-show text, or with the name and message of the exception it caught.

let token = sessionStorage.getItem("token") || "";
let data = null;      // the last /api/state reply
let current = 3;      // menu item being shown (3 = View stock)

const $ = (id) => document.getElementById(id);

// Makes text safe to put inside HTML (names typed by visitors could contain "<").
function esc(text) {
  return String(text).replace(/[&<>"']/g, (c) => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", '"': "&quot;", "'": "&#39;" }[c]));
}

// Sends one request to the Java server. Throws {error, message} when Java caught an exception.
async function api(action, params = {}) {
  const body = new URLSearchParams({ ...params, token });
  const res = await fetch("/api/" + action, { method: "POST", body });
  const json = await res.json();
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
  toast.timer = setTimeout(() => t.classList.add("hidden"), kind === "error" ? 7000 : 5000);
}

function showError(e) {
  toast("error", e.message || "Cannot reach the server.", e.error || "Error");
}

// ---------- login ----------

function showLogin() {
  token = "";
  sessionStorage.removeItem("token");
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
    current = 3;
    await loadState();
  } catch (e) {
    showError(e);
  }
});

// Demo shortcut: fills the demo account in the form and logs in (the server still checks it).
document.querySelectorAll(".quick button").forEach((b) => b.addEventListener("click", () => {
  const form = $("loginForm");
  form.username.value = b.dataset.user;
  form.password.value = b.dataset.pass;
  form.requestSubmit();
}));

$("logout").addEventListener("click", async () => {
  try { await api("logout"); } catch (e) { /* already logged out */ }
  showLogin();
});

// ---------- main screen ----------

async function loadState() {
  data = await api("state");
  $("login").classList.add("hidden");
  $("app").classList.remove("hidden");
  $("who").textContent = data.user.name + " (" + data.user.role + ")";
  drawMenu();
  drawPage();
}

// Menu from the server: the first `allowed` items are open, the rest are shown locked.
function drawMenu() {
  $("menu").innerHTML = data.menu.map((item, i) => {
    const n = i + 1;
    const locked = n > data.allowed;
    return `<button data-item="${n}" class="${n === current ? "active" : ""} ${locked ? "locked" : ""}">`
      + `${esc(item)}${locked ? " (Owner)" : ""}</button>`;
  }).join("");
  $("menu").querySelectorAll("button").forEach((b) => b.addEventListener("click", () => openItem(Number(b.dataset.item))));
}

// The server decides whether this user may open the item (PermissionDeniedException if not).
async function openItem(n) {
  try {
    await api("check", { item: n });
    current = n;
    data = await api("state");
    drawMenu();
    drawPage();
    window.scrollTo(0, 0);
  } catch (e) {
    showError(e);
  }
}

function productOptions() {
  return data.products.map((p) => `<option value="${esc(p.id)}">${esc(p.id)} - ${esc(p.name)}</option>`).join("");
}

function supplierOptions() {
  return data.suppliers.map((s) => `<option value="${esc(s.id)}">${esc(s.id)} - ${esc(s.name)}</option>`).join("");
}

function title(main, sub) {
  return `<h2>${esc(main)}</h2><p class="sub">${esc(sub)}</p>`;
}

// A form whose fields are sent to one API action; the reply message is shown as a toast.
function formPage(heading, sub, fields, buttonText, action) {
  $("page").innerHTML = title(heading, sub) + `<form class="card" id="f">${fields}`
    + `<button class="primary" type="submit">${esc(buttonText)}</button></form><p class="result" id="result"></p>`;
  $("f").addEventListener("submit", async (event) => {
    event.preventDefault();
    const button = event.target.querySelector("button");
    button.disabled = true;
    try {
      const reply = await api(action, Object.fromEntries(new FormData(event.target)));
      toast(reply.warning ? "warn" : "ok", reply.message);
      $("result").textContent = reply.message;
      data = await api("state");
    } catch (e) {
      showError(e);
    }
    button.disabled = false;
  });
}

function drawPage() {
  const pages = {
    1: () => formPage("Record a purchase", "A delivery from a supplier. Stock goes up and the cost is checked for a price hike.",
      `<label>Product <select name="product">${productOptions()}</select></label>
       <label>Supplier <select name="supplier">${supplierOptions()}</select></label>
       <label>Quantity <input name="quantity" inputmode="numeric" placeholder="e.g. 10"></label>
       <label>Unit cost (RM) <input name="cost" inputmode="decimal" placeholder="e.g. 12.50"></label>`,
      "Save purchase", "purchase"),
    2: () => formPage("Record a sale", "Uses the current selling price. You cannot sell more than you have.",
      `<label>Product <select name="product">${productOptions()}</select></label>
       <label>Quantity <input name="quantity" inputmode="numeric" placeholder="e.g. 3"></label>`,
      "Save sale", "sale"),
    3: drawStock,
    4: () => formPage("Add a product", "New products start with 0 stock. Record a purchase to add stock.",
      `<label>Product ID <input name="id" placeholder="e.g. P007"></label>
       <label>Product name <input name="name"></label>
       <label>Selling price (RM) <input name="price" inputmode="decimal"></label>`,
      "Add product", "product"),
    5: () => formPage("Add a supplier", "Suppliers appear in the purchase form and the price comparison.",
      `<label>Supplier ID <input name="id" placeholder="e.g. S004"></label>
       <label>Supplier name <input name="name"></label>
       <label>Contact <input name="contact" placeholder="phone or email"></label>`,
      "Add supplier", "supplier"),
    6: () => formPage("Change selling price", "Only the Owner can change prices. Check the stock page for cost and margin.",
      `<label>Product <select name="product">${productOptions()}</select></label>
       <label>New selling price (RM) <input name="price" inputmode="decimal"></label>`,
      "Save price", "price"),
    7: () => formPage("Target margin and alert threshold",
      "Products below the target margin are flagged. A cost rise above the threshold creates an alert.",
      `<label>Target margin (%) <input name="target" inputmode="decimal" value="${esc(data.settings.target)}"></label>
       <label>Alert threshold (%) <input name="threshold" inputmode="decimal" value="${esc(data.settings.threshold)}"></label>`,
      "Save settings", "settings"),
    8: drawAlerts,
    9: drawReport,
    10: () => formPage("Pricing simulation", "Try a target margin and see the price you would need. Nothing is changed.",
      `<label>Product <select name="product">${productOptions()}</select></label>
       <label>Target margin to test (%) <input name="target" inputmode="decimal" value="${esc(data.settings.target)}"></label>`,
      "Calculate", "simulate"),
    11: drawAI,
  };
  pages[current]();
}

function drawStock() {
  const owner = data.user.owner;
  const head = owner ? "<th>ID</th><th>Product</th><th>Price (RM)</th><th>Stock</th><th>Latest cost</th><th>Margin</th><th>Status</th>"
    : "<th>ID</th><th>Product</th><th>Price (RM)</th><th>Stock</th>";
  const rows = data.products.map((p) => "<tr>" + `<td>${esc(p.id)}</td><td>${esc(p.name)}</td><td>${esc(p.price)}</td><td>${p.stock}</td>`
    + (owner ? `<td>${esc(p.cost)}</td><td>${esc(p.margin)}</td><td class="${p.status === "OK" ? "" : "warn"}">${esc(p.status)}</td>` : "")
    + "</tr>").join("");
  $("page").innerHTML = title("Stock", "Every product, its selling price and how many are left.")
    + `<div class="table-wrap"><table><tr>${head}</tr>${rows}</table></div>`
    + (owner ? `<div class="row-actions"><button class="danger" id="reset">Reset demo data</button></div>` : "");
  if (owner) {
    $("reset").addEventListener("click", async () => {
      try {
        const reply = await api("reset");
        toast("ok", reply.message);
        data = await api("state");
        drawPage();
      } catch (e) {
        showError(e);
      }
    });
  }
}

function drawAlerts() {
  const rows = data.alerts.map((a) => `<tr><td>${esc(a.product)}</td><td>${esc(a.before)}</td><td>${esc(a.latest)}</td>`
    + `<td class="warn">${esc(a.rise)}</td><td>${esc(a.margin)}</td><td>${esc(a.cheapest)}</td></tr>`).join("");
  $("page").innerHTML = title("Price-hike alerts",
    "Latest cost more than " + data.settings.threshold + "% above the average of the 3 purchases before it.")
    + (data.alerts.length === 0 ? "<p>No price hikes right now.</p>"
      : `<div class="table-wrap"><table><tr><th>Product</th><th>Earlier avg</th><th>Latest</th><th>Rise</th><th>Margin now</th><th>Cheapest latest price</th></tr>${rows}</table></div>`
        + `<div class="row-actions"><button class="primary" id="toAI">Ask AI about an alert</button></div>`);
  if (data.alerts.length > 0) $("toAI").addEventListener("click", () => openItem(11));
}

async function drawReport() {
  $("page").innerHTML = title("Profit report", "Margin = (selling price - latest cost) / selling price. \"!\" marks products below target.")
    + `<div class="row-actions"><button class="primary" id="save">Save reports to file</button></div><pre class="report" id="rep">Loading...</pre>`
    + `<pre class="report" id="rep2"></pre>`;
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

function drawAI() {
  if (data.alerts.length === 0) {
    $("page").innerHTML = title("Ask AI about an alert", "There are no price-hike alerts right now, so there is nothing to ask about.");
    return;
  }
  const alertOptions = data.alerts.map((a, i) => `<option value="${i}">${esc(a.product)} (${esc(a.rise)})</option>`).join("");
  const languageOptions = data.languages.map((l, i) => `<option value="${i}">${esc(l)}</option>`).join("");
  $("page").innerHTML = title("Ask AI about an alert", "Java works out the numbers; the AI explains them and drafts a WhatsApp message to the supplier.")
    + `<form class="card" id="f"><label>Price-hike alert <select name="alert">${alertOptions}</select></label>`
    + `<label>Message language <select name="language">${languageOptions}</select></label>`
    + `<button class="primary" type="submit">Ask AI</button></form>`
    + `<div class="label">What happened</div><div class="box" id="explain"></div>`
    + `<div class="label">Message for your supplier <button class="ghost" id="copy" type="button">Copy</button></div>`
    + `<div class="box" id="message"></div>`;
  $("copy").addEventListener("click", async () => {
    try {
      await navigator.clipboard.writeText($("message").textContent);
      toast("ok", "Copied. Paste it into WhatsApp.");
    } catch (e) {
      toast("warn", "Copy is blocked here. Select the text and copy it by hand.");
    }
  });
  $("f").addEventListener("submit", async (event) => {
    event.preventDefault();
    const button = event.target.querySelector("button");
    button.disabled = true;
    button.textContent = "Asking the AI...";
    try {
      const reply = await api("ai", Object.fromEntries(new FormData(event.target)));
      if (reply.ok) {
        $("explain").textContent = reply.explain;
        $("message").textContent = reply.message;
        toast("ok", "Done. This reply was saved to ai_log.txt.");
      } else {
        $("explain").textContent = reply.fallback;
        $("message").textContent = "";
        toast("warn", reply.fallback, "AIServiceException caught");
      }
    } catch (e) {
      showError(e);
    }
    button.disabled = false;
    button.textContent = "Ask AI";
  });
}

// ---------- start ----------
if (token) {
  loadState().catch(showLogin);
} else {
  showLogin();
}
