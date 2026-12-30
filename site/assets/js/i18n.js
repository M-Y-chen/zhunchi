import { STRINGS, SUPPORTED_LANGS } from "./strings.js";

const STORAGE_KEY = "zhunchi.lang";
export const LANG_EVENT = "zhunchi:langchange";

function normalizeLang(value) {
  const code = String(value || "").toLowerCase().slice(0, 2);
  return SUPPORTED_LANGS.includes(code) ? code : "zh";
}

function initialLang() {
  try {
    const params = new URLSearchParams(window.location.search);
    const fromQuery = params.get("lang");
    if (fromQuery) return normalizeLang(fromQuery);
    const saved = localStorage.getItem(STORAGE_KEY);
    if (saved) return normalizeLang(saved);
  } catch {
    // Storage can be disabled; Chinese remains the safe default.
  }
  return "zh";
}

let currentLang = initialLang();

export function getLang() {
  return currentLang;
}

/** Translate `key`, replacing `{name}` placeholders from `vars`. */
export function t(key, vars) {
  const table = STRINGS[currentLang] || STRINGS.zh;
  let value = table[key];
  if (value === undefined) value = STRINGS.zh[key];
  if (value === undefined) return key;
  if (vars) {
    value = value.replace(/\{(\w+)\}/g, (match, name) =>
      Object.prototype.hasOwnProperty.call(vars, name) ? String(vars[name]) : match,
    );
  }
  return value;
}

function updateUrl(lang) {
  try {
    const url = new URL(window.location.href);
    if (lang === "en") url.searchParams.set("lang", "en");
    else url.searchParams.delete("lang");
    window.history.replaceState(window.history.state, "", url.toString());
  } catch {
    // file:// or sandboxed contexts cannot change the URL; ignore.
  }
}

function updateMeta() {
  document.title = t("meta.title");
  const description = document.querySelector('meta[name="description"]');
  if (description) description.setAttribute("content", t("meta.description"));
  const ogTitle = document.querySelector('meta[property="og:title"]');
  if (ogTitle) ogTitle.setAttribute("content", t("meta.title"));
  const ogDescription = document.querySelector('meta[property="og:description"]');
  if (ogDescription) ogDescription.setAttribute("content", t("meta.description"));
  const ogAlt = document.querySelector('meta[property="og:image:alt"]');
  if (ogAlt) ogAlt.setAttribute("content", t("meta.ogImageAlt"));
  const twitterTitle = document.querySelector('meta[name="twitter:title"]');
  if (twitterTitle) twitterTitle.setAttribute("content", t("meta.title"));
  const twitterDescription = document.querySelector('meta[name="twitter:description"]');
  if (twitterDescription) twitterDescription.setAttribute("content", t("meta.description"));
}

/** Apply every data-i18n* attribute under `root` and update the document. */
export function applyTranslations(root = document) {
  root.querySelectorAll("[data-i18n]").forEach((element) => {
    element.textContent = t(element.getAttribute("data-i18n"));
  });
  const attrMap = [
    ["data-i18n-aria-label", "aria-label"],
    ["data-i18n-title", "title"],
    ["data-i18n-alt", "alt"],
    ["data-i18n-placeholder", "placeholder"],
  ];
  for (const [dataAttr, targetAttr] of attrMap) {
    root.querySelectorAll(`[${dataAttr}]`).forEach((element) => {
      element.setAttribute(targetAttr, t(element.getAttribute(dataAttr)));
    });
  }
  document.documentElement.lang = currentLang === "zh" ? "zh-CN" : "en";
  updateMeta();
  document.querySelectorAll("[data-lang-btn]").forEach((button) => {
    const active = button.getAttribute("data-lang-btn") === currentLang;
    button.classList.toggle("is-active", active);
    button.setAttribute("aria-pressed", active ? "true" : "false");
  });
}

export function setLang(nextLang, { persist = true, emit = true } = {}) {
  currentLang = normalizeLang(nextLang);
  if (persist) {
    try {
      localStorage.setItem(STORAGE_KEY, currentLang);
    } catch {
      // Ignore storage failures; language still switches for this page view.
    }
  }
  updateUrl(currentLang);
  applyTranslations(document);
  if (emit) {
    window.dispatchEvent(
      new CustomEvent(LANG_EVENT, { detail: { lang: currentLang } }),
    );
  }
}

/**
 * Apply the initial language and wire [data-lang-btn] buttons.
 * Call once from app.js after the DOM is ready (module scripts are deferred).
 */
export function initI18n() {
  applyTranslations(document);
  document.querySelectorAll("[data-lang-btn]").forEach((button) => {
    button.addEventListener("click", () => {
      const next = button.getAttribute("data-lang-btn");
      if (next && next !== currentLang) setLang(next);
      else if (next) setLang(next, { emit: false });
    });
  });
}
