import {
  CLOUDINARY_CONFIG,
  FIREBASE_CONFIG,
  IS_FIREBASE_CONFIGURED,
  STUDIO_CONFIG
} from "./firebase-config.js";

const STORAGE_KEY = "ap_fine_art_studio_db_v1";
const DEMO_USER_KEY = "ap_fine_art_demo_user_v1";

function getFutureDate(daysAhead) {
  const d = new Date();
  d.setDate(d.getDate() + daysAhead);
  const y = d.getFullYear();
  const m = String(d.getMonth() + 1).padStart(2, "0");
  const day = String(d.getDate()).padStart(2, "0");
  return `${y}-${m}-${day}`;
}

export function createSeedData() {
  return {
    settings: {
      tagline: STUDIO_CONFIG.tagline,
      phoneDisplay: STUDIO_CONFIG.phoneDisplay,
      whatsappNumber: STUDIO_CONFIG.whatsappNumber,
      bankName: STUDIO_CONFIG.bankDetails.bankName,
      accountName: STUDIO_CONFIG.bankDetails.accountName,
      accountNumber: STUDIO_CONFIG.bankDetails.accountNumber,
      branch: STUDIO_CONFIG.bankDetails.branch,
      advancePercentage: STUDIO_CONFIG.bankDetails.advancePercentage
    },
    packages: [
      {
        id: "pkg-wedding-royal",
        title: "Royal Fine-Art Wedding",
        category: "Weddings",
        priceLkr: 185000,
        duration: "Full Day (12 Hours)",
        description:
          "Signature fine-art wedding coverage with two photographers, editorial couple session, and luxury flush-mount heirloom album.",
        features: [
          "Full-day coverage (Poruwa, Ceremony & Reception)",
          "500+ color-graded fine-art digital photographs",
          "12x18 Flush-Mount Luxury Leather Album (60 pages)",
          "Private online client proofing & download gallery",
          "2 Framed 16x24 Fine-Art Wall Prints"
        ],
        featured: true
      },
      {
        id: "pkg-wedding-intimate",
        title: "Intimate Homecoming / Engagement",
        category: "Weddings",
        priceLkr: 95000,
        duration: "6 Hours",
        description:
          "Warm, candid storytelling tailored for engagements, register signings, and intimate homecoming celebrations.",
        features: [
          "6 hours documentary & editorial coverage",
          "250+ edited high-resolution photographs",
          "10x15 Signature Fine-Art Album (40 pages)",
          "Private client gallery with album photo selection"
        ],
        featured: false
      },
      {
        id: "pkg-event-celebration",
        title: "Anniversary & Birthday Story",
        category: "Events",
        priceLkr: 55000,
        duration: "4 Hours",
        description:
          "Timeless golden-hour & evening event coverage capturing genuine emotion, decor details, and family portraits.",
        features: [
          "4 hours candid & portrait coverage",
          "150+ edited photographs delivered in 7 days",
          "Private online gallery for family downloads",
          "Highlights reel ready for social media"
        ],
        featured: false
      },
      {
        id: "pkg-portrait-studio",
        title: "Low-Key Fine Art Portrait",
        category: "Portraits",
        priceLkr: 35000,
        duration: "2 Hours",
        description:
          "Sculpted studio or outdoor golden-hour fine-art portrait session for individuals, couples, or maternity.",
        features: [
          "2-hour guided editorial portrait session",
          "30 master-retouched fine-art photographs",
          "2 Museum-grade 12x18 archival prints",
          "Online selection gallery"
        ],
        featured: false
      },
      {
        id: "pkg-commercial-brand",
        title: "Commercial & Brand Editorial",
        category: "Commercial",
        priceLkr: 75000,
        duration: "Half Day (5 Hours)",
        description:
          "High-contrast luxury product, hospitality, and architectural imagery crafted to elevate Sri Lankan brands.",
        features: [
          "Creative lighting & art direction",
          "45 commercial-licensed high-res images",
          "Web & print-ready color profiles",
          "72-hour express turnaround"
        ],
        featured: false
      }
    ],
    products: [
      {
        id: "prod-album-heirloom",
        title: "Heirloom Flush-Mount Photo Album",
        category: "Albums",
        size: "12×18 in • 60 Pages • Matte Linen & Gold Foil",
        priceLkr: 42000,
        description:
          "Handcrafted lay-flat archival wedding & event album with thick museum pages and bespoke gold embossing.",
        imageUrl: "./assets/portfolio-album.jpg",
        inStock: true
      },
      {
        id: "prod-frame-gallery",
        title: "Brushed Gold & Matte Black Gallery Frame",
        category: "Frames",
        size: "16×24 in • Anti-Glare Museum Glass",
        priceLkr: 16500,
        description:
          "Gallery-grade fine-art print mounted on acid-free cotton rag inside a sleek dark wood & brushed gold frame.",
        imageUrl: "./assets/portfolio-wedding.jpg",
        inStock: true
      },
      {
        id: "prod-prints-box",
        title: "Fine Art Cotton Print Keepsake Box",
        category: "Prints",
        size: "25 Prints (6×8 in) • Black Linen Box",
        priceLkr: 12500,
        description:
          "Twenty-five velvety 310gsm Hahnemuhle-style matte cotton prints presented in a magnetic black keepsake box.",
        imageUrl: "./assets/portfolio-portrait.jpg",
        inStock: true
      },
      {
        id: "prod-frame-trio",
        title: "Trio Tabletop Portrait Frames",
        category: "Frames",
        size: "Set of 3 • 8×10 in • Matte Obsidian",
        priceLkr: 14000,
        description:
          "Minimalist dark obsidian frames curated for anniversaries, family portraits, and executive desks.",
        imageUrl: "./assets/hero-camera.jpg",
        inStock: true
      }
    ],
    portfolio: [
      {
        id: "port-1",
        title: "A Timeless Twilight Vow",
        category: "Weddings",
        location: "Colombo Heritage Courtyard",
        imageUrl: "./assets/portfolio-wedding.jpg",
        createdAt: Date.now() - 86400000 * 6
      },
      {
        id: "port-2",
        title: "Chiaroscuro — A Study in Light",
        category: "Portraits",
        location: "A&P Studio, Sri Lanka",
        imageUrl: "./assets/portfolio-portrait.jpg",
        createdAt: Date.now() - 86400000 * 4
      },
      {
        id: "port-3",
        title: "Framing Timeless Stories",
        category: "Commercial",
        location: "Signature Craft Series",
        imageUrl: "./assets/portfolio-album.jpg",
        createdAt: Date.now() - 86400000 * 2
      },
      {
        id: "port-4",
        title: "Obsidian & Gold Editorial",
        category: "Events",
        location: "Galle Fort Evening Gala",
        imageUrl: "./assets/hero-camera.jpg",
        createdAt: Date.now() - 86400000 * 1
      }
    ],
    blockedDates: [
      {
        date: getFutureDate(5),
        reason: "Studio Maintenance / Editing Day",
        blockedBy: STUDIO_CONFIG.email
      },
      {
        date: getFutureDate(12),
        reason: "Reserved Outstation Wedding",
        blockedBy: STUDIO_CONFIG.email
      }
    ],
    bookings: [
      {
        id: "BK-2026-101",
        userId: "demo-client-1",
        clientName: "Kavindu & Nethmi Perera",
        clientEmail: "client@demo.lk",
        clientPhone: "+94 77 456 7890",
        packageId: "pkg-wedding-royal",
        packageTitle: "Royal Fine-Art Wedding",
        category: "Weddings",
        eventDate: getFutureDate(9),
        eventVenue: "Shangri-La Colombo",
        notes: "Poruwa starts at 9:15 AM, golden-hour couple shoot at 5:30 PM.",
        totalAmountLkr: 185000,
        advanceAmountLkr: 55500,
        paymentMethod: "Bank Transfer",
        paymentRef: "COM-8849201",
        slipImageUrl: "./assets/portfolio-album.jpg",
        paymentStatus: "Slip Uploaded",
        status: "Pending",
        createdAt: Date.now() - 3600000 * 12
      }
    ],
    printOrders: [
      {
        id: "PR-2026-201",
        userId: "demo-client-1",
        clientName: "Kavindu & Nethmi Perera",
        clientEmail: "client@demo.lk",
        clientPhone: "+94 77 456 7890",
        deliveryAddress: "42 Park Road, Colombo 05",
        items: [
          {
            productId: "prod-album-heirloom",
            title: "Heirloom Flush-Mount Photo Album",
            size: "12×18 in • 60 Pages",
            qty: 1,
            priceLkr: 42000
          }
        ],
        totalAmountLkr: 42000,
        paymentMethod: "Bank Transfer",
        paymentRef: "COM-901122",
        slipImageUrl: "./assets/portfolio-album.jpg",
        paymentStatus: "Verified",
        status: "Printing",
        createdAt: Date.now() - 86400000
      }
    ],
    privateGalleries: [
      {
        id: "gal-anniversary-2026",
        title: "A Timeless Celebration — Anniversary Album",
        eventDate: getFutureDate(-14),
        clientEmail: "client@demo.lk",
        accessCode: "AP2026",
        downloadUnlocked: true,
        photos: [
          {
            id: "ph-1",
            title: "Golden Hour Couple Walk",
            url: "./assets/portfolio-wedding.jpg"
          },
          {
            id: "ph-2",
            title: "Studio Chiaroscuro Portrait",
            url: "./assets/portfolio-portrait.jpg"
          },
          {
            id: "ph-3",
            title: "Heirloom Album Detail",
            url: "./assets/portfolio-album.jpg"
          },
          {
            id: "ph-4",
            title: "Evening Ambient Moment",
            url: "./assets/hero-camera.jpg"
          }
        ],
        selectedPhotoIds: ["ph-1", "ph-2"],
        createdAt: Date.now() - 86400000 * 5
      }
    ]
  };
}

class StudioDataService {
  constructor() {
    this.mode = IS_FIREBASE_CONFIGURED ? "firebase" : "demo";
    this.listeners = new Set();
    this.user = null;
    this.state = createSeedData();
    this.fb = null;
  }

  subscribe(fn) {
    this.listeners.add(fn);
    fn({ state: this.state, user: this.user, mode: this.mode });
    return () => this.listeners.delete(fn);
  }

  emit() {
    for (const fn of this.listeners) {
      fn({ state: this.state, user: this.user, mode: this.mode });
    }
  }

  isAdmin(user = this.user) {
    if (!user || !user.email) return false;
    return (
      user.isAdmin === true ||
      STUDIO_CONFIG.adminEmails
        .map((e) => e.toLowerCase())
        .includes(user.email.toLowerCase())
    );
  }

  async init() {
    if (this.mode === "firebase") {
      await this.initFirebase();
    } else {
      this.initDemo();
    }
  }

  initDemo() {
    try {
      const saved = localStorage.getItem(STORAGE_KEY);
      if (saved) {
        const parsed = JSON.parse(saved);
        const defaults = createSeedData();
        this.state = {
          ...defaults,
          ...parsed,
          settings: { ...defaults.settings, ...(parsed.settings || {}) }
        };
      } else {
        this.state = createSeedData();
        this.saveDemoState();
      }
      const savedUser = localStorage.getItem(DEMO_USER_KEY);
      if (savedUser) {
        this.user = JSON.parse(savedUser);
      }
    } catch {
      this.state = createSeedData();
    }
    // Sync across open browser tabs in real time even in Demo Mode!
    window.addEventListener("storage", (ev) => {
      if (ev.key === STORAGE_KEY && ev.newValue) {
        this.state = JSON.parse(ev.newValue);
        this.emit();
      }
    });
    this.emit();
  }

  saveDemoState() {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(this.state));
    } catch (err) {
      console.warn("LocalStorage quota warning:", err);
    }
    this.emit();
  }

  async initFirebase() {
    const [appMod, authMod, fsMod] = await Promise.all([
      import("https://www.gstatic.com/firebasejs/10.14.1/firebase-app.js"),
      import("https://www.gstatic.com/firebasejs/10.14.1/firebase-auth.js"),
      import("https://www.gstatic.com/firebasejs/10.14.1/firebase-firestore.js")
    ]);

    const app = appMod.initializeApp(FIREBASE_CONFIG);
    const auth = authMod.getAuth(app);
    const db = fsMod.getFirestore(app);

    this.fb = { app, auth, db, authMod, fsMod };

    authMod.onAuthStateChanged(auth, (fbUser) => {
      if (fbUser) {
        this.user = {
          uid: fbUser.uid,
          displayName: fbUser.displayName || "Client",
          email: fbUser.email || "",
          photoURL: fbUser.photoURL || "",
          isAdmin: STUDIO_CONFIG.adminEmails
            .map((e) => e.toLowerCase())
            .includes((fbUser.email || "").toLowerCase())
        };
      } else {
        this.user = null;
      }
      this.emit();
    });

    const collections = [
      "packages",
      "products",
      "portfolio",
      "blockedDates",
      "bookings",
      "printOrders",
      "privateGalleries"
    ];

    // Real-time Firestore listeners (instantly syncs Website <-> Kotlin Android App!)
    collections.forEach((colName) => {
      const colRef = fsMod.collection(db, colName);
      fsMod.onSnapshot(
        colRef,
        (snap) => {
          const items = snap.docs.map((d) => ({ id: d.id, ...d.data() }));
          if (items.length > 0 || ["bookings", "printOrders", "blockedDates", "privateGalleries"].includes(colName)) {
            this.state[colName] = items;
            this.emit();
          }
        },
        (err) => console.warn(`Firestore listener (${colName}):`, err.message)
      );
    });

    // Live Studio Settings listener (bank details, advance %, tagline)
    fsMod.onSnapshot(
      fsMod.doc(db, "settings", "studio"),
      (snap) => {
        if (snap.exists()) {
          this.state.settings = { ...this.state.settings, ...snap.data() };
          this.emit();
        }
      },
      (err) => console.warn("Firestore listener (settings):", err.message)
    );
  }

  // -------------------- AUTH (Google Sign-In) --------------------
  async signInWithGoogle(demoRole = "client") {
    if (this.mode === "firebase") {
      const provider = new this.fb.authMod.GoogleAuthProvider();
      const result = await this.fb.authMod.signInWithPopup(this.fb.auth, provider);
      return result.user;
    }

    // Demo Mode Google Sign-In Simulation
    if (demoRole === "admin") {
      this.user = {
        uid: "admin-ap-studio",
        displayName: "A&P Photographer (Admin)",
        email: STUDIO_CONFIG.email,
        photoURL: "",
        isAdmin: true
      };
    } else {
      this.user = {
        uid: "demo-client-1",
        displayName: "Kavindu Perera",
        email: "client@demo.lk",
        photoURL: "",
        isAdmin: false
      };
    }
    localStorage.setItem(DEMO_USER_KEY, JSON.stringify(this.user));
    this.emit();
    return this.user;
  }

  async signOut() {
    if (this.mode === "firebase") {
      await this.fb.authMod.signOut(this.fb.auth);
    } else {
      this.user = null;
      localStorage.removeItem(DEMO_USER_KEY);
      this.emit();
    }
  }

  // -------------------- FILE UPLOAD (100% Free No-Card: Cloudinary OR Compressed Firestore) --------------------
  async uploadImage(file, folder = "slips") {
    if (!file) return "";

    // Option 1: Free Cloudinary Unsigned Upload (25GB Free, No Credit Card)
    if (CLOUDINARY_CONFIG.cloudName && CLOUDINARY_CONFIG.uploadPreset) {
      const formData = new FormData();
      formData.append("file", file);
      formData.append("upload_preset", CLOUDINARY_CONFIG.uploadPreset);
      formData.append("folder", `ap-fine-art/${folder}`);
      const res = await fetch(
        `https://api.cloudinary.com/v1_1/${CLOUDINARY_CONFIG.cloudName}/image/upload`,
        { method: "POST", body: formData }
      );
      if (res.ok) {
        const data = await res.json();
        return data.secure_url;
      }
    }

    // Option 2: 100% Free Spark-Plan Fallback (Compressed JPEG saved directly in Firestore!)
    return await compressImageToDataUrl(file, folder === "slips" ? 800 : 1000, 0.7);
  }

  // -------------------- BOOKINGS --------------------
  async createBooking(booking) {
    const id = `BK-${new Date().getFullYear()}-${Math.floor(1000 + Math.random() * 9000)}`;
    const record = {
      ...booking,
      id,
      userId: this.user?.uid || "guest",
      createdAt: Date.now()
    };

    if (this.mode === "firebase") {
      const ref = this.fb.fsMod.doc(this.fb.db, "bookings", id);
      await this.fb.fsMod.setDoc(ref, record);
    } else {
      this.state.bookings.unshift(record);
      this.saveDemoState();
    }
    return record;
  }

  async updateBooking(id, patch) {
    if (this.mode === "firebase") {
      const ref = this.fb.fsMod.doc(this.fb.db, "bookings", id);
      await this.fb.fsMod.updateDoc(ref, patch);
    } else {
      this.state.bookings = this.state.bookings.map((b) =>
        b.id === id ? { ...b, ...patch } : b
      );
      this.saveDemoState();
    }
  }

  // -------------------- PRINT / ALBUM ORDERS --------------------
  async createPrintOrder(order) {
    const id = `PR-${new Date().getFullYear()}-${Math.floor(1000 + Math.random() * 9000)}`;
    const record = {
      ...order,
      id,
      userId: this.user?.uid || "guest",
      createdAt: Date.now()
    };

    if (this.mode === "firebase") {
      const ref = this.fb.fsMod.doc(this.fb.db, "printOrders", id);
      await this.fb.fsMod.setDoc(ref, record);
    } else {
      this.state.printOrders.unshift(record);
      this.saveDemoState();
    }
    return record;
  }

  async updatePrintOrder(id, patch) {
    if (this.mode === "firebase") {
      const ref = this.fb.fsMod.doc(this.fb.db, "printOrders", id);
      await this.fb.fsMod.updateDoc(ref, patch);
    } else {
      this.state.printOrders = this.state.printOrders.map((o) =>
        o.id === id ? { ...o, ...patch } : o
      );
      this.saveDemoState();
    }
  }

  // -------------------- CALENDAR AVAILABILITY --------------------
  async toggleBlockedDate(dateStr, reason = "Blocked by Photographer") {
    const exists = this.state.blockedDates.some((d) => d.date === dateStr);
    if (this.mode === "firebase") {
      const ref = this.fb.fsMod.doc(this.fb.db, "blockedDates", dateStr);
      if (exists) {
        await this.fb.fsMod.deleteDoc(ref);
      } else {
        await this.fb.fsMod.setDoc(ref, {
          date: dateStr,
          reason,
          blockedBy: this.user?.email || STUDIO_CONFIG.email
        });
      }
    } else {
      if (exists) {
        this.state.blockedDates = this.state.blockedDates.filter((d) => d.date !== dateStr);
      } else {
        this.state.blockedDates.push({
          date: dateStr,
          reason,
          blockedBy: this.user?.email || STUDIO_CONFIG.email
        });
      }
      this.saveDemoState();
    }
  }

  // -------------------- PACKAGES & PRINT PRODUCTS (ADMIN) --------------------
  async savePackage(pkg) {
    const id = pkg.id || `pkg-${Date.now()}`;
    const record = { ...pkg, id };
    if (this.mode === "firebase") {
      await this.fb.fsMod.setDoc(this.fb.fsMod.doc(this.fb.db, "packages", id), record);
    } else {
      const idx = this.state.packages.findIndex((p) => p.id === id);
      if (idx >= 0) this.state.packages[idx] = record;
      else this.state.packages.push(record);
      this.saveDemoState();
    }
  }

  async deletePackage(id) {
    if (this.mode === "firebase") {
      await this.fb.fsMod.deleteDoc(this.fb.fsMod.doc(this.fb.db, "packages", id));
    } else {
      this.state.packages = this.state.packages.filter((p) => p.id !== id);
      this.saveDemoState();
    }
  }

  async saveProduct(prod) {
    const id = prod.id || `prod-${Date.now()}`;
    const record = { ...prod, id };
    if (this.mode === "firebase") {
      await this.fb.fsMod.setDoc(this.fb.fsMod.doc(this.fb.db, "products", id), record);
    } else {
      const idx = this.state.products.findIndex((p) => p.id === id);
      if (idx >= 0) this.state.products[idx] = record;
      else this.state.products.push(record);
      this.saveDemoState();
    }
  }

  async deleteProduct(id) {
    if (this.mode === "firebase") {
      await this.fb.fsMod.deleteDoc(this.fb.fsMod.doc(this.fb.db, "products", id));
    } else {
      this.state.products = this.state.products.filter((p) => p.id !== id);
      this.saveDemoState();
    }
  }

  // -------------------- PORTFOLIO & STUDIO SETTINGS (ADMIN) --------------------
  async savePortfolioItem(item) {
    const id = item.id || `port-${Date.now()}`;
    const record = { ...item, id, createdAt: item.createdAt || Date.now() };
    if (this.mode === "firebase") {
      await this.fb.fsMod.setDoc(this.fb.fsMod.doc(this.fb.db, "portfolio", id), record);
    } else {
      const idx = this.state.portfolio.findIndex((p) => p.id === id);
      if (idx >= 0) this.state.portfolio[idx] = record;
      else this.state.portfolio.unshift(record);
      this.saveDemoState();
    }
  }

  async deletePortfolioItem(id) {
    if (this.mode === "firebase") {
      await this.fb.fsMod.deleteDoc(this.fb.fsMod.doc(this.fb.db, "portfolio", id));
    } else {
      this.state.portfolio = this.state.portfolio.filter((p) => p.id !== id);
      this.saveDemoState();
    }
  }

  async saveSettings(settingsPatch) {
    const merged = { ...this.state.settings, ...settingsPatch };
    if (this.mode === "firebase") {
      await this.fb.fsMod.setDoc(this.fb.fsMod.doc(this.fb.db, "settings", "studio"), merged);
    } else {
      this.state.settings = merged;
      this.saveDemoState();
    }
  }

  // -------------------- PRIVATE CLIENT GALLERIES --------------------
  async createGallery(gallery) {
    const id = `gal-${Date.now()}`;
    const record = {
      ...gallery,
      id,
      selectedPhotoIds: [],
      createdAt: Date.now()
    };
    if (this.mode === "firebase") {
      await this.fb.fsMod.setDoc(this.fb.fsMod.doc(this.fb.db, "privateGalleries", id), record);
    } else {
      this.state.privateGalleries.unshift(record);
      this.saveDemoState();
    }
  }

  async toggleGalleryPhotoSelection(galleryId, photoId) {
    const gallery = this.state.privateGalleries.find((g) => g.id === galleryId);
    if (!gallery) return;
    const current = new Set(gallery.selectedPhotoIds || []);
    if (current.has(photoId)) current.delete(photoId);
    else current.add(photoId);
    const updated = Array.from(current);

    if (this.mode === "firebase") {
      await this.fb.fsMod.updateDoc(
        this.fb.fsMod.doc(this.fb.db, "privateGalleries", galleryId),
        { selectedPhotoIds: updated }
      );
    } else {
      this.state.privateGalleries = this.state.privateGalleries.map((g) =>
        g.id === galleryId ? { ...g, selectedPhotoIds: updated } : g
      );
      this.saveDemoState();
    }
  }

  async updateGallery(galleryId, patch) {
    if (this.mode === "firebase") {
      await this.fb.fsMod.updateDoc(
        this.fb.fsMod.doc(this.fb.db, "privateGalleries", galleryId),
        patch
      );
    } else {
      this.state.privateGalleries = this.state.privateGalleries.map((g) =>
        g.id === galleryId ? { ...g, ...patch } : g
      );
      this.saveDemoState();
    }
  }

  async seedFirebaseInitialData() {
    if (this.mode !== "firebase") return;
    const seed = createSeedData();
    await this.fb.fsMod.setDoc(this.fb.fsMod.doc(this.fb.db, "settings", "studio"), seed.settings);
    for (const pkg of seed.packages) {
      await this.fb.fsMod.setDoc(this.fb.fsMod.doc(this.fb.db, "packages", pkg.id), pkg);
    }
    for (const prod of seed.products) {
      await this.fb.fsMod.setDoc(this.fb.fsMod.doc(this.fb.db, "products", prod.id), prod);
    }
    for (const item of seed.portfolio) {
      await this.fb.fsMod.setDoc(this.fb.fsMod.doc(this.fb.db, "portfolio", item.id), item);
    }
  }

  resetDemoData() {
    if (this.mode !== "demo") return;
    this.state = createSeedData();
    this.saveDemoState();
  }
}

function compressImageToDataUrl(file, maxWidth = 900, quality = 0.75) {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = (e) => {
      const img = new Image();
      img.onload = () => {
        const scale = Math.min(1, maxWidth / img.width);
        const canvas = document.createElement("canvas");
        canvas.width = img.width * scale;
        canvas.height = img.height * scale;
        const ctx = canvas.getContext("2d");
        ctx.drawImage(img, 0, 0, canvas.width, canvas.height);
        resolve(canvas.toDataURL("image/jpeg", quality));
      };
      img.onerror = () => resolve(e.target.result);
      img.src = e.target.result;
    };
    reader.onerror = reject;
    reader.readAsDataURL(file);
  });
}

export const dataService = new StudioDataService();
export function formatLkr(amount) {
  return `LKR ${Number(amount || 0).toLocaleString("en-LK")}`;
}
