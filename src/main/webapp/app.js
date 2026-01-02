// ====== elemen DOM utama ======
const grid      = document.getElementById("grid");
const pager     = document.getElementById("pager");
const elQ       = document.getElementById("q");
const elGenre   = document.getElementById("genre");
const elMin     = document.getElementById("minRating");
const elYearMin = document.getElementById("yearMin");
const elYearMax = document.getElementById("yearMax");
const elSortBy  = document.getElementById("sortBy");
const btnCari   = document.getElementById("btnCari");
const btnTop    = document.getElementById("btnTop");
const home      = document.getElementById("homeLink");
const btnReset  = document.getElementById("btnReset");
const elEmpty   = document.getElementById("empty");
const elYearNow = document.getElementById("yearNow");

// ====== state pagination ======
let currentResults = [];
let currentPage = 1;
const pageSize = 24;

// ====== helper API ======
function api(url) {
  return fetch(url).then(async r => {
    if (!r.ok) {
      let msg = "HTTP " + r.status;
      try { const t = await r.text(); if (t) msg += " - " + t; } catch(_) {}
      throw new Error(msg);
    }
    return r.json();
  });
}

// ====== normalisasi nilai sort dari dropdown ======
function normalizeSort(v) {
  const s = (v || "").toLowerCase().trim();
  switch (s) {
    case "rating_desc": return "rating_desc";
    case "rating_asc":  return "rating_asc";
    case "year_desc":   return "tahun_desc";
    case "year_asc":    return "tahun_asc";
    case "default":
    case "":            return "";
    default:            return "";
  }
}

// ====== state & render ======
function setResults(list) {
  currentResults = Array.isArray(list) ? list : [];
  currentPage = 1;
  renderPage();
}

function toggleEmptyState(showEmpty) {
  if (!elEmpty) return;
  if (showEmpty) {
    elEmpty.classList.remove("hidden");
    grid.classList.add("hidden");
  } else {
    elEmpty.classList.add("hidden");
    grid.classList.remove("hidden");
  }
}

function renderPage() {
  if (!currentResults.length) {
    grid.innerHTML = "";
    pager.innerHTML = "";
    toggleEmptyState(true);
    return;
  }

  toggleEmptyState(false);

  const total = currentResults.length;
  const pages = Math.max(1, Math.ceil(total / pageSize));
  currentPage = Math.min(Math.max(1, currentPage), pages);

  const start = (currentPage - 1) * pageSize;
  const end   = Math.min(start + pageSize, total);
  const slice = currentResults.slice(start, end);

  grid.innerHTML = "";

  slice.forEach(m => {
    const card = document.createElement("div");
    card.className = "card";

    const preferLocal = `posters/${m.id}.jpg`;
    const poster = (m.posterUrl && m.posterUrl.trim()) ? m.posterUrl : preferLocal;

    const descFull = (m.description ?? "Tidak ada deskripsi.").trim();

    card.innerHTML = `
      <!-- overlay menutupi 1 card penuh -->
      <div class="card-overlay" aria-hidden="true">
        <div class="card-overlay__inner">
          <h4 class="card-overlay__title">${m.title}</h4>
          <p class="card-overlay__text">${descFull}</p>
        </div>
      </div>

      <div class="media">
        <img class="poster" src="${poster}" alt="${m.title}">
      </div>

      <h3>${m.title}</h3>
      <p class="meta">${m.genre ?? ""} • ⭐ ${m.rating ?? "-"} • ${m.releaseYear ?? "-"}</p>

      <!-- preview sinopsis tetap tampil -->
      <p class="desc-preview">${descFull}</p>

      <div class="actions">
        <!-- ✅ selalu ada -->
        <button class="link more" type="button">Selengkapnya</button>
      </div>
    `;

    grid.appendChild(card);

    // fallback poster
    const img = card.querySelector(".poster");
    img.onerror = () => { img.onerror = null; img.src = "https://via.placeholder.com/400x600?text=Poster"; };

    const overlay = card.querySelector(".card-overlay");
    const more = card.querySelector(".more");

    const openOverlay = () => {
      card.classList.add("show-overlay");
      overlay.setAttribute("aria-hidden", "false");
      more.textContent = "Tutup";
    };

    const closeOverlay = () => {
      card.classList.remove("show-overlay");
      overlay.setAttribute("aria-hidden", "true");
      more.textContent = "Selengkapnya";
    };

    more.onclick = () => {
      const opened = card.classList.contains("show-overlay");
      opened ? closeOverlay() : openOverlay();
    };

    // klik area gelap overlay untuk tutup
    overlay.addEventListener("click", (e) => {
      if (e.target === overlay) closeOverlay();
    });
  });

  // pager
  pager.innerHTML = "";
  const makeBtn = (label, page, disabled = false, active = false) => {
    const b = document.createElement("button");
    b.className = "page-btn" + (active ? " active" : "");
    b.textContent = label;
    b.disabled = disabled;
    b.onclick = () => {
      currentPage = page;
      renderPage();
      window.scrollTo({ top: 0, behavior: "smooth" });
    };
    return b;
  };

  const pagesToShow = 7;
  pager.appendChild(makeBtn("« Prev", currentPage - 1, currentPage === 1));

  let startPage = Math.max(1, currentPage - Math.floor(pagesToShow / 2));
  let endPage   = Math.min(pages, startPage + pagesToShow - 1);
  startPage     = Math.max(1, endPage - pagesToShow + 1);

  for (let p = startPage; p <= endPage; p++) {
    pager.appendChild(makeBtn(String(p), p, false, p === currentPage));
  }

  pager.appendChild(makeBtn("Next »", currentPage + 1, currentPage === pages));
}

// ====== data loaders ======
async function loadTop() {
  grid.innerHTML = "Memuat...";
  pager.innerHTML = "";
  toggleEmptyState(false);
  try { setResults(await api("api/top")); }
  catch (e) { grid.innerHTML = `<p style="color:red">Gagal memuat: ${e.message}</p>`; }
}

async function loadAll() {
  grid.innerHTML = "Memuat...";
  pager.innerHTML = "";
  toggleEmptyState(false);
  try { setResults(await api("api/search?sort=id_asc")); }
  catch (e) { grid.innerHTML = `<p style="color:red">Gagal memuat: ${e.message}</p>`; }
}

async function search() {
  grid.innerHTML = "Memuat...";
  pager.innerHTML = "";
  toggleEmptyState(false);

  const q       = elQ.value.trim();
  const genre   = elGenre.value.trim();
  const min     = elMin.value.trim();
  const yearMin = elYearMin ? elYearMin.value.trim() : "";
  const yearMax = elYearMax ? elYearMax.value.trim() : "";
  const sortRaw = elSortBy  ? elSortBy.value.trim()  : "";
  let sort      = normalizeSort(sortRaw);

  const params = new URLSearchParams();
  if (q)       params.set("query", q);
  if (genre)   params.set("genre", genre);
  if (min)     params.set("min_rating", min);
  if (yearMin) params.set("year_min", yearMin);
  if (yearMax) params.set("year_max", yearMax);

  const hasAnyFilter = !!(q || genre || min || yearMin || yearMax);
  if (sort) {
    params.set("sort", sort);
  } else if (hasAnyFilter) {
    params.set("sort", "id_asc");
  }

  const nothing = !hasAnyFilter && !sort;
  const url = nothing ? "api/search?sort=id_asc" : `api/search?${params}`;

  try { setResults(await api(url)); }
  catch (e) { grid.innerHTML = `<p style="color:red">Gagal memuat: ${e.message}</p>`; }
}

// ====== util reset filter ======
function resetFilters() {
  elQ.value = "";
  elGenre.value = "";
  elMin.value = "";
  if (elYearMin) elYearMin.value = "";
  if (elYearMax) elYearMax.value = "";
  if (elSortBy)  elSortBy.value  = "";
}

// ====== event handler ======
if (home) {
  home.onclick = () => {
    resetFilters();
    loadAll();
  };
}

elQ.addEventListener("keydown", (ev) => {
  if (ev.key === "Enter") { ev.preventDefault(); search(); }
});

btnCari.onclick = search;
btnTop.onclick  = loadTop;

if (btnReset) {
  btnReset.onclick = () => {
    resetFilters();
    loadAll();
  };
}

if (elSortBy) elSortBy.onchange = search;
if (elGenre)  elGenre.onchange  = search;

window.onload = () => {
  resetFilters();
  if (elYearNow) elYearNow.textContent = new Date().getFullYear();
  loadAll();
};
