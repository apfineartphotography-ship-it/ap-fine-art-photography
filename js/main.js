import { STUDIO_CONFIG } from "./firebase-config.js";
import { dataService, formatLkr } from "./data-service.js";
import {
  escapeHtml,
  renderBookingView,
  renderGalleryView,
  renderHomeView,
  renderOrdersView,
  renderPrintsView
} from "./ui-client.js";
import { renderAdminView } from "./ui-admin.js";

const now = new Date();
const ui = {
  route: "home",
  portfolioFilter: "All",
  printFilter: "All",
  selectedPackageId: null,
  selectedDate: "",
  calYear: now.getFullYear(),
  calMonth: now.getMonth(),
  cart: [],
  galleryCodeInput: "",
  activeGalleryId: null,
  adminTab: "bookings",
  editingPackageId: null,
  editingProductId: null
};

let currentSnapshot = {
  state: dataService.state,
  user: dataService.user,
  mode: dataService.mode
};

const appRoot = document.getElementById("app-root");
const syncPill = document.getElementById("sync-pill");
const authSlot = document.getElementById("auth-slot");
const navAdminBtn = document.getElementById("nav-admin-btn");
const floatingDock = document.getElementById("floating-dock");
const dockIndicator = document.getElementById("dock-indicator");
const modalRoot = document.getElementById("modal-root");
const toastContainer = document.getElementById("toast-container");
document.getElementById("footer-year").textContent = String(now.getFullYear());

const APPEARANCE_KEY = "ap_web_appearance_v1";
const THEME_LIST = [
  { id: "obsidian", label: "Obsidian Gold", bg: "#070709", ink: "#f8f7f3", dot1: "#d4af37", dot2: "#181410" },
  { id: "forest", label: "Forest Cream", bg: "#f7f1de", ink: "#1b2a1e", dot1: "#1f4a2a", dot2: "#b8923a" },
  { id: "midnight", label: "Midnight Jade", bg: "#0e1613", ink: "#f1f8f4", dot1: "#6bbf94", dot2: "#162c22" },
  { id: "rose", label: "Velvet Rose", bg: "#110b0e", ink: "#fdf4f7", dot1: "#d88ca0", dot2: "#361825" },
  { id: "ivory", label: "Ivory Gallery", bg: "#f5f4f0", ink: "#141418", dot1: "#b8923a", dot2: "#141418" }
];

let appearance = {
  theme: "obsidian",
  glass: "frosted",
  corners: "oneui",
  orbs: "on"
};

try {
  const savedApp = localStorage.getItem(APPEARANCE_KEY);
  if (savedApp) appearance = { ...appearance, ...JSON.parse(savedApp) };
} catch {}

function applyAppearance() {
  const root = document.documentElement;
  root.dataset.theme = appearance.theme;
  root.dataset.glass = appearance.glass;
  root.dataset.corners = appearance.corners;
  root.dataset.orbs = appearance.orbs;
  try {
    localStorage.setItem(APPEARANCE_KEY, JSON.stringify(appearance));
  } catch {}
}
applyAppearance();

function updateDockIndicator() {
  if (!floatingDock || !dockIndicator) return;
  const activeBtn = floatingDock.querySelector(".dock-btn.active:not(.hidden)");
  if (!activeBtn) return;
  const left = activeBtn.offsetLeft - 7;
  const width = activeBtn.offsetWidth;
  dockIndicator.style.width = `${width}px`;
  dockIndicator.style.transform = `translateX(${left}px)`;
  dockIndicator.classList.add("ready");
}

window.addEventListener("resize", () => requestAnimationFrame(updateDockIndicator));

export function showToast(message) {
  const el = document.createElement("div");
  el.className = "toast";
  el.textContent = message;
  toastContainer.appendChild(el);
  setTimeout(() => {
    el.style.opacity = "0";
    setTimeout(() => el.remove(), 260);
  }, 3600);
}

function renderChrome() {
  const { user, mode } = currentSnapshot;
  const themeObj = THEME_LIST.find((t) => t.id === appearance.theme) || THEME_LIST[0];

  // Sync status pill inside curved header
  if (syncPill) {
    if (mode === "firebase") {
      syncPill.innerHTML = `<span class="sync-dot live"></span><span>Live Sync • ${escapeHtml(themeObj.label)}</span>`;
    } else {
      syncPill.innerHTML = `<span class="sync-dot"></span><span>Preview Mode • ${escapeHtml(themeObj.label)}</span>`;
    }
  }

  // Auth slot
  if (user) {
    const initials = (user.displayName || "U")
      .split(" ")
      .map((s) => s[0])
      .join("")
      .slice(0, 2)
      .toUpperCase();
    authSlot.innerHTML = `
      <div class="user-chip">
        <div class="user-avatar">
          ${user.photoURL ? `<img src="${escapeHtml(user.photoURL)}" alt="avatar" />` : initials}
        </div>
        <div class="small hide-xs" style="line-height:1.2">
          <div style="font-weight:600">${escapeHtml(user.displayName)}</div>
          <div style="font-size:0.68rem;color:#f2d67b">${user.isAdmin ? "Studio Admin" : "Client"}</div>
        </div>
        <button class="btn btn-ghost btn-sm" style="padding:5px 10px" data-sign-out>Logout</button>
      </div>
    `;
  } else {
    authSlot.innerHTML = `
      <button class="btn btn-gold btn-sm" data-open-auth>Google Sign In</button>
    `;
  }

  // Show Admin dock button for admins OR in Demo mode
  if (navAdminBtn) {
    if (user?.isAdmin || mode === "demo") {
      navAdminBtn.classList.remove("hidden");
    } else {
      navAdminBtn.classList.add("hidden");
    }
  }

  document.querySelectorAll(".dock-btn[data-nav]").forEach((btn) => {
    btn.classList.toggle("active", btn.dataset.nav === ui.route);
  });
  requestAnimationFrame(updateDockIndicator);
}

let lastRenderedRoute = null;

function renderApp() {
  renderChrome();
  const { state, user, mode } = currentSnapshot;

  if (!ui.selectedPackageId && state.packages.length > 0) {
    ui.selectedPackageId = state.packages[0].id;
  }

  let html = "";
  switch (ui.route) {
    case "booking":
      html = renderBookingView(state, user, ui);
      break;
    case "prints":
      html = renderPrintsView(state, ui);
      break;
    case "gallery":
      html = renderGalleryView(state, user, ui);
      break;
    case "orders":
      html = renderOrdersView(state, user);
      break;
    case "admin":
      html = renderAdminView(state, user, ui, mode);
      break;
    case "home":
    default:
      html = renderHomeView(state, ui);
      break;
  }

  appRoot.innerHTML = html;
  if (lastRenderedRoute !== ui.route) {
    appRoot.classList.remove("view-enter");
    void appRoot.offsetWidth;
    appRoot.classList.add("view-enter");
    lastRenderedRoute = ui.route;
  }
  requestAnimationFrame(updateDockIndicator);
}

function openCustomizerModal() {
  openModal(`
    <div class="modal-header">
      <div>
        <div class="eyebrow">Studio Appearance</div>
        <h3 style="font-family:var(--font-serif);font-size:1.95rem;margin-top:4px">Customize Website Look</h3>
      </div>
      <button class="modal-close" data-close-modal>✕</button>
    </div>

    <div style="display:grid;gap:18px">
      <div>
        <div class="form-label">Color Theme (5 Luxury Presets)</div>
        <div class="theme-swatch-grid">
          ${THEME_LIST.map(
            (t) => `
            <button
              type="button"
              class="theme-swatch ${appearance.theme === t.id ? "active" : ""}"
              style="background:${t.bg};color:${t.ink}"
              data-set-theme="${t.id}"
            >
              <div class="swatch-dots">
                <span style="background:${t.dot1}"></span>
                <span style="background:${t.dot2}"></span>
              </div>
              <span style="font-size:0.76rem;font-weight:700">${escapeHtml(t.label)}</span>
            </button>
          `
          ).join("")}
        </div>
      </div>

      <div>
        <div class="form-label" style="margin-bottom:8px">Surface Style</div>
        <div style="display:flex;gap:10px">
          <button type="button" class="filter-pill ${appearance.glass === "frosted" ? "active" : ""}" style="flex:1" data-set-glass="frosted">Frosted Glass</button>
          <button type="button" class="filter-pill ${appearance.glass === "solid" ? "active" : ""}" style="flex:1" data-set-glass="solid">Solid Matte</button>
        </div>
      </div>

      <div>
        <div class="form-label" style="margin-bottom:8px">One UI Corner Roundness</div>
        <div style="display:flex;gap:8px">
          <button type="button" class="filter-pill ${appearance.corners === "soft" ? "active" : ""}" style="flex:1" data-set-corners="soft">Soft (18px)</button>
          <button type="button" class="filter-pill ${appearance.corners === "oneui" ? "active" : ""}" style="flex:1" data-set-corners="oneui">One UI (26px)</button>
          <button type="button" class="filter-pill ${appearance.corners === "ultra" ? "active" : ""}" style="flex:1" data-set-corners="ultra">Ultra (34px)</button>
        </div>
      </div>

      <div>
        <div class="form-label" style="margin-bottom:8px">Ambient Floating Glow Orbs</div>
        <div style="display:flex;gap:10px">
          <button type="button" class="filter-pill ${appearance.orbs === "on" ? "active" : ""}" style="flex:1" data-set-orbs="on">Orbs On</button>
          <button type="button" class="filter-pill ${appearance.orbs === "off" ? "active" : ""}" style="flex:1" data-set-orbs="off">Orbs Off</button>
        </div>
      </div>

      <button type="button" class="btn btn-gold" data-close-modal>Done</button>
    </div>
  `);
}

function openModal(html) {
  modalRoot.innerHTML = `
    <div class="modal-backdrop" data-modal-backdrop>
      <div class="modal-card">${html}</div>
    </div>
  `;
}

function closeModal() {
  modalRoot.innerHTML = "";
}

function openAuthModal() {
  const { mode } = currentSnapshot;
  if (mode === "firebase") {
    dataService
      .signInWithGoogle()
      .then((u) => showToast(`Signed in as ${u.displayName || u.email}`))
      .catch((err) => showToast(`Google Sign-In error: ${err.message}`));
    return;
  }

  openModal(`
    <div class="modal-header">
      <div>
        <div class="eyebrow">Google Sign-In (Preview Mode)</div>
        <h3 style="font-family:var(--font-serif);font-size:1.85rem;margin-top:4px">Choose Test Account</h3>
      </div>
      <button class="modal-close" data-close-modal>✕</button>
    </div>
    <p class="small muted" style="margin-bottom:20px">
      When connected to Firebase, this button opens the real Google Sign-In popup. In Preview Mode, pick either role to test both Client &amp; Photographer workflows right now:
    </p>
    <div style="display:grid;gap:12px">
      <button class="btn btn-gold" data-demo-login="client">
        Google Sign-In as Client (Kavindu Perera)
      </button>
      <button class="btn btn-outline" data-demo-login="admin">
        ✦ Google Sign-In as Studio Admin (A&amp;P Photography)
      </button>
    </div>
  `);
}

function openPrintCheckoutModal() {
  const { user, state } = currentSnapshot;
  const s = state.settings || STUDIO_CONFIG.bankDetails;
  const total = ui.cart.reduce((sum, i) => sum + i.priceLkr * i.qty, 0);

  openModal(`
    <div class="modal-header">
      <div>
        <div class="eyebrow">Prints, Frames &amp; Albums Checkout</div>
        <h3 style="font-family:var(--font-serif);font-size:1.85rem;margin-top:4px">Complete Print Order</h3>
      </div>
      <button class="modal-close" data-close-modal>✕</button>
    </div>

    <div class="bank-box" style="margin-top:0">
      <div class="small" style="display:grid;gap:4px">
        ${ui.cart.map((c) => `<div>${escapeHtml(c.title)} × ${c.qty} — <strong class="gold-text">${formatLkr(c.priceLkr * c.qty)}</strong></div>`).join("")}
        <div style="border-top:1px solid var(--border-subtle);padding-top:8px;margin-top:6px">
          <strong>Order Total:</strong> <span class="gold-text" style="font-size:1.1rem">${formatLkr(total)}</span>
        </div>
        <div class="muted" style="margin-top:6px">
          Bank: ${escapeHtml(s.bankName || STUDIO_CONFIG.bankDetails.bankName)} • Acc: ${escapeHtml(s.accountNumber || STUDIO_CONFIG.bankDetails.accountNumber)}
        </div>
      </div>
    </div>

    <form id="print-checkout-form" class="form-grid" style="margin-top:16px">
      <div class="form-group">
        <label class="form-label">Full Name *</label>
        <input type="text" name="clientName" class="form-input" value="${escapeHtml(user?.displayName || "")}" required />
      </div>
      <div class="form-group">
        <label class="form-label">WhatsApp / Phone *</label>
        <input type="tel" name="clientPhone" class="form-input" placeholder="+94 7X XXX XXXX" required />
      </div>
      <div class="form-group full">
        <label class="form-label">Email *</label>
        <input type="email" name="clientEmail" class="form-input" value="${escapeHtml(user?.email || "")}" required />
      </div>
      <div class="form-group full">
        <label class="form-label">Delivery Address (Sri Lanka) *</label>
        <textarea name="deliveryAddress" class="form-textarea" placeholder="Street, City, District..." required></textarea>
      </div>
      <div class="form-group">
        <label class="form-label">Payment Method</label>
        <select name="paymentMethod" class="form-select">
          <option value="Bank Transfer">Bank Transfer (Upload Slip)</option>
          <option value="Online Payment">Online Payment (PayHere)</option>
          <option value="Cash on Pickup">Studio Pickup</option>
        </select>
      </div>
      <div class="form-group">
        <label class="form-label">Reference No.</label>
        <input type="text" name="paymentRef" class="form-input" placeholder="e.g. COM-55412" />
      </div>
      <div class="form-group full">
        <label class="form-label">Upload Bank Slip (Optional)</label>
        <input type="file" name="slipFile" accept="image/*" class="form-input" />
      </div>
      <div class="form-group full" style="margin-top:6px">
        <button type="submit" class="btn btn-gold">Place Print Order (${formatLkr(total)})</button>
      </div>
    </form>
  `);
}

function openSlipUploadModal(bookingId) {
  const s = currentSnapshot.state.settings || STUDIO_CONFIG.bankDetails;
  openModal(`
    <div class="modal-header">
      <div>
        <div class="eyebrow">Advance Confirmation</div>
        <h3 style="font-family:var(--font-serif);font-size:1.75rem;margin-top:4px">Upload Bank Transfer Slip</h3>
      </div>
      <button class="modal-close" data-close-modal>✕</button>
    </div>
    <div class="bank-box" style="margin-top:0">
      <div class="small">
        <strong>${escapeHtml(s.bankName || STUDIO_CONFIG.bankDetails.bankName)}</strong><br/>
        Account: ${escapeHtml(s.accountName || STUDIO_CONFIG.bankDetails.accountName)}<br/>
        No: <span class="gold-text">${escapeHtml(s.accountNumber || STUDIO_CONFIG.bankDetails.accountNumber)}</span>
      </div>
    </div>
    <form id="booking-slip-update-form" data-booking-id="${escapeHtml(bookingId)}" class="form-grid" style="margin-top:16px">
      <div class="form-group full">
        <label class="form-label">Bank Reference Number *</label>
        <input type="text" name="paymentRef" class="form-input" placeholder="e.g. COM-984312" required />
      </div>
      <div class="form-group full">
        <label class="form-label">Select Bank Slip Image *</label>
        <input type="file" name="slipFile" accept="image/*" class="form-input" required />
      </div>
      <div class="form-group full">
        <button type="submit" class="btn btn-gold">Submit Slip for Verification</button>
      </div>
    </form>
  `);
}

function openLightbox(imgUrl, title) {
  openModal(`
    <div class="modal-header">
      <h3 style="font-family:var(--font-serif);font-size:1.6rem">${escapeHtml(title || "Preview")}</h3>
      <button class="modal-close" data-close-modal>✕</button>
    </div>
    <img src="${escapeHtml(imgUrl)}" alt="${escapeHtml(title || "Preview")}" style="width:100%;max-height:70vh;object-fit:contain;border-radius:12px" />
  `);
}

// -------------------- GLOBAL EVENT DELEGATION --------------------
document.addEventListener("click", async (e) => {
  const target = e.target.closest(
    "[data-nav],[data-open-auth],[data-open-customizer],[data-set-theme],[data-set-glass],[data-set-corners],[data-set-orbs],[data-sign-out],[data-demo-login],[data-close-modal],[data-modal-backdrop],[data-portfolio-filter],[data-choose-package],[data-cal-shift],[data-select-date],[data-print-filter],[data-add-cart],[data-clear-cart],[data-open-print-checkout],[data-try-demo-pin],[data-select-gallery],[data-toggle-photo],[data-lightbox-img],[data-upload-slip-booking],[data-admin-tab],[data-admin-verify-booking],[data-admin-mark-paid],[data-admin-verify-print],[data-admin-toggle-date],[data-admin-edit-pkg],[data-admin-cancel-edit-pkg],[data-admin-delete-pkg],[data-admin-edit-prod],[data-admin-cancel-edit-prod],[data-admin-delete-prod],[data-admin-delete-portfolio],[data-admin-toggle-download],[data-seed-firebase],[data-reset-demo]"
  );
  if (!target) return;

  if (target.hasAttribute("data-open-customizer")) {
    openCustomizerModal();
    return;
  }

  if (target.hasAttribute("data-set-theme")) {
    appearance.theme = target.dataset.setTheme;
    applyAppearance();
    renderChrome();
    openCustomizerModal();
    showToast(`Theme switched to ${THEME_LIST.find((t) => t.id === appearance.theme)?.label || appearance.theme}!`);
    return;
  }

  if (target.hasAttribute("data-set-glass")) {
    appearance.glass = target.dataset.setGlass;
    applyAppearance();
    openCustomizerModal();
    return;
  }

  if (target.hasAttribute("data-set-corners")) {
    appearance.corners = target.dataset.setCorners;
    applyAppearance();
    openCustomizerModal();
    return;
  }

  if (target.hasAttribute("data-set-orbs")) {
    appearance.orbs = target.dataset.setOrbs;
    applyAppearance();
    openCustomizerModal();
    return;
  }

  if (target.hasAttribute("data-nav")) {
    e.preventDefault();
    ui.route = target.dataset.nav;
    window.scrollTo({ top: 0, behavior: "smooth" });
    renderApp();
    return;
  }

  if (target.hasAttribute("data-open-auth")) {
    openAuthModal();
    return;
  }

  if (target.hasAttribute("data-demo-login")) {
    const role = target.dataset.demoLogin;
    await dataService.signInWithGoogle(role);
    closeModal();
    if (role === "admin") ui.route = "admin";
    showToast(role === "admin" ? "Signed in as Studio Admin!" : "Signed in as Client!");
    renderApp();
    return;
  }

  if (target.hasAttribute("data-sign-out")) {
    await dataService.signOut();
    if (ui.route === "admin") ui.route = "home";
    showToast("Signed out successfully.");
    renderApp();
    return;
  }

  if (target.hasAttribute("data-close-modal") || (target.hasAttribute("data-modal-backdrop") && e.target === target)) {
    closeModal();
    return;
  }

  if (target.hasAttribute("data-portfolio-filter")) {
    ui.portfolioFilter = target.dataset.portfolioFilter;
    renderApp();
    return;
  }

  if (target.hasAttribute("data-choose-package")) {
    ui.selectedPackageId = target.dataset.choosePackage;
    ui.route = "booking";
    window.scrollTo({ top: 0, behavior: "smooth" });
    renderApp();
    return;
  }

  if (target.hasAttribute("data-cal-shift")) {
    const delta = Number(target.dataset.calShift);
    const next = new Date(ui.calYear, ui.calMonth + delta, 1);
    ui.calYear = next.getFullYear();
    ui.calMonth = next.getMonth();
    renderApp();
    return;
  }

  if (target.hasAttribute("data-select-date")) {
    ui.selectedDate = target.dataset.selectDate;
    showToast(`Selected event date: ${ui.selectedDate}`);
    renderApp();
    return;
  }

  if (target.hasAttribute("data-print-filter")) {
    ui.printFilter = target.dataset.printFilter;
    renderApp();
    return;
  }

  if (target.hasAttribute("data-add-cart")) {
    const prod = currentSnapshot.state.products.find((p) => p.id === target.dataset.addCart);
    if (!prod) return;
    const existing = ui.cart.find((c) => c.productId === prod.id);
    if (existing) existing.qty += 1;
    else {
      ui.cart.push({
        productId: prod.id,
        title: prod.title,
        size: prod.size,
        priceLkr: prod.priceLkr,
        qty: 1
      });
    }
    showToast(`Added "${prod.title}" to your Print Order`);
    renderApp();
    return;
  }

  if (target.hasAttribute("data-clear-cart")) {
    ui.cart = [];
    renderApp();
    return;
  }

  if (target.hasAttribute("data-open-print-checkout")) {
    openPrintCheckoutModal();
    return;
  }

  if (target.hasAttribute("data-try-demo-pin")) {
    ui.galleryCodeInput = target.dataset.tryDemoPin;
    showToast("Unlocked sample private gallery!");
    renderApp();
    return;
  }

  if (target.hasAttribute("data-select-gallery")) {
    ui.activeGalleryId = target.dataset.selectGallery;
    renderApp();
    return;
  }

  if (target.hasAttribute("data-toggle-photo")) {
    const [galId, phId] = target.dataset.togglePhoto.split("::");
    await dataService.toggleGalleryPhotoSelection(galId, phId);
    showToast("Album photo selection updated!");
    return;
  }

  if (target.hasAttribute("data-lightbox-img")) {
    openLightbox(target.dataset.lightboxImg, target.dataset.lightboxTitle);
    return;
  }

  if (target.hasAttribute("data-upload-slip-booking")) {
    openSlipUploadModal(target.dataset.uploadSlipBooking);
    return;
  }

  // ---- ADMIN ACTIONS ----
  if (target.hasAttribute("data-admin-tab")) {
    ui.adminTab = target.dataset.adminTab;
    renderApp();
    return;
  }

  if (target.hasAttribute("data-admin-verify-booking")) {
    const id = target.dataset.adminVerifyBooking;
    await dataService.updateBooking(id, {
      paymentStatus: "Advance Verified",
      status: "Confirmed"
    });
    showToast(`Booking ${id} advance verified & confirmed!`);
    return;
  }

  if (target.hasAttribute("data-admin-mark-paid")) {
    const id = target.dataset.adminMarkPaid;
    await dataService.updateBooking(id, {
      paymentStatus: "Paid in Full",
      status: "Confirmed"
    });
    showToast(`Booking ${id} marked Paid in Full!`);
    return;
  }

  if (target.hasAttribute("data-admin-verify-print")) {
    const id = target.dataset.adminVerifyPrint;
    await dataService.updatePrintOrder(id, {
      paymentStatus: "Verified",
      status: "Printing"
    });
    showToast(`Print order ${id} payment verified!`);
    return;
  }

  if (target.hasAttribute("data-admin-toggle-date")) {
    const dateStr = target.dataset.adminToggleDate;
    await dataService.toggleBlockedDate(dateStr, "Blocked by A&P Studio");
    showToast(`Updated availability for ${dateStr}`);
    return;
  }

  if (target.hasAttribute("data-admin-edit-pkg")) {
    ui.editingPackageId = target.dataset.adminEditPkg;
    renderApp();
    return;
  }

  if (target.hasAttribute("data-admin-cancel-edit-pkg")) {
    ui.editingPackageId = null;
    renderApp();
    return;
  }

  if (target.hasAttribute("data-admin-delete-pkg")) {
    if (ui.editingPackageId === target.dataset.adminDeletePkg) ui.editingPackageId = null;
    await dataService.deletePackage(target.dataset.adminDeletePkg);
    showToast("Package removed.");
    return;
  }

  if (target.hasAttribute("data-admin-edit-prod")) {
    ui.editingProductId = target.dataset.adminEditProd;
    renderApp();
    return;
  }

  if (target.hasAttribute("data-admin-cancel-edit-prod")) {
    ui.editingProductId = null;
    renderApp();
    return;
  }

  if (target.hasAttribute("data-admin-delete-prod")) {
    if (ui.editingProductId === target.dataset.adminDeleteProd) ui.editingProductId = null;
    await dataService.deleteProduct(target.dataset.adminDeleteProd);
    showToast("Product removed.");
    return;
  }

  if (target.hasAttribute("data-admin-delete-portfolio")) {
    await dataService.deletePortfolioItem(target.dataset.adminDeletePortfolio);
    showToast("Portfolio photo removed.");
    return;
  }

  if (target.hasAttribute("data-admin-toggle-download")) {
    const id = target.dataset.adminToggleDownload;
    const gal = currentSnapshot.state.privateGalleries.find((g) => g.id === id);
    if (gal) {
      await dataService.updateGallery(id, { downloadUnlocked: !gal.downloadUnlocked });
      showToast(gal.downloadUnlocked ? "Downloads locked." : "Full-res downloads unlocked!");
    }
    return;
  }

  if (target.hasAttribute("data-seed-firebase")) {
    await dataService.seedFirebaseInitialData();
    showToast("Seeded initial packages, prints & portfolio to Firebase!");
    return;
  }

  if (target.hasAttribute("data-reset-demo")) {
    dataService.resetDemoData();
    showToast("Demo studio data reset to defaults.");
    return;
  }
});

// -------------------- CHANGE & SUBMIT HANDLERS --------------------
document.addEventListener("change", async (e) => {
  if (e.target.id === "booking-pkg-select") {
    ui.selectedPackageId = e.target.value;
    renderApp();
    return;
  }

  if (e.target.id === "booking-slip-file" && e.target.files?.[0]) {
    const preview = document.getElementById("booking-slip-preview");
    if (preview) {
      preview.src = URL.createObjectURL(e.target.files[0]);
      preview.classList.remove("hidden");
    }
    return;
  }

  if (e.target.hasAttribute("data-admin-booking-status")) {
    const id = e.target.dataset.adminBookingStatus;
    await dataService.updateBooking(id, { status: e.target.value });
    showToast(`Booking ${id} status updated to ${e.target.value}`);
    return;
  }

  if (e.target.hasAttribute("data-admin-print-status")) {
    const id = e.target.dataset.adminPrintStatus;
    await dataService.updatePrintOrder(id, { status: e.target.value });
    showToast(`Print order ${id} status updated to ${e.target.value}`);
    return;
  }
});

document.addEventListener("submit", async (e) => {
  const form = e.target;
  const formId = form.getAttribute ? form.getAttribute("id") : "";

  // Shoot Booking Submit
  if (formId === "booking-form") {
    e.preventDefault();
    const fd = new FormData(form);
    const eventDate = fd.get("eventDate");
    if (!eventDate) {
      showToast("Please select an available date on the calendar first!");
      return;
    }
    const pkg = currentSnapshot.state.packages.find((p) => p.id === fd.get("packageId"));
    if (!pkg) return;

    const slipFile = fd.get("slipFile");
    let slipImageUrl = "";
    if (slipFile && slipFile.size > 0) {
      showToast("Uploading bank transfer slip...");
      slipImageUrl = await dataService.uploadImage(slipFile, "slips");
    }

    const advPct = Number(currentSnapshot.state.settings?.advancePercentage ?? STUDIO_CONFIG.bankDetails.advancePercentage);
    const advanceAmountLkr = Math.round((pkg.priceLkr * advPct) / 100);

    const record = await dataService.createBooking({
      clientName: String(fd.get("clientName") || "").trim(),
      clientEmail: String(fd.get("clientEmail") || "").trim(),
      clientPhone: String(fd.get("clientPhone") || "").trim(),
      packageId: pkg.id,
      packageTitle: pkg.title,
      category: pkg.category,
      eventDate: String(eventDate),
      eventVenue: String(fd.get("eventVenue") || "").trim(),
      notes: String(fd.get("notes") || "").trim(),
      totalAmountLkr: pkg.priceLkr,
      advanceAmountLkr,
      paymentMethod: String(fd.get("paymentMethod") || "Bank Transfer"),
      paymentRef: String(fd.get("paymentRef") || "").trim(),
      slipImageUrl,
      paymentStatus: slipImageUrl ? "Slip Uploaded" : "Unpaid",
      status: "Pending"
    });

    ui.selectedDate = "";
    ui.route = "orders";
    window.scrollTo({ top: 0, behavior: "smooth" });
    showToast(`Booking ${record.id} submitted! Track status in My Orders.`);
    renderApp();
    return;
  }

  // Print Order Checkout Submit
  if (formId === "print-checkout-form") {
    e.preventDefault();
    const fd = new FormData(form);
    const slipFile = fd.get("slipFile");
    let slipImageUrl = "";
    if (slipFile && slipFile.size > 0) {
      slipImageUrl = await dataService.uploadImage(slipFile, "slips");
    }
    const totalAmountLkr = ui.cart.reduce((s, i) => s + i.priceLkr * i.qty, 0);
    const record = await dataService.createPrintOrder({
      clientName: String(fd.get("clientName") || "").trim(),
      clientEmail: String(fd.get("clientEmail") || "").trim(),
      clientPhone: String(fd.get("clientPhone") || "").trim(),
      deliveryAddress: String(fd.get("deliveryAddress") || "").trim(),
      items: [...ui.cart],
      totalAmountLkr,
      paymentMethod: String(fd.get("paymentMethod") || "Bank Transfer"),
      paymentRef: String(fd.get("paymentRef") || "").trim(),
      slipImageUrl,
      paymentStatus: slipImageUrl ? "Slip Uploaded" : "Unpaid",
      status: "Pending"
    });

    ui.cart = [];
    closeModal();
    ui.route = "orders";
    window.scrollTo({ top: 0, behavior: "smooth" });
    showToast(`Print Order ${record.id} placed successfully!`);
    renderApp();
    return;
  }

  // Re-upload Bank Slip for existing booking
  if (formId === "booking-slip-update-form") {
    e.preventDefault();
    const bookingId = form.dataset.bookingId;
    const fd = new FormData(form);
    const slipFile = fd.get("slipFile");
    if (!slipFile || slipFile.size === 0) return;
    const slipImageUrl = await dataService.uploadImage(slipFile, "slips");
    await dataService.updateBooking(bookingId, {
      paymentRef: String(fd.get("paymentRef") || "").trim(),
      slipImageUrl,
      paymentStatus: "Slip Uploaded"
    });
    closeModal();
    showToast(`Bank slip uploaded for ${bookingId}! Waiting for Admin verification.`);
    return;
  }

  // Unlock Private Gallery by PIN
  if (formId === "gallery-code-form") {
    e.preventDefault();
    const fd = new FormData(form);
    ui.galleryCodeInput = String(fd.get("accessCode") || "").trim();
    renderApp();
    return;
  }

  // Admin: Add or Edit Package
  if (formId === "admin-add-package-form") {
    e.preventDefault();
    const fd = new FormData(form);
    const editId = String(fd.get("editId") || "").trim();
    const features = String(fd.get("features") || "")
      .split("\n")
      .map((s) => s.trim())
      .filter(Boolean);
    await dataService.savePackage({
      id: editId || undefined,
      title: String(fd.get("title") || "").trim(),
      category: String(fd.get("category") || "Weddings"),
      priceLkr: Number(fd.get("priceLkr") || 0),
      duration: String(fd.get("duration") || "").trim(),
      description: String(fd.get("description") || "").trim() || "Bespoke A&P Fine Art collection.",
      features,
      featured: fd.get("featured") === "true"
    });
    ui.editingPackageId = null;
    form.reset();
    showToast(editId ? "Package & price updated live!" : "New photography package published live!");
    renderApp();
    return;
  }

  // Admin: Add or Edit Print Product
  if (formId === "admin-add-product-form") {
    e.preventDefault();
    const fd = new FormData(form);
    const editId = String(fd.get("editId") || "").trim();
    const imgFile = fd.get("productImage");
    let imageUrl = String(fd.get("existingImageUrl") || "./assets/portfolio-album.jpg");
    if (imgFile && imgFile.size > 0) {
      imageUrl = await dataService.uploadImage(imgFile, "galleries");
    }
    await dataService.saveProduct({
      id: editId || undefined,
      title: String(fd.get("title") || "").trim(),
      category: String(fd.get("category") || "Albums"),
      priceLkr: Number(fd.get("priceLkr") || 0),
      size: String(fd.get("size") || "").trim(),
      description: String(fd.get("description") || "").trim(),
      imageUrl,
      inStock: true
    });
    ui.editingProductId = null;
    form.reset();
    showToast(editId ? "Product & price updated live!" : "New print/album product added live!");
    renderApp();
    return;
  }

  // Admin: Save Studio Settings (Bank Details, Advance %, Tagline)
  if (formId === "admin-settings-form") {
    e.preventDefault();
    const fd = new FormData(form);
    await dataService.saveSettings({
      tagline: String(fd.get("tagline") || "").trim() || STUDIO_CONFIG.tagline,
      phoneDisplay: String(fd.get("phoneDisplay") || "").trim() || STUDIO_CONFIG.phoneDisplay,
      advancePercentage: Number(fd.get("advancePercentage") || 30),
      bankName: String(fd.get("bankName") || "").trim(),
      accountName: String(fd.get("accountName") || "").trim(),
      accountNumber: String(fd.get("accountNumber") || "").trim(),
      branch: String(fd.get("branch") || "").trim()
    });
    showToast("Studio settings & bank details updated live!");
    return;
  }

  // Admin: Add Portfolio Showcase Photo
  if (formId === "admin-add-portfolio-form") {
    e.preventDefault();
    const fd = new FormData(form);
    const file = fd.get("portfolioImage");
    if (!file || file.size === 0) return;
    const imageUrl = await dataService.uploadImage(file, "galleries");
    await dataService.savePortfolioItem({
      title: String(fd.get("title") || "").trim(),
      category: String(fd.get("category") || "Weddings"),
      location: String(fd.get("location") || "").trim() || "Sri Lanka",
      imageUrl
    });
    form.reset();
    showToast("New portfolio photo published!");
    return;
  }

  // Admin: Create Private Client Gallery
  if (formId === "admin-add-gallery-form") {
    e.preventDefault();
    const fd = new FormData(form);
    const files = form.querySelector('input[name="galleryPhotos"]')?.files || [];
    const photos = [];
    for (let i = 0; i < files.length; i++) {
      const url = await dataService.uploadImage(files[i], "galleries");
      photos.push({
        id: `ph-${Date.now()}-${i}`,
        title: files[i].name.replace(/\.[^.]+$/, ""),
        url
      });
    }
    if (photos.length === 0) {
      photos.push(
        { id: `ph-${Date.now()}-1`, title: "Signature Highlight 01", url: "./assets/portfolio-wedding.jpg" },
        { id: `ph-${Date.now()}-2`, title: "Signature Highlight 02", url: "./assets/portfolio-portrait.jpg" }
      );
    }
    await dataService.createGallery({
      title: String(fd.get("title") || "").trim(),
      clientEmail: String(fd.get("clientEmail") || "").trim(),
      accessCode: String(fd.get("accessCode") || "").trim().toUpperCase(),
      eventDate: String(fd.get("eventDate") || ""),
      downloadUnlocked: fd.get("downloadUnlocked") === "true",
      photos
    });
    form.reset();
    showToast("Private client gallery published!");
    return;
  }
});

// -------------------- BOOTSTRAP --------------------
dataService.subscribe((snapshot) => {
  currentSnapshot = snapshot;
  renderApp();
});
dataService.init();
