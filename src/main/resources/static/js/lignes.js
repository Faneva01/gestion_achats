/* Lignes dynamiques de la demande : ajout / retrait avec renumérotation des index
   (les noms lignes[i].* doivent rester contigus pour le binding Spring). */
(() => {
    "use strict";
    const corps = document.getElementById("lignesCorps");
    const modele = document.getElementById("modeleLigne");
    const boutonAjout = document.getElementById("ajouterLigne");
    if (!corps || !modele || !boutonAjout) return;

    const lignes = () => [...corps.querySelectorAll("tr.ligne-row")];

    function renumeroter() {
        lignes().forEach((ligne, index) => {
            ligne.querySelectorAll("[name], [id]").forEach((champ) => {
                if (champ.name) champ.name = champ.name.replace(/lignes\[\d+\]/, `lignes[${index}]`);
                if (champ.id) champ.id = champ.id.replace(/lignes\d+\./, `lignes${index}.`);
            });
            const retirer = ligne.querySelector(".btn-retirer-ligne");
            if (retirer) retirer.setAttribute("aria-label", `Retirer la ligne ${index + 1}`);
        });
    }

    function ajouter() {
        const ligne = modele.content.querySelector("tr").cloneNode(true);
        ligne.querySelectorAll("[name], [id]").forEach((champ) => {
            if (champ.name) champ.name = champ.name.replace("__INDEX__", String(lignes().length));
            if (champ.id) champ.id = champ.id.replace("__INDEX__", String(lignes().length));
        });
        corps.append(ligne);
        renumeroter();
        if (window.enrichirSelects) window.enrichirSelects(ligne);
        const select = ligne.querySelector("select");
        const bouton = ligne.querySelector(".custom-select__button");
        (bouton || select)?.focus();
    }

    function retirer(ligne) {
        if (window.fermerSelects) window.fermerSelects();
        if (lignes().length > 1) {
            ligne.remove();
        } else {
            // Dernière ligne : on la vide plutôt que de la supprimer (référence Gargotte)
            ligne.querySelectorAll("input").forEach((champ) => { champ.value = ""; });
            const select = ligne.querySelector("select");
            if (select) {
                select.selectedIndex = 0;
                select.dispatchEvent(new Event("change", { bubbles: true }));
            }
        }
        renumeroter();
    }

    boutonAjout.addEventListener("click", ajouter);
    corps.addEventListener("click", (e) => {
        const bouton = e.target.closest(".btn-retirer-ligne");
        if (bouton) retirer(bouton.closest("tr.ligne-row"));
    });
    renumeroter();
})();
