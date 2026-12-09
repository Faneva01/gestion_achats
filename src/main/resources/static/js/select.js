/* Selects personnalisés — enhancement progressif (adapté du projet de référence).
   Le <select> natif reste la source de vérité du formulaire : masqué visuellement,
   toujours soumis. Sans JS, le select natif stylisé reste utilisable. */
(() => {
    "use strict";
    let ouvert = null;

    const chevron = '<svg class="ui-icon" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" focusable="false"><path d="M6 9l6 6 6-6"/></svg>';

    function enrichir(select) {
        if (!select || select.dataset.enhanced === "1") return;
        select.dataset.enhanced = "1";
        select.classList.add("custom-select__native");
        select.setAttribute("tabindex", "-1");
        select.setAttribute("aria-hidden", "true");

        const wrapper = document.createElement("div");
        wrapper.className = "custom-select" + (select.classList.contains("form-select-sm") ? " custom-select--sm" : "");

        const bouton = document.createElement("button");
        bouton.type = "button";
        bouton.className = "custom-select__button";
        bouton.setAttribute("aria-haspopup", "listbox");
        bouton.setAttribute("aria-expanded", "false");
        if (select.disabled) bouton.disabled = true;
        if (select.id) {
            const etiquette = document.querySelector(`label[for="${CSS.escape(select.id)}"]`);
            if (etiquette) bouton.setAttribute("aria-label", etiquette.textContent.trim());
        }

        const valeur = document.createElement("span");
        valeur.className = "custom-select__value";

        const liste = document.createElement("ul");
        liste.className = "custom-select__list";
        liste.setAttribute("role", "listbox");
        liste.hidden = true;

        bouton.append(valeur, document.createRange().createContextualFragment(chevron));
        wrapper.append(bouton, liste);
        select.insertAdjacentElement("afterend", wrapper);

        const synchroniser = () => {
            const option = select.options[select.selectedIndex];
            valeur.textContent = option ? option.textContent.trim() : "";
            valeur.classList.toggle("is-placeholder", !select.value);
            liste.replaceChildren(...[...select.options].map((opt, index) => {
                const item = document.createElement("li");
                item.className = "custom-select__option" + (index === select.selectedIndex ? " is-selected" : "");
                item.setAttribute("role", "option");
                item.setAttribute("tabindex", "-1");
                item.dataset.index = String(index);
                item.textContent = opt.textContent.trim();
                item.setAttribute("aria-selected", String(index === select.selectedIndex));
                if (opt.disabled) item.setAttribute("aria-disabled", "true");
                return item;
            }));
        };

        const fermer = (retourFocus) => {
            liste.hidden = true;
            bouton.setAttribute("aria-expanded", "false");
            if (ouvert === wrapper) ouvert = null;
            if (retourFocus) bouton.focus();
        };

        const ouvrir = (focusSelection) => {
            if (ouvert && ouvert !== wrapper) {
                ouvert.querySelector(".custom-select__list").hidden = true;
                ouvert.querySelector(".custom-select__button").setAttribute("aria-expanded", "false");
            }
            // Près du bas du viewport, ouvrir vers le haut pour ne jamais masquer les options
            const rect = wrapper.getBoundingClientRect();
            wrapper.classList.toggle("custom-select--up", rect.bottom + 270 > window.innerHeight && rect.top > 270);
            liste.hidden = false;
            bouton.setAttribute("aria-expanded", "true");
            ouvert = wrapper;
            if (focusSelection) {
                const cible = liste.querySelector(".is-selected") || liste.querySelector(".custom-select__option");
                if (cible) cible.focus();
            }
        };

        const choisir = (index) => {
            const option = select.options[index];
            if (!option || option.disabled) return;
            select.selectedIndex = index;
            synchroniser();
            fermer(true);
            select.dispatchEvent(new Event("change", { bubbles: true }));
        };

        bouton.addEventListener("click", () => (liste.hidden ? ouvrir(false) : fermer(false)));
        bouton.addEventListener("keydown", (e) => {
            if (e.key === "ArrowDown" || e.key === "ArrowUp") { e.preventDefault(); ouvrir(true); }
            else if (e.key === "Escape") fermer(false);
        });
        liste.addEventListener("click", (e) => {
            const option = e.target.closest(".custom-select__option");
            if (option) choisir(Number(option.dataset.index));
        });
        liste.addEventListener("keydown", (e) => {
            const options = [...liste.querySelectorAll(".custom-select__option")].filter(o => o.getAttribute("aria-disabled") !== "true");
            const position = options.indexOf(document.activeElement);
            if (e.key === "ArrowDown") { e.preventDefault(); (options[Math.min(options.length - 1, position + 1)] || []).focus?.(); }
            else if (e.key === "ArrowUp") { e.preventDefault(); (options[Math.max(0, position - 1)] || []).focus?.(); }
            else if (e.key === "Home") { e.preventDefault(); options[0]?.focus(); }
            else if (e.key === "End") { e.preventDefault(); options[options.length - 1]?.focus(); }
            else if (e.key === "Enter" || e.key === " ") { e.preventDefault(); choisir(Number(document.activeElement.dataset.index)); }
            else if (e.key === "Escape") { e.preventDefault(); fermer(true); }
            else if (e.key === "Tab") fermer(false);
        });
        select.addEventListener("change", synchroniser);
        synchroniser();
    }

    document.querySelectorAll("select.form-select").forEach(enrichir);
    // Réutilisé par les lignes dynamiques (clones de lignes non encore enrichis)
    window.enrichirSelects = (racine) => racine.querySelectorAll("select.form-select").forEach(enrichir);
    document.addEventListener("click", (e) => {
        if (ouvert && !ouvert.contains(e.target)) {
            ouvert.querySelector(".custom-select__list").hidden = true;
            ouvert.querySelector(".custom-select__button").setAttribute("aria-expanded", "false");
            ouvert = null;
        }
    });
    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape" && ouvert) {
            const bouton = ouvert.querySelector(".custom-select__button");
            ouvert.querySelector(".custom-select__list").hidden = true;
            bouton.setAttribute("aria-expanded", "false");
            bouton.focus();
            ouvert = null;
        }
    });
})();
