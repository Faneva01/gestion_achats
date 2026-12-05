/* =========================================================
   Maquette statique : menus et espaces par rôle.
   <body data-root="../" data-page="demande-liste">

   - Le rôle courant vient de ?role=XXX (propagé dans tous les liens) ou du localStorage.
   - Chaque rôle a son espace (page d'accueil), son menu et la liste des pages autorisées.
   - Une page hors périmètre affiche « Accès refusé » (simule le contrôle serveur).

   Lors du codage : remplacer par des fragments Thymeleaf + Spring Security
   (sec:authorize="hasRole('...')" dans le menu, @PreAuthorize / requestMatchers côté serveur).
   ========================================================= */
(function () {
  const root = document.body.dataset.root || "";
  const page = document.body.dataset.page || "";

  /* ---------- Catalogue des pages : id → [href, icône, libellé] ---------- */
  const P = {
    "espace-it":             ["espace/it.html", "bi-house", "Mon espace"],
    "espace-finance":        ["espace/finance.html", "bi-house", "Mon espace"],
    "espace-achat":          ["espace/achat.html", "bi-house", "Mon espace"],
    "espace-magasin":        ["espace/magasin.html", "bi-house", "Mon espace"],
    "espace-direction":      ["espace/direction.html", "bi-house", "Mon espace"],
    "espace-admin":          ["espace/admin.html", "bi-house", "Mon espace"],

    "demande-liste":         ["demande/liste.html", "bi-list-check", "Mes demandes"],
    "demande-form":          ["demande/formulaire.html", "bi-plus-circle", "Nouvelle demande (DA)"],
    "hierarchie-validation": ["validation/approbations.html", "bi-diagram-3", "Approbations hiérarchiques"],
    "finance-validation":    ["finance/validation-budget.html", "bi-cash-coin", "Validation budgétaire"],
    "finance-budgets":       ["finance/budgets.html", "bi-wallet2", "Budgets / centres de coût"],
    "achat-stock":           ["achat/verification-stock.html", "bi-box-seam", "Vérification stock"],
    "achat-proforma":        ["achat/proformas.html", "bi-receipt", "Saisie pro-forma"],
    "achat-comparaison":     ["achat/comparaison.html", "bi-bar-chart-steps", "Comparaison fournisseurs"],
    "dg-validation":         ["direction/validation.html", "bi-patch-check", "Approbation DG"],
    "bc-liste":              ["commande/liste.html", "bi-file-earmark-text", "Bons de commande"],
    "reception-form":        ["reception/formulaire.html", "bi-truck", "Réception (BL / BR)"],
    "reception-detail":      ["reception/detail.html", "bi-arrow-return-left", "BRT / RAL générés"],
    "facture-saisie":        ["facture/saisie.html", "bi-file-earmark-plus", "Saisie facture"],
    "facture-rapprochement": ["facture/rapprochement.html", "bi-intersect", "Rapprochement 3 pièces"],
    "facture-paiement":      ["facture/paiement.html", "bi-credit-card", "Factures & paiements"],
    "stock-etat":            ["stock/etat.html", "bi-boxes", "État du stock"],
    "stock-quarantaine":     ["stock/quarantaine.html", "bi-shield-exclamation", "Quarantaine"],
    "stock-mouvements":      ["stock/mouvements.html", "bi-arrow-left-right", "Mouvements"],
    "config-fournisseurs":   ["config/fournisseurs.html", "bi-building", "Fournisseurs"],
    "config-produits":       ["config/produits.html", "bi-tags", "Produits"],
    "config-seuils":         ["config/seuils-validation.html", "bi-sliders", "Seuils & niveaux"],
    "config-utilisateurs":   ["config/utilisateurs.html", "bi-people", "Utilisateurs & rôles"],
    "audit":                 ["audit/journal.html", "bi-journal-text", "Journal d'audit"],
  };

  /* ---------- Rôles : utilisateur de démo, espace, menu, pages annexes autorisées ---------- */
  const ROLES = {
    /* Exemple de direction « métier » : elle exprime des besoins comme toutes les autres,
       et son directeur valide le niveau N1 des DA de sa direction. */
    DIRECTION_IT: {
      label: "Direction IT", user: "Rasolo Fara", service: "Direction IT", color: "#0d6efd",
      home: "espace-it",
      menu: [["Validation", ["hierarchie-validation"]]],
      extra: [],
    },
    CHEF_COMPTABLE: {
      label: "Chef comptable", user: "Rabe Hery", service: "Direction Financière", color: "#198754",
      home: "espace-finance",
      menu: [
        ["Budget", ["finance-validation", "finance-budgets"]],
        ["Factures", ["facture-rapprochement", "facture-paiement"]],
      ],
      extra: [],
    },
    DIRECTION_FINANCIERE: {
      label: "Direction Financière", user: "Rasoa Lalao", service: "Direction Financière", color: "#20c997",
      home: "espace-finance",
      menu: [
        ["Budget", ["finance-validation", "finance-budgets"]],
        ["Approbation", ["hierarchie-validation"]],
        ["Factures", ["facture-rapprochement", "facture-paiement"]],
        ["Paramétrage", ["config-seuils"]],
      ],
      extra: ["achat-comparaison"],
    },
    RESP_ACHAT: {
      label: "Responsable Achat", user: "Rakoto Jean", service: "Direction Achats", color: "#fd7e14",
      home: "espace-achat",
      menu: [
        ["Traitement des DA", ["achat-stock"]],
        ["Consultation", ["achat-proforma", "achat-comparaison"]],
        ["Commande & réception", ["bc-liste", "reception-form", "reception-detail"]],
        ["Facturation", ["facture-saisie", "facture-rapprochement"]],
        ["Stock", ["stock-etat", "stock-quarantaine"]],
        ["Référentiels", ["config-fournisseurs", "config-produits"]],
      ],
      extra: ["bc-form", "bc-detail"],
    },
    MAGASINIER: {
      label: "Magasinier", user: "Rajao Tiana", service: "Logistique / Magasin", color: "#6f42c1",
      home: "espace-magasin",
      menu: [
        ["Réception", ["reception-form", "reception-detail"]],
        ["Stock", ["stock-etat", "stock-quarantaine", "stock-mouvements"]],
      ],
      extra: ["bc-liste", "bc-detail"],
    },
    DIRECTION_GENERALE: {
      label: "Direction Générale", user: "Andria Mamy", service: "Direction Générale", color: "#dc3545",
      home: "espace-direction",
      menu: [
        ["Décisions", ["dg-validation"]],
        ["Suivi", ["bc-liste", "finance-budgets", "facture-paiement"]],
        ["Contrôle", ["audit"]],
      ],
      extra: ["achat-comparaison", "bc-detail"],
    },
    ADMIN: {
      label: "Administrateur", user: "Admin SI", service: "Direction IT", color: "#212529",
      home: "espace-admin",
      menu: [
        ["Utilisateurs", ["config-utilisateurs"]],
        ["Paramétrage", ["config-seuils", "config-fournisseurs", "config-produits", "finance-budgets"]],
        ["Traçabilité", ["audit"]],
      ],
      extra: [],
    },
  };
  window.GA_ROLES = ROLES;

  /* Toute direction peut exprimer un besoin : la rubrique « Demandes d'achat »
     est commune à tous les rôles (ce n'est pas un rôle à part). */
  const MENU_COMMUN = ["Demandes d'achat", ["demande-liste", "demande-form"]];
  const PAGES_COMMUNES = ["demande-liste", "demande-form", "demande-detail"];

  /* ---------- Rôle courant ---------- */
  const params = new URLSearchParams(location.search);
  let role = params.get("role");
  try {
    if (role) localStorage.setItem("ga.role", role);
    else role = localStorage.getItem("ga.role");
  } catch (e) { /* file:// sans localStorage : on se contente du paramètre */ }

  const link = (href) => `${root}${href}${role ? "?role=" + role : ""}`;

  /* Page de connexion : pas de menu */
  if (page === "login") {
    document.body.classList.add("ga-no-sidebar");
    return;
  }
  if (!role || !ROLES[role]) {
    location.href = `${root}login.html`;
    return;
  }
  const R = ROLES[role];
  document.documentElement.style.setProperty("--ga-role-color", R.color);

  /* index.html → espace du rôle */
  if (page === "index") {
    location.href = link(P[R.home][0]);
    return;
  }

  /* ---------- Sidebar ---------- */
  const item = (id) => {
    const [href, icon, label] = P[id];
    const active = id === (document.body.dataset.menu || page);
    return `<a href="${link(href)}" class="${active ? "active" : ""}"><i class="bi ${icon}"></i>${label}</a>`;
  };
  const nav = item(R.home) + [MENU_COMMUN, ...R.menu].map(([title, ids]) =>
    `<div class="section-title">${title}</div>` + ids.map(item).join("")).join("");

  const sidebar = document.createElement("aside");
  sidebar.className = "ga-sidebar";
  sidebar.innerHTML = `
    <div class="brand"><i class="bi bi-cart-check"></i> Gestion Achats</div>
    <div class="role-chip"><i class="bi bi-person-badge"></i> Espace ${R.label}</div>
    ${nav}`;
  document.body.prepend(sidebar);

  /* ---------- Topbar ---------- */
  const topbar = document.querySelector(".ga-topbar");
  if (topbar && !topbar.innerHTML.trim()) {
    const switcher = Object.entries(ROLES).map(([k, r]) =>
      `<li><a class="dropdown-item ${k === role ? "active" : ""}" href="${root}${P[r.home][0]}?role=${k}">${r.label} — ${r.user}</a></li>`).join("");
    topbar.innerHTML = `
      <div class="topbar-inner">
        <span class="text-muted small"><i class="bi bi-building"></i> ${R.service}</span>
        <div class="topbar-right">
          <div class="dropdown">
            <button class="btn btn-sm btn-outline-secondary dropdown-toggle" data-bs-toggle="dropdown" title="Uniquement pour la maquette">
              <i class="bi bi-arrow-repeat"></i> Changer de rôle (démo)</button>
            <ul class="dropdown-menu dropdown-menu-end">${switcher}</ul>
          </div>
          <div class="user-info">
            <i class="bi bi-person-circle fs-5"></i>
            <span class="name">${R.user}</span>
            <span class="badge role-badge">${R.label}</span>
          </div>
          <a class="btn btn-sm btn-outline-danger" href="${root}login.html" onclick="try{localStorage.removeItem('ga.role')}catch(e){}">
            <i class="bi bi-box-arrow-right"></i> Déconnexion</a>
        </div>
      </div>`;
  }

  /* ---------- Contrôle d'accès simulé ---------- */
  const allowed = new Set([R.home, ...PAGES_COMMUNES, ...R.menu.flatMap(([, ids]) => ids), ...R.extra]);
  if (page && !allowed.has(page)) {
    const main = document.querySelector(".ga-content");
    main.innerHTML = `
      <div class="text-center py-5">
        <i class="bi bi-shield-lock display-3 text-danger"></i>
        <h2 class="h4 mt-3">Accès refusé (403)</h2>
        <p class="text-muted">Le rôle <b>${R.label}</b> n'a pas accès à cette page.</p>
        <a href="${link(P[R.home][0])}" class="btn btn-primary">Retour à mon espace</a>
      </div>`;
  }

  /* Éléments réservés à certains rôles : <button data-roles="RESP_ACHAT,ADMIN"> */
  document.querySelectorAll("[data-roles]").forEach(el => {
    if (!el.dataset.roles.split(",").includes(role)) el.remove();
  });

  /* Propager ?role= dans tous les liens internes */
  document.querySelectorAll("a[href]").forEach(a => {
    const h = a.getAttribute("href");
    if (/\.html(#|$)/.test(h) && !/^https?:/.test(h) && !h.endsWith("login.html")) {
      a.setAttribute("href", h.replace(".html", ".html?role=" + role));
    }
  });
})();
