# TODO — Gestion des Achats

Source : `../Docs/note.txt` + diapositives du cours (cadrage, DA et consultation, workflow d'approbation, BC,
réception partielle et contrôle qualité, rapprochement à trois pièces, facture et paiement).

> Règle du prof : **« Un écran CRUD ne suffit pas : chaque transition doit respecter le métier. »**
> Toute action sensible doit être **autorisée, horodatée et auditée**. Chaque mouvement est **relié à son document d'origine**.

Stack : Spring Boot 4.2 · Java 21 · PostgreSQL · Thymeleaf + Bootstrap 5 (maquette dans `maquette/`).

---

## État d'avancement (branche `dev`)

Fait — une branche `feature/*` par fonctionnalité, fusionnée dans `dev` :

- [x] Configuration, PostgreSQL (`database/init.sql`), H2 pour les tests
- [x] Connexion, rôles, un espace et un menu par rôle, contrôle d'accès côté serveur
- [x] Référentiels : directions, utilisateurs, produits, fournisseurs, budgets, seuils et paramètres
- [x] Journal d'audit sur chaque transition
- [x] Demande d'achat : brouillon, soumission, vues mes demandes / direction / toutes
- [x] Validation budgétaire par seuil (Chef comptable ou DF), créateur ≠ validateur, motif de rejet
- [x] Vérification du stock, dispatch total ou partiel, lancement de l'achat
- [x] Pro-formas (minimum paramétrable), comparaison multicritère, choix motivé du fournisseur
- [x] Approbation cumulative N1 (directeur) / N2 (DF) / N3 (DG), décision directe de la DG
- [x] Bon de commande depuis la pro-forma retenue, engagement du budget
- [x] Réception BL/BR : accepté / refusé / quarantaine, BRT et RAL générés, RAL recalculé
- [x] Quarantaine : libération après échéance ou retour fournisseur
- [x] Réclamation fournisseur préremplie, enregistrée puis envoyée par mail (SMTP, secret hors dépôt dans `~/.gestionachats/mail.properties`)
- [x] Facture : refus sans BR, anti-doublon, rapprochement à trois pièces, décision Finance
- [x] Paiements partiels, consommation du budget, clôture du BC et DA terminée
- [x] Tableaux de bord par espace (indicateurs et tâches à faire)

Reste à faire / simplifications actuelles :

- [ ] Avenants de BC (versions) et revalidation
- [ ] Un paiement affecté à plusieurs factures (aujourd'hui : un paiement = une facture)
- [ ] Quarantaine : états REMPLACE et REBUTEE ; RAL : clôture manuelle du reliquat
- [ ] Pièces jointes (scan BL, pro-forma)
- [ ] Migrations Flyway à la place de `ddl-auto=update`

---

## 0. Maquette (fait)

- [x] Maquette HTML/Bootstrap/CSS découpée par module/acteur dans `src/main/resources/templates/`
  - `espace/` (une page d'accueil par rôle) · `validation/` (N1/N2) · `demande/` · `finance/` · `achat/` · `direction/` · `commande/` · `reception/` · `facture/` · `stock/` · `config/` · `audit/`
  - CSS commun : `static/css/app.css` · menus par rôle et contrôle d'accès simulé (temporaire) : `static/js/layout.js`
  - Point d'entrée de la maquette : `templates/login.html`
- [ ] Faire relire la maquette par l'équipe / le prof et ajuster

## 1. Mise en place du projet

- [ ] Ajouter les dépendances au `pom.xml` : `spring-boot-starter-webmvc`, `spring-boot-starter-thymeleaf`,
      `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `spring-boot-starter-security`,
      `spring-boot-starter-mail`, `thymeleaf-extras-springsecurity6`, Flyway (`flyway-core` + `flyway-database-postgresql`)
- [ ] `application.properties` : datasource PostgreSQL, `spring.jpa.hibernate.ddl-auto=validate`, config mail (SMTP)
- [ ] Créer la base `gestion_achats` + scripts Flyway (`db/migration/V1__init.sql`, `V2__seed.sql`)
- [ ] Organisation des packages : `config`, `security`, `domain` (entités + enums), `repository`, `service`, `web` (controllers), `web.dto`
- [ ] Convertir la maquette en Thymeleaf :
  - [ ] `templates/fragments/layout.html` (head, sidebar, topbar) → remplacer `layout.js` par `th:replace`
  - [ ] Remplacer les liens relatifs `../static/...` par `th:href="@{/css/app.css}"`
  - [ ] Afficher le menu selon le rôle (`sec:authorize`)

## 2. Modèle de données (tables principales)

- [ ] Référentiels : `direction` (IT, Financière, Achats, Logistique/Magasin, Générale…, avec son directeur), `centre_cout` (→ direction), `budget` (centre, exercice, alloué, engagé, consommé), `produit` (type MATIERE / HORS_MATIERE, unité, TVA, seuil mini), `fournisseur` (email obligatoire), `magasin`
- [ ] Utilisateurs : `utilisateur` (→ `direction`), `role`, `utilisateur_role`
  - **« Demandeur » n'est pas un rôle** : tout utilisateur authentifié, quelle que soit sa direction, peut créer une DA pour sa direction
  - Rôles (droits en plus) : DIRECTION_IT (exemple de direction ; son directeur valide le N1 de ses DA), CHEF_COMPTABLE,
    DIRECTION_FINANCIERE, RESP_ACHAT, MAGASINIER, DIRECTION_GENERALE, ADMIN — un utilisateur sans rôle ne fait que des demandes
- [ ] Paramétrage : `seuil_validation` (type FINANCE/HIERARCHIE, min, max, rôle, niveau, cumulatif), `parametre` (nb mini pro-formas = 3, tolérances prix/qté, TVA défaut)
- [ ] Demande d'achat : `demande_achat` (ref, direction (= celle du créateur), centre de coût, type, date souhaitée, justification, priorité disponibilité, statut, créateur) + `demande_achat_ligne`
- [ ] `approval_step(document_type, document_id, level, approver_id, decision, motif, decided_at)` (cf. diapo « Workflow d'approbation »)
- [ ] Consultation : `proforma` (fournisseur, DA, n°, date, PU HT, TVA, délai livraison, délai paiement, validité, qualité, conditions, pièce jointe) + lignes si DA multi-produits
- [ ] `choix_fournisseur` (DA, proforma retenue, critères de priorité utilisés, justification)
- [ ] Commande : `bon_commande` (ref, **version** pour avenants, DA d'origine, fournisseur, proforma, dates, conditions, statut) + `bon_commande_ligne` (→ `demande_achat_ligne`, qté, prix convenu, TVA)
- [ ] Réception : `bon_livraison` (n° BL fournisseur, date, livreur, scan), `bon_reception` + `receipt_line` (→ `bon_commande_ligne`, qté BL, reçue, acceptée, refusée, quarantaine, motif/état)
- [ ] `bon_retour` (BRT) + lignes · `reste_a_livrer` (RAL) + lignes (qté restante, échéance, statut)
- [ ] Facture : `facture` (fournisseur + n° **unique**, date, échéance, statut validation, statut règlement) + `facture_ligne` (→ `bon_commande_ligne`, qté, PU, **taux TVA historisé**)
- [ ] Paiement : `paiement` + `paiement_affectation` (un paiement → plusieurs factures, partiel possible)
- [ ] Stock : `stock` (produit, magasin, qté disponible, qté quarantaine) · `mouvement_stock` (type, qté, **document d'origine**, utilisateur, date)
- [ ] `quarantaine` (produit, qté, BR, motif, échéance remplacement, état)
- [ ] `reclamation` (BC ligne, destinataire, objet, message, commentaire, date envoi, statut)
- [ ] `audit_log` (horodatage, utilisateur, action, type doc, id doc, ancien état, nouvel état, motif)

## 3. Machines à états (côté serveur, transitions interdites = exception)

- [ ] **DA** : BROUILLON → SOUMIS → VALIDEE_FINANCE | REJETEE → (DISPATCHEE_CLOSE si stock) | EN_CONSULTATION → FOURNISSEUR_CHOISI → APPROUVEE_DG | REJETEE → COMMANDEE → RECEPTIONNEE → TERMINEE
- [ ] **BC** : BROUILLON → APPROUVE → ENVOYE → RECEPTION_PARTIELLE → RECEPTIONNE → CLOTURE ; modification après approbation = **nouvelle version (avenant)** + revalidation
- [ ] **Réception (BR)** : BROUILLON → VALIDE (une seule fois)
- [ ] **RAL** : OUVERT → PARTIELLEMENT_LIVRE → SOLDE | CLOTURE
- [ ] **BRT** : A_RETOURNER → RETOURNE → (AVOIR_RECU)
- [ ] **Quarantaine** : EN_QUARANTAINE → REMPLACE | LIBEREE (après échéance) | RETOURNEE | REBUTEE
- [ ] **Facture** : validation SAISIE → BLOQUEE | VALIDEE | REJETEE ; règlement A_PAYER → PARTIELLEMENT_PAYEE → SOLDEE (distinguer validation et règlement)
- [ ] Classe utilitaire unique de transition qui vérifie l'état source, le rôle, écrit `audit_log`

## 4. Fonctionnalités, dans l'ordre du flux

### 4.1 Authentification, espaces par rôle & paramétrage
- [ ] Login Spring Security (form login, mots de passe BCrypt), un utilisateur de démo par rôle dans le seed
- [ ] Après connexion, rediriger vers l'espace du rôle (`AuthenticationSuccessHandler`) :
  DIRECTION_IT → `/espace/it`, CHEF_COMPTABLE & DIRECTION_FINANCIERE → `/espace/finance`,
  RESP_ACHAT → `/espace/achat`, MAGASINIER → `/espace/magasin`, DIRECTION_GENERALE → `/espace/direction`, ADMIN → `/espace/admin`
- [ ] Menu par rôle : reprendre la table `ROLES` de `static/js/layout.js` dans le fragment Thymeleaf (`sec:authorize`) ;
      la rubrique « Demandes d'achat » (`MENU_COMMUN`) est affichée pour **tous** les utilisateurs
- [ ] Liste des DA : onglets « Mes demandes » / « Ma direction » / « Toutes les directions » (Achat, Finance, DG)
- [ ] Contrôle d'accès **côté serveur** (`requestMatchers` / `@PreAuthorize`) selon la matrice page × rôle de `layout.js` (champs `menu` + `extra`)
- [ ] Boutons réservés (`data-roles` dans la maquette) → `sec:authorize` + vérification dans le service
  (ex. validation ≤ 100 000 Ar : Chef comptable seulement ; > 100 000 Ar : Direction Financière)
- [ ] Supprimer le sélecteur « Changer de rôle (démo) » de la maquette
- [ ] CRUD fournisseurs, produits, directions/centres de coût, budgets, utilisateurs/rôles
- [ ] Écran seuils de validation (Finance + hiérarchique N1/N2/N3, cumulatif) et paramètres (nb pro-formas, tolérances)

### 4.2 Demande d'achat (étape 1)
- [ ] Création DA (en-tête + lignes), brouillon, soumission — ouverte à toutes les directions ; direction reprise de l'utilisateur
- [ ] Type « matière première » réservé à la Direction Achats
- [ ] Validation N1 par le directeur de la direction demandeuse (ex. Directeur IT)
- [ ] Liste filtrable (statut, direction) + détail avec étapes d'approbation et historique

### 4.3 Validation budgétaire Finance (étape 2)
- [ ] Déterminer le rôle validateur selon le montant et `seuil_validation` (ex. ≤ 100 000 Ar → Chef comptable, sinon Direction Financière)
- [ ] Vérifier la disponibilité du budget du centre de coût
- [ ] Interdire **créateur = approbateur** (contrôle serveur)
- [ ] Approuver / rejeter avec **motif obligatoire**, enregistrer `approval_step`

### 4.4 Vérification stock & dispatch (étape 3)
- [ ] Comparer qté demandée / stock disponible
- [ ] Dispatch total → mouvement SORTIE lié à la DA, DA close
- [ ] Dispatch partiel + achat du reste
- [ ] Sinon passage EN_CONSULTATION (distinguer achat matière première / hors matière)

### 4.5 Consultation fournisseurs & pro-formas (étape 4)
- [ ] Saisie pro-forma (prix, délai livraison, délai paiement, TVA, qualité, conditions, pièce jointe)
- [ ] Bloquer le passage à la comparaison tant que < N pro-formas (N paramétrable, défaut 3)

### 4.6 Comparaison & choix (étape 5)
- [ ] Classement multi-critères ordonné (prix/marge — Finance, délai livraison/disponibilité — direction demandeuse, délai paiement, qualité) : départage critère par critère
- [ ] Avantages / inconvénients de chaque fournisseur + écart sur le montant total
- [ ] Choix + justification, envoi en approbation

### 4.7 Approbation DG (étape 6)
- [ ] Niveaux N1 ≤ 1 M, N2 ≤ 5 M, N3 au-delà (configurables, cumulatifs ou non)
- [ ] DG : approuver / rejeter / déléguer aux niveaux inférieurs

### 4.8 Bon de commande (étape 7)
- [ ] Générer le BC depuis la DA approuvée + pro-forma retenue (conserver l'origine des lignes)
- [ ] Calcul HT / TVA / TTC ; **aucun impact stock** à ce stade (engagement budget uniquement)
- [ ] Avenant = nouvelle version + nouvelle validation
- [ ] Impression PDF du BC (optionnel)

### 4.9 Réception BL / BR, BRT, RAL, quarantaine (étape 8)
- [ ] Saisie BL fournisseur + BR ligne par ligne (reçu / accepté / refusé / quarantaine + motif)
- [ ] Contrôle : reçu = accepté + refusé + quarantaine ; cumul accepté ≤ qté BC (surplus → refusé/BRT)
- [ ] Génération automatique :
  - [ ] **BRT** si refus (défectueux, pas neuf, surplus…)
  - [ ] **RAL** si livré < commandé, ou articles refusés à remplacer
  - [ ] **BRT + RAL** ensemble (ex. 10 flash disk : 8 OK, 2 défectueux)
- [ ] Validation BR → mouvement ENTRÉE **une seule fois** pour la qté acceptée ; quarantaine en stock séparé
- [ ] Quarantaine « non conforme mais acceptable » avec échéance (ex. 1 T sucre roux, 1 mois) → libération possible après échéance
- [ ] Réception des reliquats (RAL) sur un BR suivant ; clôture manuelle d'un reliquat

### 4.10 Réclamation fournisseur (étape 10)
- [ ] Bouton « Déclarer réclamation » sur chaque ligne de BC
- [ ] Formulaire prérempli (qté commandée/reçue/non conforme, motif, BRT/RAL liés) + commentaire
- [ ] Envoi par mail à l'adresse du fournisseur (`JavaMailSender`) + historisation

### 4.11 Facture & rapprochement à 3 pièces (étape 9)
- [ ] Refuser une facture s'il n'y a **aucun BR validé** pour le BC
- [ ] Anti-doublon (fournisseur + n° facture)
- [ ] Rapprochement ligne par ligne BC ↔ qté acceptée ↔ facture ; suivre les **quantités déjà facturées**
- [ ] Tolérances prix/qté ; hors seuil → facture **BLOQUÉE**
- [ ] Ne payer que les quantités acceptées (ex. 55 acceptées, facture 60 → bloquer 5)
- [ ] Finance : résoudre le litige / autoriser exception motivée / demander un avoir

### 4.12 Paiement
- [ ] Paiement partiel, affectation à plusieurs factures, statuts À payer / Partiellement payée / Soldée
- [ ] Mise à jour budget consommé

### 4.13 Clôture (étape 11)
- [ ] Le Resp. Achat marque la DA **TERMINÉE** (seulement si BC réceptionné, RAL soldés/clôturés, factures soldées)

### 4.14 Transverse
- [ ] Journal d'audit consultable et filtrable
- [ ] Tableau de bord (KPI : DA à valider, consultations, BC à réceptionner, factures bloquées)
- [ ] Numérotation automatique des documents (DA-AAAA-NNNN, BC-, BR-, BRT-, RAL-)
- [ ] Gestion des erreurs métier (messages clairs dans les vues)

## 5. Tests

- [ ] Tests unitaires des services : seuils de validation, classement fournisseurs, génération BRT/RAL, rapprochement
- [ ] Scénarios du cours :
  - [ ] 100 unités à 10 000 Ar vs 9 500 Ar avec délai plus long
  - [ ] BC 100, reçu 60 dont 5 refusés → 55 disponibles, reliquat 45
  - [ ] 55 acceptées, facture de 60 → 5 bloquées ; 55 × 10 000 = 550 000 HT, TVA 20 % = 110 000
  - [ ] 10 flash disk : 8 OK + 2 défectueux → BRT 2 + RAL 2
  - [ ] 5 T sucre : 4 T blanc + 1 T roux en quarantaine 1 mois
- [ ] Test : un BR validé n'augmente le stock qu'une fois (double soumission)
- [ ] Test : créateur ≠ approbateur

## 6. Plus tard (hors périmètre actuel)

- [ ] Module Ventes : devis → commande → réservation → livraison → facture → encaissement
- [ ] Stocks : transfert, rebut, ajustement ; Inventaire : comptage → rapprochement → approbation → mouvement correctif
