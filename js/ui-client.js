import { STUDIO_CONFIG } from "./firebase-config.js";
import { formatLkr } from "./data-service.js";

export function escapeHtml(str = "") {
  return String(str)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;")
    .replace(/'/g, "&#39;");
}

export function statusBadge(status) {
  const s = (status || "").toLowerCase();
  if (["confirmed", "verified", "advance verified", "paid in full", "completed", "delivered"].includes(s)) {
    return `<span class="badge badge-success">${escapeHtml(status)}</span>`;
  }
  if (["pending", "slip uploaded", "unpaid"].includes(s)) {
    return `<span class="badge badge-warning">${escapeHtml(status)}</span>`;
  }
  if (["editing", "printing", "dispatched"].includes(s)) {
    return `<span class="badge badge-info">${escapeHtml(status)}</span>`;
  }
  if (["cancelled", "rejected"].includes(s)) {
    return `<span class="badge badge-danger">${escapeHtml(status)}</span>`;
  }
  return `<span class="badge badge-gold">${escapeHtml(status)}</span>`;
}

export function renderCalendarWidget({
  year,
  month,
  bookings,
  blockedDates,
  selectedDate,
  isAdminMode = false
}) {
  const monthName = new Date(year, month, 1).toLocaleString("en-US", {
    month: "long",
    year: "numeric"
  });
  const firstDayOfWeek = new Date(year, month, 1).getDay();
  const daysInMonth = new Date(year, month + 1, 0).getDate();
  const today = new Date();
  today.setHours(0, 0, 0, 0);

  const bookedSet = new Set(
    bookings
      .filter((b) => b.status !== "Cancelled")
      .map((b) => b.eventDate)
  );
  const blockedMap = new Map(blockedDates.map((d) => [d.date, d.reason]));

  let cells = "";
  for (let i = 0; i < firstDayOfWeek; i++) {
    cells += `<div class="cal-day-empty"></div>`;
  }

  for (let day = 1; day <= daysInMonth; day++) {
    const dateStr = `${year}-${String(month + 1).padStart(2, "0")}-${String(day).padStart(2, "0")}`;
    const cellDate = new Date(year, month, day);
    const isPast = cellDate < today;
    const isBooked = bookedSet.has(dateStr);
    const isBlocked = blockedMap.has(dateStr);
    const isSelected = selectedDate === dateStr;

    let cls = "cal-day";
    let disabled = "";
    let title = "Available";
    let dotColor = "var(--success)";

    if (isSelected) {
      cls += " selected";
      title = "Selected date";
      dotColor = "#08080a";
    } else if (isBooked) {
      cls += " booked";
      title = "Already booked";
      dotColor = "var(--danger)";
      if (!isAdminMode) disabled = "disabled";
    } else if (isBlocked) {
      cls += " blocked";
      title = `Blocked: ${blockedMap.get(dateStr) || "Unavailable"}`;
      dotColor = "var(--text-muted)";
      if (!isAdminMode) disabled = "disabled";
    } else if (isPast) {
      cls += " past";
      title = "Past date";
      dotColor = "transparent";
      disabled = "disabled";
    }

    const actionAttr = isAdminMode
      ? `data-admin-toggle-date="${dateStr}"`
      : `data-select-date="${dateStr}"`;

    cells += `
      <button type="button" class="${cls}" ${actionAttr} ${disabled} title="${escapeHtml(title)}">
        <span>${day}</span>
        <span class="cal-dot" style="background:${dotColor}"></span>
      </button>
    `;
  }

  return `
    <div class="calendar-shell">
      <div class="calendar-header">
        <div>
          <div class="eyebrow">${isAdminMode ? "Tap any date to Block / Unblock" : "Live Availability Calendar"}</div>
          <div class="calendar-month">${monthName}</div>
        </div>
        <div style="display:flex;gap:8px">
          <button type="button" class="btn btn-ghost btn-sm" data-cal-shift="-1">← Prev</button>
          <button type="button" class="btn btn-ghost btn-sm" data-cal-shift="1">Next →</button>
        </div>
      </div>
      <div class="calendar-weekdays">
        <div>Sun</div><div>Mon</div><div>Tue</div><div>Wed</div><div>Thu</div><div>Fri</div><div>Sat</div>
      </div>
      <div class="calendar-days">${cells}</div>
      <div class="calendar-legend">
        <span class="legend-item"><span class="legend-swatch" style="background:var(--success)"></span> Available</span>
        <span class="legend-item"><span class="legend-swatch" style="background:var(--gold)"></span> Selected</span>
        <span class="legend-item"><span class="legend-swatch" style="background:var(--danger)"></span> Booked</span>
        <span class="legend-item"><span class="legend-swatch" style="background:#64748b"></span> Blocked by Studio</span>
      </div>
    </div>
  `;
}

export function renderHomeView(state, ui) {
  const settings = state.settings || STUDIO_CONFIG.bankDetails;
  const tagline = settings.tagline || STUDIO_CONFIG.tagline;
  const categories = ["All", "Weddings", "Portraits", "Events", "Commercial"];
  const filteredPortfolio =
    ui.portfolioFilter === "All"
      ? state.portfolio
      : state.portfolio.filter((p) => p.category === ui.portfolioFilter);

  return `
    <!-- Hero -->
    <section class="hero">
      <div class="hero-bg">
        <img src="./assets/hero-camera.jpg" alt="A&P Fine Art Photography Studio" />
      </div>
      <div class="container hero-content">
        <div class="hero-brand-row">
          <div class="hero-logo-img">
            <img src="./assets/logo.jpg?v=2" alt="A&P Fine Art Photography Official Logo" />
          </div>
          <div>
            <div class="hero-monogram" style="margin-bottom:4px">A&amp;P Fine Art Photography</div>
            <div class="small muted">Sri Lanka • Weddings | Portraits | Events | Commercial</div>
          </div>
        </div>
        <h1 class="hero-title">${escapeHtml(tagline).replace("Timeless Stories", "<em>Timeless Stories</em>")}</h1>
        <p class="hero-lead">
          Luxury editorial photography crafted in Sri Lanka. Explore real-time shoot
          availability, reserve bespoke wedding &amp; portrait packages, order museum-grade
          albums, and select photos directly from your private gallery.
        </p>
        <div class="hero-cta-row">
          <button class="btn btn-gold" data-nav="booking">Book Your Shoot</button>
          <button class="btn btn-outline" data-nav="prints">Order Prints &amp; Albums</button>
          <button class="btn btn-ghost" data-nav="gallery">Client Gallery</button>
        </div>
        <div class="hero-strip">
          <span>Weddings</span>
          <span>Portraits</span>
          <span>Events</span>
          <span>Commercial</span>
        </div>
      </div>
    </section>

    <!-- Portfolio Showcase -->
    <section class="page-section">
      <div class="container">
        <div class="section-header">
          <div>
            <div class="eyebrow">Selected Works</div>
            <h2 class="section-title">Framing Timeless Stories</h2>
            <p class="section-subtitle">
              Dramatic fine-art contrast meets warm, unscripted Sri Lankan storytelling.
            </p>
          </div>
          <div class="filter-bar">
            ${categories
              .map(
                (cat) => `
              <button
                class="filter-pill ${ui.portfolioFilter === cat ? "active" : ""}"
                data-portfolio-filter="${cat}"
              >${cat}</button>`
              )
              .join("")}
          </div>
        </div>

        <div class="grid-2">
          ${filteredPortfolio
            .map(
              (item) => `
            <article class="portfolio-card" data-lightbox-img="${escapeHtml(item.imageUrl)}" data-lightbox-title="${escapeHtml(item.title)}">
              <img src="${escapeHtml(item.imageUrl)}" alt="${escapeHtml(item.title)}" loading="lazy" />
              <div class="portfolio-overlay">
                <span class="portfolio-cat">${escapeHtml(item.category)} • ${escapeHtml(item.location || "Sri Lanka")}</span>
                <h3 class="portfolio-title">${escapeHtml(item.title)}</h3>
              </div>
            </article>
          `
            )
            .join("")}
        </div>
      </div>
    </section>

    <!-- Featured Packages Preview -->
    <section class="page-section">
      <div class="container">
        <div class="section-header">
          <div>
            <div class="eyebrow">Signature Collections</div>
            <h2 class="section-title">Photography Packages</h2>
            <p class="section-subtitle">
              Transparent LKR collections with live date booking and easy advance bank transfer verification.
            </p>
          </div>
          <button class="btn btn-outline" data-nav="booking">View Calendar &amp; All Packages →</button>
        </div>

        <div class="grid-3">
          ${state.packages
            .slice(0, 3)
            .map(
              (pkg) => `
            <div class="card package-card ${pkg.featured ? "card-featured" : ""}">
              <div>
                <div style="display:flex;justify-content:space-between;align-items:center;gap:8px">
                  <span class="badge badge-gold">${escapeHtml(pkg.category)}</span>
                  <span class="small muted">${escapeHtml(pkg.duration)}</span>
                </div>
                <h3 style="font-family:var(--font-serif);font-size:1.7rem;margin-top:12px">${escapeHtml(pkg.title)}</h3>
                <div class="package-price">${formatLkr(pkg.priceLkr)}</div>
                <p class="small muted">${escapeHtml(pkg.description)}</p>
                <ul class="feature-list">
                  ${(pkg.features || []).map((f) => `<li>${escapeHtml(f)}</li>`).join("")}
                </ul>
              </div>
              <button class="btn ${pkg.featured ? "btn-gold" : "btn-outline"}" data-choose-package="${escapeHtml(pkg.id)}">
                Book This Collection
              </button>
            </div>
          `
            )
            .join("")}
        </div>
      </div>
    </section>

    <!-- Ecosystem Banner: Web + Native Android App -->
    <section class="page-section" style="border-bottom:none">
      <div class="container">
        <div class="card card-featured" style="display:flex;flex-wrap:wrap;justify-content:space-between;align-items:center;gap:24px;padding:34px">
          <div style="max-width:640px">
            <div class="eyebrow">Synced Web + Native Kotlin Android App</div>
            <h2 class="section-title" style="font-size:2.2rem">Book on Web, Track Live on Android</h2>
            <p class="muted" style="margin-top:8px">
              Sign in with your Google Account on our Website or Native Android App. Your
              shoot bookings, bank slip approvals, print orders, and private album
              selections sync instantaneously in real time.
            </p>
          </div>
          <div style="display:flex;flex-wrap:wrap;gap:12px">
            <button class="btn btn-gold" data-nav="booking">Check Free Dates</button>
            <a
              href="https://wa.me/${STUDIO_CONFIG.whatsappNumber}?text=${encodeURIComponent("Hello A&P Fine Art Photography! I would like to inquire about a shoot.")}"
              target="_blank"
              rel="noopener"
              class="btn btn-whatsapp"
            >WhatsApp Studio</a>
          </div>
        </div>
      </div>
    </section>
  `;
}

export function renderBookingView(state, user, ui) {
  const settings = state.settings || STUDIO_CONFIG.bankDetails;
  const advPct = Number(settings.advancePercentage ?? STUDIO_CONFIG.bankDetails.advancePercentage);
  const selectedPkg =
    state.packages.find((p) => p.id === ui.selectedPackageId) || state.packages[0];
  const advanceAmt = selectedPkg
    ? Math.round((selectedPkg.priceLkr * advPct) / 100)
    : 0;

  return `
    <section class="page-section" style="border-bottom:none">
      <div class="container">
        <div class="section-header">
          <div>
            <div class="eyebrow">Reserve Your Date</div>
            <h2 class="section-title">Packages &amp; Live Shoot Booking</h2>
            <p class="section-subtitle">
              Pick an available date on the calendar, choose your package, and upload your
              advance bank transfer slip (or choose online payment) for instant booking review.
            </p>
          </div>
        </div>

        <!-- Package Selector Cards -->
        <div class="grid-3" style="margin-bottom:36px">
          ${state.packages
            .map((pkg) => {
              const isSelected = selectedPkg && pkg.id === selectedPkg.id;
              return `
              <div class="card package-card ${isSelected ? "card-featured" : ""}">
                <div>
                  <div style="display:flex;justify-content:space-between;align-items:center">
                    <span class="badge badge-gold">${escapeHtml(pkg.category)}</span>
                    <span class="small muted">${escapeHtml(pkg.duration)}</span>
                  </div>
                  <h3 style="font-family:var(--font-serif);font-size:1.55rem;margin-top:10px">${escapeHtml(pkg.title)}</h3>
                  <div class="package-price" style="font-size:1.85rem">${formatLkr(pkg.priceLkr)}</div>
                  <ul class="feature-list">
                    ${(pkg.features || []).slice(0, 4).map((f) => `<li>${escapeHtml(f)}</li>`).join("")}
                  </ul>
                </div>
                <button
                  type="button"
                  class="btn ${isSelected ? "btn-gold" : "btn-outline"} btn-sm"
                  data-choose-package="${escapeHtml(pkg.id)}"
                >
                  ${isSelected ? "✓ Selected Package" : "Select Package"}
                </button>
              </div>
            `;
            })
            .join("")}
        </div>

        <!-- Calendar + Booking Form -->
        <div class="grid-2" style="align-items:start">
          <div>
            ${renderCalendarWidget({
              year: ui.calYear,
              month: ui.calMonth,
              bookings: state.bookings,
              blockedDates: state.blockedDates,
              selectedDate: ui.selectedDate,
              isAdminMode: false
            })}

            <div class="bank-box" style="margin-top:20px">
              <div class="eyebrow" style="margin-bottom:8px">Bank Transfer Details (Sri Lanka)</div>
              <div class="small" style="display:grid;gap:6px">
                <div><strong>Bank:</strong> ${escapeHtml(settings.bankName || STUDIO_CONFIG.bankDetails.bankName)}</div>
                <div><strong>Account Name:</strong> ${escapeHtml(settings.accountName || STUDIO_CONFIG.bankDetails.accountName)}</div>
                <div><strong>Account No:</strong> <span class="gold-text">${escapeHtml(settings.accountNumber || STUDIO_CONFIG.bankDetails.accountNumber)}</span></div>
                <div><strong>Branch:</strong> ${escapeHtml(settings.branch || STUDIO_CONFIG.bankDetails.branch)}</div>
                <div class="muted" style="margin-top:4px">
                  Recommended Advance (${advPct}%):
                  <strong class="gold-text">${formatLkr(advanceAmt)}</strong>
                </div>
              </div>
            </div>
          </div>

          <form id="booking-form" class="card">
            <div class="eyebrow">Booking &amp; Advance Confirmation</div>
            <h3 style="font-family:var(--font-serif);font-size:1.9rem;margin:6px 0 18px">
              Complete Your Reservation
            </h3>

            ${
              !user
                ? `<div class="bank-box" style="margin-bottom:16px">
                     <p class="small">Sign in with <strong>Google</strong> to sync this booking with your Android App &amp; track verification in real time.</p>
                     <button type="button" class="btn btn-gold btn-sm" style="margin-top:10px" data-open-auth>Sign in with Google</button>
                   </div>`
                : ""
            }

            <div class="form-grid">
              <div class="form-group full">
                <label class="form-label">Selected Package</label>
                <select name="packageId" class="form-select" id="booking-pkg-select" required>
                  ${state.packages
                    .map(
                      (p) =>
                        `<option value="${escapeHtml(p.id)}" ${selectedPkg && p.id === selectedPkg.id ? "selected" : ""}>${escapeHtml(p.title)} — ${formatLkr(p.priceLkr)}</option>`
                    )
                    .join("")}
                </select>
              </div>

              <div class="form-group">
                <label class="form-label">Selected Event Date *</label>
                <input
                  type="text"
                  name="eventDate"
                  class="form-input"
                  value="${escapeHtml(ui.selectedDate || "")}"
                  placeholder="Click a free date on calendar"
                  readonly
                  required
                />
              </div>

              <div class="form-group">
                <label class="form-label">Your Full Name *</label>
                <input
                  type="text"
                  name="clientName"
                  class="form-input"
                  value="${escapeHtml(user?.displayName || "")}"
                  placeholder="e.g. Kavindu Perera"
                  required
                />
              </div>

              <div class="form-group">
                <label class="form-label">Email Address *</label>
                <input
                  type="email"
                  name="clientEmail"
                  class="form-input"
                  value="${escapeHtml(user?.email || "")}"
                  placeholder="you@gmail.com"
                  required
                />
              </div>

              <div class="form-group">
                <label class="form-label">WhatsApp / Phone *</label>
                <input
                  type="tel"
                  name="clientPhone"
                  class="form-input"
                  placeholder="+94 7X XXX XXXX"
                  required
                />
              </div>

              <div class="form-group full">
                <label class="form-label">Event Venue / Location *</label>
                <input
                  type="text"
                  name="eventVenue"
                  class="form-input"
                  placeholder="Hotel, Church, Hall or Outdoor Location"
                  required
                />
              </div>

              <div class="form-group">
                <label class="form-label">Payment Method</label>
                <select name="paymentMethod" class="form-select">
                  <option value="Bank Transfer">Bank Transfer (Upload Slip)</option>
                  <option value="Online Payment">Online Payment (PayHere / Card)</option>
                  <option value="Pay Later">Reserve First &amp; Upload Slip Later</option>
                </select>
              </div>

              <div class="form-group">
                <label class="form-label">Transfer Reference No. (Optional)</label>
                <input
                  type="text"
                  name="paymentRef"
                  class="form-input"
                  placeholder="e.g. COM-123456"
                />
              </div>

              <div class="form-group full">
                <label class="form-label">Upload Bank Transfer Slip (JPG / PNG)</label>
                <input
                  type="file"
                  name="slipFile"
                  id="booking-slip-file"
                  accept="image/*"
                  class="form-input"
                />
                <img id="booking-slip-preview" class="slip-preview hidden" alt="Bank Slip Preview" />
              </div>

              <div class="form-group full">
                <label class="form-label">Event Notes / Schedule</label>
                <textarea
                  name="notes"
                  class="form-textarea"
                  placeholder="Poruwa time, special requests, outdoor shoot ideas..."
                ></textarea>
              </div>
            </div>

            <div style="margin-top:20px;display:flex;justify-content:space-between;align-items:center;flex-wrap:wrap;gap:14px">
              <div>
                <div class="small muted">Total Package</div>
                <div class="gold-text" style="font-size:1.35rem;font-weight:700">
                  ${selectedPkg ? formatLkr(selectedPkg.priceLkr) : "LKR 0"}
                </div>
              </div>
              <button type="submit" class="btn btn-gold">Confirm Shoot Booking</button>
            </div>
          </form>
        </div>
      </div>
    </section>
  `;
}

export function renderPrintsView(state, ui) {
  const cats = ["All", "Albums", "Frames", "Prints"];
  const items =
    ui.printFilter === "All"
      ? state.products
      : state.products.filter((p) => p.category === ui.printFilter);

  const cartCount = ui.cart.reduce((sum, i) => sum + i.qty, 0);
  const cartTotal = ui.cart.reduce((sum, i) => sum + i.priceLkr * i.qty, 0);

  return `
    <section class="page-section" style="border-bottom:none">
      <div class="container">
        <div class="section-header">
          <div>
            <div class="eyebrow">Museum-Grade Craftsmanship</div>
            <h2 class="section-title">Prints, Frames &amp; Photo Albums</h2>
            <p class="section-subtitle">
              Order bespoke flush-mount leather albums, brushed gold gallery frames, and
              archival cotton prints delivered across Sri Lanka.
            </p>
          </div>
          <div class="filter-bar">
            ${cats
              .map(
                (cat) => `
              <button
                class="filter-pill ${ui.printFilter === cat ? "active" : ""}"
                data-print-filter="${cat}"
              >${cat}</button>`
              )
              .join("")}
          </div>
        </div>

        ${
          cartCount > 0
            ? `
          <div class="cart-drawer-bar">
            <div>
              <span class="badge badge-gold">${cartCount} item${cartCount > 1 ? "s" : ""} in your Print Order</span>
              <div style="font-family:var(--font-serif);font-size:1.65rem;margin-top:4px">
                Total: <span class="gold-text">${formatLkr(cartTotal)}</span>
              </div>
              <div class="small muted" style="margin-top:4px">
                ${ui.cart.map((c) => `${escapeHtml(c.title)} × ${c.qty}`).join(" • ")}
              </div>
            </div>
            <div style="display:flex;gap:10px;flex-wrap:wrap">
              <button class="btn btn-ghost btn-sm" data-clear-cart>Clear Cart</button>
              <button class="btn btn-gold" data-open-print-checkout>Place Print Order →</button>
            </div>
          </div>
        `
            : ""
        }

        <div class="grid-3">
          ${items
            .map(
              (prod) => `
            <div class="card package-card">
              <div>
                <div class="product-thumb">
                  <img src="${escapeHtml(prod.imageUrl || "./assets/portfolio-album.jpg")}" alt="${escapeHtml(prod.title)}" />
                </div>
                <div style="display:flex;justify-content:space-between;align-items:center">
                  <span class="badge badge-gold">${escapeHtml(prod.category)}</span>
                  <span class="small muted">${prod.inStock !== false ? "In Stock" : "Made to Order"}</span>
                </div>
                <h3 style="font-family:var(--font-serif);font-size:1.55rem;margin-top:10px">${escapeHtml(prod.title)}</h3>
                <div class="small muted" style="margin-top:2px">${escapeHtml(prod.size)}</div>
                <div class="package-price" style="font-size:1.75rem">${formatLkr(prod.priceLkr)}</div>
                <p class="small muted">${escapeHtml(prod.description)}</p>
              </div>
              <button class="btn btn-outline" data-add-cart="${escapeHtml(prod.id)}">
                + Add to Order
              </button>
            </div>
          `
            )
            .join("")}
        </div>
      </div>
    </section>
  `;
}

export function renderGalleryView(state, user, ui) {
  // Match galleries either by entered Access Code OR logged-in client email (or all if Admin)
  const unlockedGalleries = state.privateGalleries.filter((g) => {
    const codeMatch =
      ui.galleryCodeInput &&
      g.accessCode.toUpperCase() === ui.galleryCodeInput.trim().toUpperCase();
    const emailMatch =
      user?.email && g.clientEmail.toLowerCase() === user.email.toLowerCase();
    return codeMatch || emailMatch || (user && user.isAdmin);
  });

  const activeGallery =
    unlockedGalleries.find((g) => g.id === ui.activeGalleryId) || unlockedGalleries[0];

  return `
    <section class="page-section" style="border-bottom:none">
      <div class="container">
        <div class="section-header">
          <div>
            <div class="eyebrow">Private Client Proofing</div>
            <h2 class="section-title">Your Private Photo Gallery</h2>
            <p class="section-subtitle">
              Preview your shoot photographs, heart your favorites for album design &amp;
              retouching, and download full-resolution files once approved.
            </p>
          </div>
        </div>

        <form id="gallery-code-form" class="card" style="margin-bottom:28px;display:flex;flex-wrap:wrap;gap:14px;align-items:flex-end">
          <div class="form-group" style="flex:1;min-width:220px">
            <label class="form-label">Gallery Access PIN (Demo PIN: AP2026)</label>
            <input
              type="text"
              name="accessCode"
              class="form-input"
              value="${escapeHtml(ui.galleryCodeInput || "")}"
              placeholder="Enter Access Code (e.g. AP2026)"
            />
          </div>
          <button type="submit" class="btn btn-gold">Unlock Gallery</button>
          ${
            !user
              ? `<button type="button" class="btn btn-outline" data-open-auth>Sign in with Google</button>`
              : ""
          }
        </form>

        ${
          !activeGallery
            ? `
          <div class="card" style="text-align:center;padding:48px 24px">
            <h3 style="font-family:var(--font-serif);font-size:1.9rem">Enter Your Private Gallery Code</h3>
            <p class="muted" style="max-width:460px;margin:10px auto 18px">
              Sign in with the Google account you used to book, or type your private event
              PIN (try <strong>AP2026</strong> in Demo Mode) to view and select photos.
            </p>
            <button type="button" class="btn btn-outline btn-sm" data-try-demo-pin="AP2026">
              Try Sample Gallery (PIN: AP2026)
            </button>
          </div>
        `
            : `
          ${
            unlockedGalleries.length > 1
              ? `<div class="filter-bar" style="margin-bottom:20px">
                  ${unlockedGalleries
                    .map(
                      (g) => `
                    <button class="filter-pill ${g.id === activeGallery.id ? "active" : ""}" data-select-gallery="${escapeHtml(g.id)}">
                      ${escapeHtml(g.title)}
                    </button>`
                    )
                    .join("")}
                </div>`
              : ""
          }

          <div class="cart-drawer-bar">
            <div>
              <div class="eyebrow">Event Date: ${escapeHtml(activeGallery.eventDate)} • PIN: ${escapeHtml(activeGallery.accessCode)}</div>
              <h3 style="font-family:var(--font-serif);font-size:1.85rem;margin-top:4px">${escapeHtml(activeGallery.title)}</h3>
              <p class="small muted">
                Selected for Album: <strong class="gold-text">${(activeGallery.selectedPhotoIds || []).length} / ${(activeGallery.photos || []).length} photos</strong>
                (Selections sync live to A&amp;P Photographer Admin!)
              </p>
            </div>
            <div>
              ${
                activeGallery.downloadUnlocked
                  ? `<span class="badge badge-success">✓ Full-Res Downloads Unlocked</span>`
                  : `<span class="badge badge-warning">Proofing Mode (Downloads Locked Until Balance Paid)</span>`
              }
            </div>
          </div>

          <div class="grid-3">
            ${(activeGallery.photos || [])
              .map((ph) => {
                const isSelected = (activeGallery.selectedPhotoIds || []).includes(ph.id);
                return `
                <div class="gallery-photo-card ${isSelected ? "selected" : ""}">
                  <img
                    src="${escapeHtml(ph.url)}"
                    alt="${escapeHtml(ph.title)}"
                    style="cursor:pointer"
                    data-lightbox-img="${escapeHtml(ph.url)}"
                    data-lightbox-title="${escapeHtml(ph.title)}"
                  />
                  <div class="gallery-photo-bar">
                    <span class="small" style="font-weight:500">${escapeHtml(ph.title)}</span>
                    <div style="display:flex;gap:8px;align-items:center">
                      <button
                        type="button"
                        class="heart-btn ${isSelected ? "active" : ""}"
                        data-toggle-photo="${escapeHtml(activeGallery.id)}::${escapeHtml(ph.id)}"
                      >
                        ${isSelected ? "♥ Selected" : "♡ Select"}
                      </button>
                      ${
                        activeGallery.downloadUnlocked
                          ? `<a href="${escapeHtml(ph.url)}" download="${escapeHtml(ph.title)}.jpg" class="btn btn-ghost btn-sm" title="Download">↓</a>`
                          : ""
                      }
                    </div>
                  </div>
                </div>
              `;
              })
              .join("")}
          </div>
        `
        }
      </div>
    </section>
  `;
}

export function renderOrdersView(state, user) {
  const myBookings = user
    ? state.bookings.filter(
        (b) =>
          user.isAdmin ||
          b.userId === user.uid ||
          (b.clientEmail || "").toLowerCase() === (user.email || "").toLowerCase()
      )
    : state.bookings;

  const myPrints = user
    ? state.printOrders.filter(
        (o) =>
          user.isAdmin ||
          o.userId === user.uid ||
          (o.clientEmail || "").toLowerCase() === (user.email || "").toLowerCase()
      )
    : state.printOrders;

  return `
    <section class="page-section" style="border-bottom:none">
      <div class="container">
        <div class="section-header">
          <div>
            <div class="eyebrow">Real-Time Status Tracker</div>
            <h2 class="section-title">My Shoot Bookings &amp; Print Orders</h2>
            <p class="section-subtitle">
              Track advance slip verification, shoot editing progress, and album printing updates in real time.
            </p>
          </div>
          ${
            !user
              ? `<button class="btn btn-gold" data-open-auth>Sign in with Google to Filter Your Orders</button>`
              : ""
          }
        </div>

        <h3 style="font-family:var(--font-serif);font-size:1.8rem;margin-bottom:16px">Shoot Bookings (${myBookings.length})</h3>
        ${
          myBookings.length === 0
            ? `<div class="card muted" style="margin-bottom:32px">No shoot bookings yet. <button class="btn btn-gold btn-sm" style="margin-left:12px" data-nav="booking">Book a Shoot</button></div>`
            : `
          <div class="grid-2" style="margin-bottom:38px">
            ${myBookings
              .map(
                (b) => `
              <div class="card">
                <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:10px">
                  <div>
                    <div class="small muted">${escapeHtml(b.id)} • ${escapeHtml(b.category)}</div>
                    <h4 style="font-family:var(--font-serif);font-size:1.55rem;margin-top:2px">${escapeHtml(b.packageTitle)}</h4>
                  </div>
                  ${statusBadge(b.status)}
                </div>

                <div class="small" style="display:grid;gap:6px;margin:14px 0;color:var(--text-secondary)">
                  <div><strong>Event Date:</strong> <span class="gold-text">${escapeHtml(b.eventDate)}</span></div>
                  <div><strong>Venue:</strong> ${escapeHtml(b.eventVenue)}</div>
                  <div><strong>Total:</strong> ${formatLkr(b.totalAmountLkr)} • <strong>Advance:</strong> ${formatLkr(b.advanceAmountLkr)}</div>
                  <div><strong>Payment:</strong> ${escapeHtml(b.paymentMethod)} ${statusBadge(b.paymentStatus)}</div>
                  ${b.paymentRef ? `<div><strong>Ref:</strong> ${escapeHtml(b.paymentRef)}</div>` : ""}
                </div>

                <div style="display:flex;flex-wrap:wrap;gap:8px;margin-top:12px">
                  ${
                    b.slipImageUrl
                      ? `<button class="btn btn-ghost btn-sm" data-lightbox-img="${escapeHtml(b.slipImageUrl)}" data-lightbox-title="Bank Slip — ${escapeHtml(b.id)}">View Slip</button>`
                      : ""
                  }
                  <button class="btn btn-outline btn-sm" data-upload-slip-booking="${escapeHtml(b.id)}">
                    ${b.slipImageUrl ? "Update Bank Slip" : "Upload Bank Slip"}
                  </button>
                  <a
                    href="https://wa.me/${STUDIO_CONFIG.whatsappNumber}?text=${encodeURIComponent(`Hi A&P Fine Art Photography! Regarding my booking ${b.id} (${b.packageTitle} on ${b.eventDate}).`)}"
                    target="_blank"
                    rel="noopener"
                    class="btn btn-whatsapp btn-sm"
                  >WhatsApp Studio</a>
                </div>
              </div>
            `
              )
              .join("")}
          </div>
        `
        }

        <h3 style="font-family:var(--font-serif);font-size:1.8rem;margin-bottom:16px">Prints, Frames &amp; Album Orders (${myPrints.length})</h3>
        ${
          myPrints.length === 0
            ? `<div class="card muted">No print or album orders yet. <button class="btn btn-outline btn-sm" style="margin-left:12px" data-nav="prints">Browse Print Store</button></div>`
            : `
          <div class="grid-2">
            ${myPrints
              .map(
                (o) => `
              <div class="card">
                <div style="display:flex;justify-content:space-between;align-items:flex-start;gap:10px">
                  <div>
                    <div class="small muted">${escapeHtml(o.id)}</div>
                    <h4 style="font-family:var(--font-serif);font-size:1.45rem;margin-top:2px">${formatLkr(o.totalAmountLkr)}</h4>
                  </div>
                  ${statusBadge(o.status)}
                </div>
                <ul class="feature-list" style="margin:10px 0">
                  ${(o.items || []).map((it) => `<li>${escapeHtml(it.title)} × ${it.qty} (${formatLkr(it.priceLkr * it.qty)})</li>`).join("")}
                </ul>
                <div class="small muted" style="display:grid;gap:5px">
                  <div><strong>Delivery:</strong> ${escapeHtml(o.deliveryAddress)}</div>
                  <div><strong>Payment:</strong> ${escapeHtml(o.paymentMethod)} ${statusBadge(o.paymentStatus)}</div>
                </div>
              </div>
            `
              )
              .join("")}
          </div>
        `
        }
      </div>
    </section>
  `;
}
