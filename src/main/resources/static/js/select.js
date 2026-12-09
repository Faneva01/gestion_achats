/* Selects personnalisés — enhancement progressif (adapté du projet de référence).
   Le <select> natif reste la source de vérité du formulaire : masqué visuellement,
   toujours soumis. Sans JS, le select natif stylisé reste utilisable.
   La liste est rendue en portail (body, position:fixed) : aucun ancêtre en
   overflow (cartes, tableaux défilants) ne peut plus masquer les options —
   le z-index seul ne suffit pas contre un clipping par overflow. */
(() => {
    "use strict";
    let ouvert = null; // { wrapper, bouton, liste }
    let compteurListes = 0;

    const chevron = '<svg class="ui-icon" xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true" focusable="false"><path d="M6 9l6 6 6-6"/></svg>';

    function fermer(etat, retourFocus) {
        if (!etat) return;
        etat.liste.hidden = true;
        etat.bouton.setAttribute("aria-expanded", "false");
        if (ouvert === etat) ouvert = null;
        if (retourFocus) etat.bouton.focus();
    }

    function positionner(etat) {
        if (!document.contains(etat.bouton)) { fermer(etat, false); return; }
        const rect = etat.bouton.getBoundingClientRect();
        const liste = etat.liste;
        liste.style.left = `${rect.left}px`;
        liste.style.width = `${rect.width}px`;
        // Près du bas du viewport, ouvrir vers le haut pour ne jamais masquer les options
        if (rect.bottom + 270 > window.innerHeight && rect.top > 270) {
            liste.style.top = "auto";
            liste.style.bottom = `${window.innerHeight - rect.top + 5}px`;
        } else {
            liste.style.bottom = "auto";
            liste.style.top = `${rect.bottom + 5}px`;
        }
    }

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
        liste.id = `liste-select-${++compteurListes}`;
        bouton.setAttribute("aria-controls", liste.id);
        document.body.append(liste); // portail : hors de tout overflow ancestor

        bouton.append(valeur, document.createRange().createContextualFragment(chevron));
        wrapper.append(bouton);
        select.insertAdjacentElement("afterend", wrapper);

        const etat = { wrapper, bouton, liste };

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

        const ouvrir = (focusSelection) => {
            if (ouvert && ouvert !== etat) fermer(ouvert, false);
            positionner(etat);
            liste.hidden = false;
            bouton.setAttribute("aria-expanded", "true");
            ouvert = etat;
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
            fermer(etat, true);
            select.dispatchEvent(new Event("change", { bubbles: true }));
        };

        bouton.addEventListener("click", () => (liste.hidden ? ouvrir(false) : fermer(etat, false)));
        bouton.addEventListener("keydown", (e) => {
            if (e.key === "ArrowDown" || e.key === "ArrowUp") { e.preventDefault(); ouvrir(true); }
            else if (e.key === "Escape") fermer(etat, false);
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
            else if (e.key === "Escape") { e.preventDefault(); fermer(etat, true); }
            else if (e.key === "Tab") fermer(etat, false);
        });
        select.addEventListener("change", synchroniser);
        synchroniser();
    }

    document.querySelectorAll("select.form-select").forEach(enrichir);
    // Réutilisé par les lignes dynamiques (clones de lignes non encore enrichis)
    window.enrichirSelects = (racine) => racine.querySelectorAll("select.form-select").forEach(enrichir);
    // Utilisé avant suppression d'un élément contenant un select ouvert (lignes dynamiques)
    window.fermerSelects = () => fermer(ouvert, false);

    document.addEventListener("click", (e) => {
        if (ouvert && !ouvert.wrapper.contains(e.target) && !ouvert.liste.contains(e.target)) {
            fermer(ouvert, false);
        }
    });
    document.addEventListener("keydown", (e) => {
        if (e.key === "Escape" && ouvert) fermer(ouvert, true);
    });
    // La liste suit son bouton pendant les défilements (page ou conteneur) et les redimensionnements
    document.addEventListener("scroll", () => { if (ouvert) positionner(ouvert); }, true);
    window.addEventListener("resize", () => { if (ouvert) positionner(ouvert); });
})();
