import { formatLkr } from "./data-service.js";
import { STUDIO_CONFIG } from "./firebase-config.js";
import { escapeHtml, renderCalendarWidget, statusBadge } from "./ui-client.js";

export function renderAdminView(state, user, ui, mode) {
  if (!user || !user.isAdmin) {
    return `
      <section class="page-section" style="border-bottom:none">
        <div class="container">
          <div class="card card-featured" style="max-width:560px;margin:40px auto;text-align:center;padding:42px 28px">
            <div class="eyebrow">Photographer Access Only</div>
            <h2 class="section-title" style="font-size:2.2rem">A&amp;P Admin Studio</h2>
            <p class="muted" style="margin:12px 0 22px">
              Sign in with the studio admin Google account (<strong>${escapeHtml(STUDIO_CONFIG.email)}</strong>)
              to manage bookings, verify bank slips, block calendar dates, edit packages, and deliver private client galleries.
            </p>
            <button class="btn btn-gold" data-open-auth>Sign in as Admin</button>
          </div>
        </div>
      </section>
    `;
  }

  const pendingSlips =
    state.bookings.filter((b) => b.paymentStatus === "Slip Uploaded").length +
    state.printOrders.filter((o) => o.paymentStatus === "Slip Uploaded").length;

  const totalRevenue =
    state.bookings
      .filter((b) => b.status !== "Cancelled")
      .reduce((s, b) => s + Number(b.totalAmountLkr || 0), 0) +
    state.printOrders
      .filter((o) => o.status !== "Cancelled")
      .reduce((s, o) => s + Number(o.totalAmountLkr || 0), 0);

  const tabs = [
    { id: "bookings", label: `Shoot Bookings (${state.bookings.length})` },
    { id: "prints", label: `Print & Album Orders (${state.printOrders.length})` },
    { id: "calendar", label: `Calendar Availability (${state.blockedDates.length})` },
    { id: "catalog", label: `Packages & Prices (${state.packages.length + state.products.length})` },
    { id: "galleries", label: `Client Galleries (${state.privateGalleries.length})` },
    { id: "settings", label: `Portfolio & Studio Settings` }
  ];

  return `
    <section class="page-section" style="border-bottom:none">
      <div class="container">
        <div class="section-header">
          <div>
            <div class="eyebrow">A&amp;P Photographer Management Console</div>
            <h2 class="section-title">Studio Command Center</h2>
            <p class="section-subtitle">
              Every approval, blocked date, price change, or gallery update syncs in real time to your Website &amp; Kotlin Android App.
            </p>
          </div>
          <div style="display:flex;gap:10px;flex-wrap:wrap">
            ${
              mode === "firebase"
                ? `<button class="btn btn-outline btn-sm" data-seed-firebase>Seed Initial Packages to Firebase</button>`
                : `<button class="btn btn-ghost btn-sm" data-reset-demo>Reset Demo Data</button>`
            }
          </div>
        </div>

        <!-- KPI Stats -->
        <div class="grid-4" style="margin-bottom:32px">
          <div class="stat-card">
            <div class="eyebrow">Total Shoot Bookings</div>
            <div class="stat-value">${state.bookings.length}</div>
          </div>
          <div class="stat-card">
            <div class="eyebrow">Pending Slip Reviews</div>
            <div class="stat-value" style="color:${pendingSlips > 0 ? "var(--warning)" : "var(--success)"}">${pendingSlips}</div>
          </div>
          <div class="stat-card">
            <div class="eyebrow">Print &amp; Album Orders</div>
            <div class="stat-value">${state.printOrders.length}</div>
          </div>
          <div class="stat-card">
            <div class="eyebrow">Pipeline Value</div>
            <div class="stat-value" style="font-size:1.75rem">${formatLkr(totalRevenue)}</div>
          </div>
        </div>

        <!-- Tabs -->
        <div class="admin-tabs">
          ${tabs
            .map(
              (t) => `
            <button
              class="filter-pill ${ui.adminTab === t.id ? "active" : ""}"
              data-admin-tab="${t.id}"
            >${t.label}</button>`
            )
            .join("")}
        </div>

        ${renderAdminTabContent(state, ui)}
      </div>
    </section>
  `;
}

function renderAdminTabContent(state, ui) {
  switch (ui.adminTab) {
    case "prints":
      return renderAdminPrintsTab(state);
    case "calendar":
      return renderAdminCalendarTab(state, ui);
    case "catalog":
      return renderAdminCatalogTab(state, ui);
    case "galleries":
      return renderAdminGalleriesTab(state);
    case "settings":
      return renderAdminSettingsTab(state);
    case "bookings":
    default:
      return renderAdminBookingsTab(state);
  }
}

function renderAdminBookingsTab(state) {
  if (state.bookings.length === 0) {
    return `<div class="card muted">No shoot bookings received yet.</div>`;
  }
  return `
    <div class="table-wrap">
      <table class="data-table">
        <thead>
          <tr>
            <th>Booking / Client</th>
            <th>Package &amp; Event Date</th>
            <th>Payment &amp; Slip</th>
            <th>Shoot Status</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          ${state.bookings
            .map(
              (b) => `
            <tr>
              <td>
                <div style="font-weight:600">${escapeHtml(b.clientName)}</div>
                <div class="small muted">${escapeHtml(b.id)} • ${escapeHtml(b.clientPhone)}</div>
                <div class="small muted">${escapeHtml(b.clientEmail)}</div>
              </td>
              <td>
                <div style="font-weight:500">${escapeHtml(b.packageTitle)}</div>
                <div class="small gold-text">${escapeHtml(b.eventDate)}</div>
                <div class="small muted">${escapeHtml(b.eventVenue)}</div>
              </td>
              <td>
                <div>${formatLkr(b.totalAmountLkr)}</div>
                <div style="margin:4px 0">${statusBadge(b.paymentStatus)}</div>
                <div class="small muted">${escapeHtml(b.paymentMethod)} ${b.paymentRef ? `(${escapeHtml(b.paymentRef)})` : ""}</div>
                ${
                  b.slipImageUrl
                    ? `<button class="btn btn-ghost btn-sm" style="margin-top:6px" data-lightbox-img="${escapeHtml(b.slipImageUrl)}" data-lightbox-title="Bank Slip — ${escapeHtml(b.clientName)} (${escapeHtml(b.id)})">Inspect Slip</button>`
                    : `<span class="small muted">No slip yet</span>`
                }
              </td>
              <td>
                <div style="margin-bottom:6px">${statusBadge(b.status)}</div>
                <select class="form-select" style="padding:7px 10px;font-size:0.8rem" data-admin-booking-status="${escapeHtml(b.id)}">
                  ${["Pending", "Confirmed", "Editing", "Completed", "Cancelled"]
                    .map((st) => `<option value="${st}" ${b.status === st ? "selected" : ""}>${st}</option>`)
                    .join("")}
                </select>
              </td>
              <td>
                <div style="display:flex;flex-direction:column;gap:6px">
                  ${
                    b.paymentStatus !== "Advance Verified" && b.paymentStatus !== "Paid in Full"
                      ? `<button class="btn btn-success btn-sm" data-admin-verify-booking="${escapeHtml(b.id)}">✓ Verify Advance</button>`
                      : `<button class="btn btn-outline btn-sm" data-admin-mark-paid="${escapeHtml(b.id)}">Mark Paid in Full</button>`
                  }
                  <a
                    href="https://wa.me/${(b.clientPhone || "").replace(/[^0-9]/g, "")}?text=${encodeURIComponent(`Hello ${b.clientName}, your booking ${b.id} with A&P Fine Art Photography (${b.eventDate}) is now ${b.status}!`)}"
                    target="_blank"
                    rel="noopener"
                    class="btn btn-whatsapp btn-sm"
                  >WhatsApp Client</a>
                </div>
              </td>
            </tr>
          `
            )
            .join("")}
        </tbody>
      </table>
    </div>
  `;
}

function renderAdminPrintsTab(state) {
  if (state.printOrders.length === 0) {
    return `<div class="card muted">No print, frame, or album orders yet.</div>`;
  }
  return `
    <div class="table-wrap">
      <table class="data-table">
        <thead>
          <tr>
            <th>Order / Client</th>
            <th>Items &amp; Delivery</th>
            <th>Payment &amp; Slip</th>
            <th>Fulfillment Status</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          ${state.printOrders
            .map(
              (o) => `
            <tr>
              <td>
                <div style="font-weight:600">${escapeHtml(o.clientName)}</div>
                <div class="small muted">${escapeHtml(o.id)} • ${escapeHtml(o.clientPhone)}</div>
              </td>
              <td>
                <div class="small">
                  ${(o.items || []).map((i) => `${escapeHtml(i.title)} × ${i.qty}`).join("<br/>")}
                </div>
                <div class="small muted" style="margin-top:4px">📍 ${escapeHtml(o.deliveryAddress)}</div>
              </td>
              <td>
                <div class="gold-text" style="font-weight:600">${formatLkr(o.totalAmountLkr)}</div>
                <div style="margin:4px 0">${statusBadge(o.paymentStatus)}</div>
                ${
                  o.slipImageUrl
                    ? `<button class="btn btn-ghost btn-sm" data-lightbox-img="${escapeHtml(o.slipImageUrl)}" data-lightbox-title="Print Order Slip — ${escapeHtml(o.id)}">Inspect Slip</button>`
                    : ""
                }
              </td>
              <td>
                <div style="margin-bottom:6px">${statusBadge(o.status)}</div>
                <select class="form-select" style="padding:7px 10px;font-size:0.8rem" data-admin-print-status="${escapeHtml(o.id)}">
                  ${["Pending", "Printing", "Dispatched", "Delivered", "Cancelled"]
                    .map((st) => `<option value="${st}" ${o.status === st ? "selected" : ""}>${st}</option>`)
                    .join("")}
                </select>
              </td>
              <td>
                ${
                  o.paymentStatus !== "Verified"
                    ? `<button class="btn btn-success btn-sm" data-admin-verify-print="${escapeHtml(o.id)}">✓ Verify Payment</button>`
                    : `<span class="small gold-text">Payment Verified</span>`
                }
              </td>
            </tr>
          `
            )
            .join("")}
        </tbody>
      </table>
    </div>
  `;
}

function renderAdminCalendarTab(state, ui) {
  return `
    <div class="grid-2" style="align-items:start">
      ${renderCalendarWidget({
        year: ui.calYear,
        month: ui.calMonth,
        bookings: state.bookings,
        blockedDates: state.blockedDates,
        selectedDate: null,
        isAdminMode: true
      })}
      <div class="card">
        <div class="eyebrow">Blocked Studio Dates</div>
        <h3 style="font-family:var(--font-serif);font-size:1.7rem;margin:6px 0 14px">
          Manage Unavailable Dates
        </h3>
        <p class="small muted" style="margin-bottom:16px">
          Click any free date on the calendar to block it instantly, or click an already-blocked date to reopen it for clients.
        </p>
        ${
          state.blockedDates.length === 0
            ? `<p class="small muted">No manually blocked dates.</p>`
            : `<div style="display:flex;flex-direction:column;gap:10px">
                ${state.blockedDates
                  .sort((a, b) => a.date.localeCompare(b.date))
                  .map(
                    (d) => `
                  <div style="display:flex;justify-content:space-between;align-items:center;padding:10px 14px;background:var(--field-bg);border:1px solid var(--border-subtle);border-radius:14px">
                    <div>
                      <strong class="gold-text">${escapeHtml(d.date)}</strong>
                      <div class="small muted">${escapeHtml(d.reason || "Blocked")}</div>
                    </div>
                    <button class="btn btn-danger btn-sm" data-admin-toggle-date="${escapeHtml(d.date)}">Unblock</button>
                  </div>
                `
                  )
                  .join("")}
              </div>`
        }
      </div>
    </div>
  `;
}

function renderAdminCatalogTab(state, ui) {
  const editPkg = state.packages.find((p) => p.id === ui.editingPackageId) || null;
  const editProd = state.products.find((p) => p.id === ui.editingProductId) || null;

  return `
    <div class="grid-2" style="align-items:start">
      <!-- Add / Edit Package -->
      <div class="card ${editPkg ? "card-featured" : ""}">
        <div style="display:flex;justify-content:space-between;align-items:center">
          <div class="eyebrow">Photography Collections</div>
          ${editPkg ? `<button type="button" class="btn btn-ghost btn-sm" data-admin-cancel-edit-pkg>Cancel Edit</button>` : ""}
        </div>
        <h3 style="font-family:var(--font-serif);font-size:1.7rem;margin:6px 0 16px">
          ${editPkg ? `Edit Package: ${escapeHtml(editPkg.title)}` : "Add New Package"}
        </h3>
        <form id="admin-add-package-form" class="form-grid">
          <input type="hidden" name="editId" value="${escapeHtml(editPkg?.id || "")}" />
          <div class="form-group full">
            <label class="form-label">Package Title *</label>
            <input type="text" name="title" class="form-input" value="${escapeHtml(editPkg?.title || "")}" placeholder="e.g. Signature Pre-Shoot Package" required />
          </div>
          <div class="form-group">
            <label class="form-label">Category</label>
            <select name="category" class="form-select">
              ${["Weddings", "Portraits", "Events", "Commercial"]
                .map((c) => `<option ${editPkg?.category === c ? "selected" : ""}>${c}</option>`)
                .join("")}
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">Price (LKR) *</label>
            <input type="number" name="priceLkr" class="form-input" value="${escapeHtml(editPkg?.priceLkr ?? "")}" placeholder="65000" required />
          </div>
          <div class="form-group">
            <label class="form-label">Duration *</label>
            <input type="text" name="duration" class="form-input" value="${escapeHtml(editPkg?.duration || "")}" placeholder="e.g. 5 Hours" required />
          </div>
          <div class="form-group">
            <label class="form-label">Highlight as Featured?</label>
            <select name="featured" class="form-select">
              <option value="false" ${!editPkg?.featured ? "selected" : ""}>Standard</option>
              <option value="true" ${editPkg?.featured ? "selected" : ""}>★ Featured Collection</option>
            </select>
          </div>
          <div class="form-group full">
            <label class="form-label">Description</label>
            <input type="text" name="description" class="form-input" value="${escapeHtml(editPkg?.description || "")}" placeholder="Short summary shown to clients..." />
          </div>
          <div class="form-group full">
            <label class="form-label">Features (one per line)</label>
            <textarea name="features" class="form-textarea" placeholder="200+ edited photos&#10;Private online gallery&#10;12x18 framed print">${escapeHtml((editPkg?.features || []).join("\n"))}</textarea>
          </div>
          <div class="form-group full">
            <button type="submit" class="btn btn-gold">${editPkg ? "Update Package & Price Live" : "Save New Package Live"}</button>
          </div>
        </form>

        <div style="margin-top:24px;display:flex;flex-direction:column;gap:10px">
          ${state.packages
            .map(
              (p) => `
            <div style="display:flex;justify-content:space-between;align-items:center;gap:10px;padding:12px;background:var(--field-bg);border:1px solid ${editPkg?.id === p.id ? "var(--gold)" : "var(--border-subtle)"};border-radius:14px">
              <div>
                <div style="font-weight:600">${escapeHtml(p.title)}</div>
                <div class="small muted">${escapeHtml(p.category)} • ${escapeHtml(p.duration)} • <span class="gold-text">${formatLkr(p.priceLkr)}</span></div>
              </div>
              <div style="display:flex;gap:6px">
                <button type="button" class="btn btn-outline btn-sm" data-admin-edit-pkg="${escapeHtml(p.id)}">Edit</button>
                <button type="button" class="btn btn-danger btn-sm" data-admin-delete-pkg="${escapeHtml(p.id)}">Delete</button>
              </div>
            </div>
          `
            )
            .join("")}
        </div>
      </div>

      <!-- Add / Edit Print / Album Product -->
      <div class="card ${editProd ? "card-featured" : ""}">
        <div style="display:flex;justify-content:space-between;align-items:center">
          <div class="eyebrow">Print, Frames &amp; Albums Store</div>
          ${editProd ? `<button type="button" class="btn btn-ghost btn-sm" data-admin-cancel-edit-prod>Cancel Edit</button>` : ""}
        </div>
        <h3 style="font-family:var(--font-serif);font-size:1.7rem;margin:6px 0 16px">
          ${editProd ? `Edit Product: ${escapeHtml(editProd.title)}` : "Add Print / Album Item"}
        </h3>
        <form id="admin-add-product-form" class="form-grid">
          <input type="hidden" name="editId" value="${escapeHtml(editProd?.id || "")}" />
          <input type="hidden" name="existingImageUrl" value="${escapeHtml(editProd?.imageUrl || "./assets/portfolio-album.jpg")}" />
          <div class="form-group full">
            <label class="form-label">Product Name *</label>
            <input type="text" name="title" class="form-input" value="${escapeHtml(editProd?.title || "")}" placeholder="e.g. Mini Parent Photo Album" required />
          </div>
          <div class="form-group">
            <label class="form-label">Category</label>
            <select name="category" class="form-select">
              ${["Albums", "Frames", "Prints"]
                .map((c) => `<option ${editProd?.category === c ? "selected" : ""}>${c}</option>`)
                .join("")}
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">Price (LKR) *</label>
            <input type="number" name="priceLkr" class="form-input" value="${escapeHtml(editProd?.priceLkr ?? "")}" placeholder="18500" required />
          </div>
          <div class="form-group full">
            <label class="form-label">Size / Spec *</label>
            <input type="text" name="size" class="form-input" value="${escapeHtml(editProd?.size || "")}" placeholder="8×12 in • 30 Pages • Matte Finish" required />
          </div>
          <div class="form-group full">
            <label class="form-label">Description</label>
            <textarea name="description" class="form-textarea" placeholder="Describe paper, frame or leather finish...">${escapeHtml(editProd?.description || "")}</textarea>
          </div>
          <div class="form-group full">
            <label class="form-label">Product Photo (Optional Upload)</label>
            <input type="file" name="productImage" accept="image/*" class="form-input" />
          </div>
          <div class="form-group full">
            <button type="submit" class="btn btn-gold">${editProd ? "Update Product & Price Live" : "Add to Print Store"}</button>
          </div>
        </form>

        <div style="margin-top:24px;display:flex;flex-direction:column;gap:10px">
          ${state.products
            .map(
              (pr) => `
            <div style="display:flex;justify-content:space-between;align-items:center;gap:10px;padding:12px;background:var(--field-bg);border:1px solid ${editProd?.id === pr.id ? "var(--gold)" : "var(--border-subtle)"};border-radius:14px">
              <div>
                <div style="font-weight:600">${escapeHtml(pr.title)}</div>
                <div class="small muted">${escapeHtml(pr.category)} • <span class="gold-text">${formatLkr(pr.priceLkr)}</span></div>
              </div>
              <div style="display:flex;gap:6px">
                <button type="button" class="btn btn-outline btn-sm" data-admin-edit-prod="${escapeHtml(pr.id)}">Edit</button>
                <button type="button" class="btn btn-danger btn-sm" data-admin-delete-prod="${escapeHtml(pr.id)}">Delete</button>
              </div>
            </div>
          `
            )
            .join("")}
        </div>
      </div>
    </div>
  `;
}

function renderAdminSettingsTab(state) {
  const s = state.settings || {};
  return `
    <div class="grid-2" style="align-items:start">
      <!-- Studio & Bank Settings -->
      <div class="card">
        <div class="eyebrow">Live Studio Settings</div>
        <h3 style="font-family:var(--font-serif);font-size:1.7rem;margin:6px 0 16px">Bank Details, Advance % &amp; Tagline</h3>
        <form id="admin-settings-form" class="form-grid">
          <div class="form-group full">
            <label class="form-label">Hero Tagline *</label>
            <input type="text" name="tagline" class="form-input" value="${escapeHtml(s.tagline || STUDIO_CONFIG.tagline)}" required />
          </div>
          <div class="form-group">
            <label class="form-label">Phone / WhatsApp Display</label>
            <input type="text" name="phoneDisplay" class="form-input" value="${escapeHtml(s.phoneDisplay || STUDIO_CONFIG.phoneDisplay)}" />
          </div>
          <div class="form-group">
            <label class="form-label">Advance Payment (%)</label>
            <input type="number" name="advancePercentage" min="5" max="100" class="form-input" value="${escapeHtml(s.advancePercentage ?? 30)}" required />
          </div>
          <div class="form-group full">
            <label class="form-label">Bank Name *</label>
            <input type="text" name="bankName" class="form-input" value="${escapeHtml(s.bankName || "")}" required />
          </div>
          <div class="form-group full">
            <label class="form-label">Account Holder Name *</label>
            <input type="text" name="accountName" class="form-input" value="${escapeHtml(s.accountName || "")}" required />
          </div>
          <div class="form-group">
            <label class="form-label">Bank Account Number *</label>
            <input type="text" name="accountNumber" class="form-input" value="${escapeHtml(s.accountNumber || "")}" required />
          </div>
          <div class="form-group">
            <label class="form-label">Branch</label>
            <input type="text" name="branch" class="form-input" value="${escapeHtml(s.branch || "")}" />
          </div>
          <div class="form-group full">
            <button type="submit" class="btn btn-gold">Save Studio Settings Live</button>
          </div>
        </form>
      </div>

      <!-- Portfolio Showcase Manager -->
      <div class="card">
        <div class="eyebrow">Public Portfolio Showcase</div>
        <h3 style="font-family:var(--font-serif);font-size:1.7rem;margin:6px 0 16px">Add / Manage Portfolio Photos</h3>
        <form id="admin-add-portfolio-form" class="form-grid">
          <div class="form-group full">
            <label class="form-label">Photo Title *</label>
            <input type="text" name="title" class="form-input" placeholder="e.g. Sunset Couple Portrait" required />
          </div>
          <div class="form-group">
            <label class="form-label">Category</label>
            <select name="category" class="form-select">
              <option>Weddings</option>
              <option>Portraits</option>
              <option>Events</option>
              <option>Commercial</option>
            </select>
          </div>
          <div class="form-group">
            <label class="form-label">Location</label>
            <input type="text" name="location" class="form-input" placeholder="e.g. Kandy, Sri Lanka" />
          </div>
          <div class="form-group full">
            <label class="form-label">Upload Photo *</label>
            <input type="file" name="portfolioImage" accept="image/*" class="form-input" required />
          </div>
          <div class="form-group full">
            <button type="submit" class="btn btn-gold">Publish to Portfolio</button>
          </div>
        </form>

        <div style="margin-top:20px;display:flex;flex-direction:column;gap:10px">
          ${state.portfolio
            .map(
              (item) => `
            <div style="display:flex;justify-content:space-between;align-items:center;gap:10px;padding:10px;background:var(--field-bg);border:1px solid var(--border-subtle);border-radius:14px">
              <div style="display:flex;align-items:center;gap:12px">
                <img src="${escapeHtml(item.imageUrl)}" alt="${escapeHtml(item.title)}" style="width:48px;height:36px;object-fit:cover;border-radius:6px" />
                <div>
                  <div style="font-weight:600">${escapeHtml(item.title)}</div>
                  <div class="small muted">${escapeHtml(item.category)} • ${escapeHtml(item.location || "Sri Lanka")}</div>
                </div>
              </div>
              <button type="button" class="btn btn-danger btn-sm" data-admin-delete-portfolio="${escapeHtml(item.id)}">Remove</button>
            </div>
          `
            )
            .join("")}
        </div>
      </div>
    </div>
  `;
}

function renderAdminGalleriesTab(state) {
  return `
    <div class="grid-2" style="align-items:start">
      <div class="card">
        <div class="eyebrow">Deliver Shoot Photos</div>
        <h3 style="font-family:var(--font-serif);font-size:1.7rem;margin:6px 0 16px">Create Private Client Gallery</h3>
        <form id="admin-add-gallery-form" class="form-grid">
          <div class="form-group full">
            <label class="form-label">Gallery / Event Title *</label>
            <input type="text" name="title" class="form-input" placeholder="e.g. Nimal & Dilini Wedding Gallery" required />
          </div>
          <div class="form-group">
            <label class="form-label">Client Google Email *</label>
            <input type="email" name="clientEmail" class="form-input" placeholder="client@gmail.com" required />
          </div>
          <div class="form-group">
            <label class="form-label">Access PIN *</label>
            <input type="text" name="accessCode" class="form-input" placeholder="e.g. ND2026" required />
          </div>
          <div class="form-group">
            <label class="form-label">Event Date</label>
            <input type="date" name="eventDate" class="form-input" required />
          </div>
          <div class="form-group">
            <label class="form-label">Full-Res Downloads</label>
            <select name="downloadUnlocked" class="form-select">
              <option value="false">Locked (Proofing / Selection Only)</option>
              <option value="true">Unlocked (Allow Download)</option>
            </select>
          </div>
          <div class="form-group full">
            <label class="form-label">Upload Shoot Photos (Multiple JPG/PNG)</label>
            <input type="file" name="galleryPhotos" accept="image/*" multiple class="form-input" />
            <span class="small muted">Leave empty to include sample studio placeholders for testing.</span>
          </div>
          <div class="form-group full">
            <button type="submit" class="btn btn-gold">Publish Private Gallery</button>
          </div>
        </form>
      </div>

      <div style="display:flex;flex-direction:column;gap:16px">
        ${state.privateGalleries
          .map(
            (g) => `
          <div class="card">
            <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:10px">
              <div>
                <div class="eyebrow">PIN: ${escapeHtml(g.accessCode)} • ${escapeHtml(g.eventDate)}</div>
                <h4 style="font-family:var(--font-serif);font-size:1.5rem;margin-top:4px">${escapeHtml(g.title)}</h4>
                <div class="small muted">Client: ${escapeHtml(g.clientEmail)}</div>
              </div>
              <button
                class="btn ${g.downloadUnlocked ? "btn-success" : "btn-outline"} btn-sm"
                data-admin-toggle-download="${escapeHtml(g.id)}"
              >
                ${g.downloadUnlocked ? "✓ Downloads Open" : "Unlock Downloads"}
              </button>
            </div>
            <div style="margin-top:14px;padding-top:12px;border-top:1px solid var(--border-subtle)" class="small">
              <div><strong>Total Photos:</strong> ${(g.photos || []).length}</div>
              <div>
                <strong>Client Album Selections:</strong>
                <span class="gold-text">${(g.selectedPhotoIds || []).length} photo(s) hearted</span>
              </div>
              ${
                (g.selectedPhotoIds || []).length > 0
                  ? `<div class="muted" style="margin-top:4px">Selected: ${(g.photos || [])
                      .filter((p) => (g.selectedPhotoIds || []).includes(p.id))
                      .map((p) => escapeHtml(p.title))
                      .join(", ")}</div>`
                  : ""
              }
            </div>
          </div>
        `
          )
          .join("")}
      </div>
    </div>
  `;
}
