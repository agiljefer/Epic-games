const mockGames = [
  {
    id: 1,
    title: "Cyber Arena: Neon Wars",
    genre: "action",
    platform: "pc",
    price: 59.99,
    discount: 20,
    image:
      "https://images.pexels.com/photos/9072305/pexels-photo-9072305.jpeg?auto=compress&cs=tinysrgb&w=1200",
  },
  {
    id: 2,
    title: "Legends of Aetheria",
    genre: "rpg",
    platform: "playstation",
    price: 79.99,
    discount: 0,
    image:
      "https://images.pexels.com/photos/4523045/pexels-photo-4523045.jpeg?auto=compress&cs=tinysrgb&w=1200",
  },
  {
    id: 3,
    title: "Ultimate Street Soccer",
    genre: "sports",
    platform: "xbox",
    price: 49.99,
    discount: 30,
    image:
      "https://images.pexels.com/photos/114296/pexels-photo-114296.jpeg?auto=compress&cs=tinysrgb&w=1200",
  },
  {
    id: 4,
    title: "Galactic Strategy Online",
    genre: "strategy",
    platform: "pc",
    price: 39.99,
    discount: 0,
    image:
      "https://images.pexels.com/photos/9071736/pexels-photo-9071736.jpeg?auto=compress&cs=tinysrgb&w=1200",
  },
  {
    id: 5,
    title: "Mystic Quest: Lost Realms",
    genre: "rpg",
    platform: "pc",
    price: 69.99,
    discount: 15,
    image:
      "https://images.pexels.com/photos/9071734/pexels-photo-9071734.jpeg?auto=compress&cs=tinysrgb&w=1200",
  },
  {
    id: 6,
    title: "Turbo Drift Racing",
    genre: "sports",
    platform: "playstation",
    price: 29.99,
    discount: 0,
    image:
      "https://images.pexels.com/photos/919734/pexels-photo-919734.jpeg?auto=compress&cs=tinysrgb&w=1200",
  },
];

const basket = [];

function formatPrice(value) {
  return `₼${value.toFixed(2)}`;
}

function renderGames() {
  const grid = document.getElementById("game-grid");
  const search = document
    .getElementById("search-input")
    .value.toLowerCase()
    .trim();
  const genre = document.getElementById("genre-filter").value;
  const platform = document.getElementById("platform-filter").value;
  const maxPrice = Number(
    document.getElementById("price-filter").value || 9999
  );

  grid.innerHTML = "";

  mockGames
    .filter((game) => {
      const matchSearch =
        !search || game.title.toLowerCase().includes(search);
      const matchGenre = !genre || game.genre === genre;
      const matchPlatform = !platform || game.platform === platform;
      const matchPrice = game.price <= maxPrice;
      return matchSearch && matchGenre && matchPlatform && matchPrice;
    })
    .forEach((game) => {
      const card = document.createElement("article");
      card.className = "game-card";
      card.innerHTML = `
        <div class="game-card-image" style="background-image:url('${game.image}')"></div>
        <div class="game-card-body">
          <h3 class="game-card-title">${game.title}</h3>
          <div class="game-card-meta">
            <span>${game.genre.toUpperCase()}</span>
            <span>${game.platform.toUpperCase()}</span>
          </div>
          <div class="game-card-footer">
            <div>
              <div class="price">${formatPrice(
                game.price * (1 - game.discount / 100)
              )}</div>
              ${
                game.discount > 0
                  ? `<div class="badge-sale">-${game.discount}%</div>`
                  : ""
              }
            </div>
            <button class="btn btn-outline btn-sm" data-add-to-basket="${
              game.id
            }">Səbətə əlavə et</button>
          </div>
        </div>
      `;
      grid.appendChild(card);
    });
}

function updatePriceLabel() {
  const slider = document.getElementById("price-filter");
  const label = document.getElementById("price-value");
  label.textContent = `₼${slider.value}`;
}

function setupFilters() {
  document
    .getElementById("search-input")
    .addEventListener("input", renderGames);

  document
    .getElementById("genre-filter")
    .addEventListener("change", renderGames);

  document
    .getElementById("platform-filter")
    .addEventListener("change", renderGames);

  document
    .getElementById("price-filter")
    .addEventListener("input", () => {
      updatePriceLabel();
      renderGames();
    });

  document
    .getElementById("reset-filters")
    .addEventListener("click", () => {
      document.getElementById("search-input").value = "";
      document.getElementById("genre-filter").value = "";
      document.getElementById("platform-filter").value = "";
      document.getElementById("price-filter").value = 120;
      updatePriceLabel();
      renderGames();
    });
}

function openModal(contentHtml) {
  const overlay = document.getElementById("global-modal");
  const body = document.getElementById("modal-body");
  body.innerHTML = contentHtml;
  overlay.classList.add("visible");
}

function closeModal() {
  document.getElementById("global-modal").classList.remove("visible");
}

function renderBasketModal() {
  if (basket.length === 0) {
    openModal(`
      <h2 class="modal-title">Səbət boşdur</h2>
      <p class="form-note">Oyun kataloqundan ən azı bir oyun seçin.</p>
    `);
    return;
  }

  const total = basket.reduce(
    (sum, item) => sum + item.price * item.quantity,
    0
  );

  const itemsHtml = basket
    .map(
      (item) => `
      <div class="basket-item">
        <div>
          <strong>${item.title}</strong>
          <div>${formatPrice(item.price)} × ${item.quantity}</div>
        </div>
        <div>${formatPrice(item.price * item.quantity)}</div>
      </div>
    `
    )
    .join("");

  openModal(`
    <h2 class="modal-title">Səbət və ödəniş</h2>
    <div class="basket-items">${itemsHtml}</div>
    <div class="basket-total">
      <span>Ümumi məbləğ</span>
      <strong>${formatPrice(total)}</strong>
    </div>
    <button class="btn btn-primary full-width" id="btn-pay">
      Ödənişi simulyasiya et
    </button>
    <p class="form-note">
      Real ödəniş yoxdur, bu yalnız REST API və biznes qaydalarını test etmək
      üçün simulyasiyadır.
    </p>
  `);

  document.getElementById("btn-pay").addEventListener("click", () => {
    alert("Ödəniş uğurla simulyasiya edildi. Oyun hesabınıza əlavə olundu!");
    basket.length = 0;
    closeModal();
  });
}

function handleGameActions() {
  document.body.addEventListener("click", (event) => {
    const button = event.target.closest("[data-add-to-basket]");
    if (!button) {
      return;
    }

    const id = Number(button.getAttribute("data-add-to-basket"));
    const game = mockGames.find((g) => g.id === id);
    if (!game) {
      return;
    }

    const existing = basket.find((item) => item.id === id);
    if (existing) {
      existing.quantity += 1;
    } else {
      basket.push({
        id: game.id,
        title: game.title,
        price: game.price * (1 - game.discount / 100),
        quantity: 1,
      });
    }

    renderBasketModal();
  });
}

function renderAccountForms(initialTab = "login") {
  const container = document.getElementById("account-forms");
  if (!container) {
    return;
  }

  const forms = {
    login: `
      <form class="panel-form" id="form-login">
        <div class="field">
          <label>İstifadəçi adı və ya email</label>
          <input type="text" name="username" placeholder="player@example.com" required>
        </div>
        <div class="field">
          <label>Şifrə</label>
          <input type="password" name="password" required>
        </div>
        <button class="btn btn-primary full-width" type="submit">
          Giriş (REST API nümunəsi)
        </button>
        <p class="form-note">
          Real layihədə bu forma Spring Security və JWT tokenləri ilə `/api/auth/login`
          endpointinə sorğu göndərəcək.
        </p>
      </form>
    `,
    "register-player": `
      <form class="panel-form" id="form-register-player">
        <div class="field">
          <label>İstifadəçi adı</label>
          <input type="text" name="username" required>
        </div>
        <div class="field">
          <label>Email</label>
          <input type="text" name="email" required>
        </div>
        <div class="field">
          <label>Şifrə</label>
          <input type="password" name="password" required>
        </div>
        <button class="btn btn-primary full-width" type="submit">
          Player qeydiyyatı (simulyasiya)
        </button>
        <p class="form-note">
          Arxa planda `/api/auth/register/player` REST API çağırışı olacaq və istifadəçiyə
          avtomatik olaraq PLAYER rolu veriləcək.
        </p>
      </form>
    `,
    "register-developer": `
      <form class="panel-form" id="form-register-developer">
        <div class="field">
          <label>Studio / geliştirici adı</label>
          <input type="text" name="studioName" required>
        </div>
        <div class="field">
          <label>Əlaqə emaili</label>
          <input type="text" name="email" required>
        </div>
        <div class="field">
          <label>Şifrə</label>
          <input type="password" name="password" required>
        </div>
        <button class="btn btn-primary full-width" type="submit">
          Developer qeydiyyatı (simulyasiya)
        </button>
        <p class="form-note">
          Real sistemdə bu, PLATFORM_ADMIN tərəfindən yaradılan developer hesabına uyğun gələcək
          və istifadəçiyə avtomatik olaraq DEVELOPER rolu veriləcək.
        </p>
      </form>
    `,
  };

  container.innerHTML = forms[initialTab];
}

function setAccountTab(tabId) {
  const tab = document.querySelector(`.tabs.small-tabs .tab[data-tab="${tabId}"]`);
  if (!tab) {
    return;
  }
  document
    .querySelectorAll(".tabs.small-tabs .tab")
    .forEach((t) =>
      t.classList.toggle("active", t.getAttribute("data-tab") === tabId)
    );
  renderAccountForms(tabId);
}

function setupAccountTabs() {
  document.querySelectorAll(".tabs.small-tabs .tab[data-tab]").forEach((tab) => {
    tab.addEventListener("click", () => {
      setAccountTab(tab.getAttribute("data-tab"));
    });
  });

  const toggleBtn = document.getElementById("toggle-account-view");
  if (toggleBtn) {
    toggleBtn.addEventListener("click", () => {
      const activeTab = document.querySelector(".tabs.small-tabs .tab.active");
      const next =
        activeTab?.getAttribute("data-tab") === "login"
          ? "register-player"
          : "login";
      setAccountTab(next);
    });
  }
}

function setupCatalogTabs() {
  const catalogTabs = document.querySelectorAll("#catalog .tabs .tab[data-tab]");
  catalogTabs.forEach((tab) => {
    tab.addEventListener("click", () => {
      catalogTabs.forEach((t) => t.classList.remove("active"));
      tab.classList.add("active");
    });
  });
}

function setupModals() {
  const overlay = document.getElementById("global-modal");
  const closeBtn = document.getElementById("modal-close");
  closeBtn.addEventListener("click", closeModal);
  overlay.addEventListener("click", (event) => {
    if (event.target === overlay) {
      closeModal();
    }
  });
}

function setupDeveloperForm() {
  const form = document.getElementById("dev-add-game-form");
  if (!form) {
    return;
  }

  form.addEventListener("submit", (event) => {
    event.preventDefault();

    const title = document.getElementById("dev-game-name").value.trim();
    const price = Number(
      document.getElementById("dev-game-price").value || "0"
    );
    const genre = document.getElementById("dev-game-genre").value;
    const platform = document.getElementById("dev-game-platform").value;
    const description = document
      .getElementById("dev-game-description")
      .value.trim();

    if (!title || !description) {
      alert("Zəhmət olmasa bütün sahələri doldurun.");
      return;
    }

    const newGame = {
      id: mockGames.length + 1,
      title,
      genre,
      platform,
      price,
      discount: 0,
      image:
        "https://images.pexels.com/photos/9071734/pexels-photo-9071734.jpeg?auto=compress&cs=tinysrgb&w=1200",
    };

    mockGames.push(newGame);
    renderGames();

    openModal(`
      <h2 class="modal-title">Oyun əlavə edildi</h2>
      <p><strong>${title}</strong> adlı oyun kataloqa simulyasiya şəklində əlavə olundu.</p>
      <p class="form-note">
        Real back-end hissəsində bu məlumatlar `/api/developer/games` endpointinə göndəriləcək
        və yalnız həmin developer öz oyunlarını redaktə edə biləcək.
      </p>
    `);

    form.reset();
  });
}

function setupHeaderButtons() {
  const loginBtn = document.getElementById("btn-login-link");
  const signupBtn = document.getElementById("btn-signup-link");
  const stored = window.localStorage.getItem("epicUser");
  const user = stored ? JSON.parse(stored) : null;

  if (user && loginBtn && signupBtn) {
    loginBtn.textContent = user.username;
    signupBtn.textContent = "Çıxış";
    signupBtn.href = "#";

    signupBtn.addEventListener("click", (event) => {
      event.preventDefault();
      window.localStorage.removeItem("epicUser");
      window.location.reload();
    });
    return;
  }

  if (!user && loginBtn) {
    loginBtn.addEventListener("click", () => {
      setAccountTab("login");
      document.getElementById("account")?.scrollIntoView({ behavior: "smooth" });
    });
  }

  if (!user && signupBtn) {
    signupBtn.addEventListener("click", () => {
      setAccountTab("register-player");
      document.getElementById("account")?.scrollIntoView({ behavior: "smooth" });
    });
  }
}

document.addEventListener("DOMContentLoaded", () => {
  setupFilters();
  setupCatalogTabs();
  updatePriceLabel();
  renderGames();
  handleGameActions();
  renderAccountForms("login");
  setupAccountTabs();
  setupModals();
  setupDeveloperForm();
  setupHeaderButtons();
});

