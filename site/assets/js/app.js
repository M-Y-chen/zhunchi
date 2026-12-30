import { LANG_EVENT, initI18n, t } from "./i18n.js";
import { initRulerDemo } from "./ruler-demo.js";

function initHeader() {
  const header = document.getElementById("site-header");
  const toggle = document.getElementById("nav-toggle");
  const menu = document.getElementById("mobile-menu");

  const setScrolled = () => {
    if (header) header.classList.toggle("is-scrolled", window.scrollY > 12);
  };
  setScrolled();
  window.addEventListener("scroll", setScrolled, { passive: true });

  if (!toggle || !menu) return;

  const setMenu = (open) => {
    menu.hidden = !open;
    toggle.setAttribute("aria-expanded", open ? "true" : "false");
    toggle.setAttribute("aria-label", open ? t("nav.menuClose") : t("nav.menuOpen"));
    document.documentElement.classList.toggle("menu-open", open);
  };

  toggle.addEventListener("click", () => setMenu(menu.hidden));
  menu.querySelectorAll("a").forEach((link) => link.addEventListener("click", () => setMenu(false)));
  document.addEventListener("keydown", (event) => {
    if (event.key === "Escape" && !menu.hidden) {
      setMenu(false);
      toggle.focus();
    }
  });
  window.addEventListener("resize", () => {
    if (window.innerWidth > 960 && !menu.hidden) setMenu(false);
  });
  window.addEventListener(LANG_EVENT, () => {
    toggle.setAttribute("aria-label", menu.hidden ? t("nav.menuOpen") : t("nav.menuClose"));
  });
}

function initGallery() {
  const dialog = document.getElementById("lightbox");
  if (!dialog) return;
  const image = document.getElementById("lightbox-img");
  const caption = document.getElementById("lightbox-caption");
  const counter = document.getElementById("lightbox-count");
  const closeButton = document.getElementById("lightbox-close");
  const prevButton = document.getElementById("lightbox-prev");
  const nextButton = document.getElementById("lightbox-next");
  const filterButtons = Array.from(document.querySelectorAll("[data-filter]"));
  const shots = Array.from(document.querySelectorAll(".shot"));
  let active = [];
  let index = 0;

  const captionOf = (shot) => shot.querySelector(".shot__caption")?.textContent?.trim() || "";

  const refreshOpenLabels = () => {
    shots.forEach((shot) => {
      const button = shot.querySelector(".shot__open");
      if (button) button.setAttribute("aria-label", t("gallery.openAria", { caption: captionOf(shot) }));
    });
  };

  const visibleShots = () => shots.filter((shot) => !shot.hidden);

  const render = () => {
    const shot = active[index];
    if (!shot) return;
    const img = shot.querySelector("img");
    if (!img) return;
    image.src = img.currentSrc || img.src;
    image.alt = captionOf(shot);
    caption.textContent = captionOf(shot);
    counter.textContent = `${index + 1} / ${active.length}`;
    const many = active.length > 1;
    prevButton.disabled = !many;
    nextButton.disabled = !many;
  };

  const openAt = (shot) => {
    active = visibleShots();
    index = Math.max(0, active.indexOf(shot));
    render();
    if (typeof dialog.showModal === "function") dialog.showModal();
    else dialog.setAttribute("open", "");
    document.documentElement.classList.add("modal-open");
    closeButton.focus();
  };

  const close = () => {
    if (typeof dialog.close === "function") dialog.close();
    else dialog.removeAttribute("open");
    document.documentElement.classList.remove("modal-open");
  };

  const step = (delta) => {
    if (active.length < 2) return;
    index = (index + delta + active.length) % active.length;
    render();
  };

  shots.forEach((shot) => {
    const button = shot.querySelector(".shot__open");
    if (button) button.addEventListener("click", () => openAt(shot));
  });

  filterButtons.forEach((button) => {
    button.addEventListener("click", () => {
      const filter = button.getAttribute("data-filter");
      filterButtons.forEach((other) => {
        const pressed = other === button;
        other.classList.toggle("is-active", pressed);
        other.setAttribute("aria-pressed", pressed ? "true" : "false");
      });
      shots.forEach((shot) => {
        shot.hidden = filter !== "all" && shot.getAttribute("data-category") !== filter;
      });
    });
  });

  closeButton.addEventListener("click", close);
  prevButton.addEventListener("click", () => step(-1));
  nextButton.addEventListener("click", () => step(1));
  dialog.addEventListener("click", (event) => {
    if (event.target === dialog) close();
  });
  dialog.addEventListener("close", () => {
    document.documentElement.classList.remove("modal-open");
  });
  dialog.addEventListener("keydown", (event) => {
    if (event.key === "ArrowLeft") {
      event.preventDefault();
      step(-1);
    } else if (event.key === "ArrowRight") {
      event.preventDefault();
      step(1);
    }
  });
  window.addEventListener(LANG_EVENT, () => {
    refreshOpenLabels();
    if (dialog.open) {
      const currentShot = active[index];
      active = visibleShots();
      index = Math.max(0, active.indexOf(currentShot));
      render();
    }
  });
  refreshOpenLabels();
  prevButton.disabled = true;
  nextButton.disabled = true;
}

function initCopyButtons() {
  const buttons = Array.from(document.querySelectorAll("[data-copy]"));
  if (!buttons.length) return;
  const live = document.getElementById("copy-live");

  const fallbackCopy = (text) => {
    const area = document.createElement("textarea");
    area.value = text;
    area.setAttribute("readonly", "");
    area.className = "copy-fallback";
    document.body.appendChild(area);
    area.select();
    let ok = false;
    try {
      ok = document.execCommand("copy");
    } catch {
      ok = false;
    }
    area.remove();
    return ok;
  };

  const reset = (button) => {
    window.clearTimeout(button._copyTimer);
    button.classList.remove("is-copied");
    const label = button.querySelector("[data-copy-label]");
    if (label) label.textContent = t("download.copy");
  };

  buttons.forEach((button) => {
    button.addEventListener("click", async () => {
      const value = button.getAttribute("data-copy") || "";
      let ok = false;
      try {
        await navigator.clipboard.writeText(value);
        ok = true;
      } catch {
        ok = fallbackCopy(value);
      }
      if (!ok) return;
      button.classList.add("is-copied");
      const label = button.querySelector("[data-copy-label]");
      if (label) label.textContent = t("download.copied");
      if (live) live.textContent = t("download.copied");
      window.clearTimeout(button._copyTimer);
      button._copyTimer = window.setTimeout(() => reset(button), 1900);
    });
  });

  window.addEventListener(LANG_EVENT, () => {
    buttons.forEach((button) => reset(button));
    if (live) live.textContent = "";
  });
}

function initFooterYear() {
  const year = document.getElementById("footer-year");
  if (year) year.textContent = String(new Date().getFullYear());
}

initI18n();
initHeader();
initGallery();
initCopyButtons();
initFooterYear();
initRulerDemo();
