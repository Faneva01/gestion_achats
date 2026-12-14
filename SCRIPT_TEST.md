# Script de test — flux complet

Ce script suit le workflow global du [README](README.md), de la demande jusqu'à la clôture. Un seul achat passe par
toutes les branches : stock partiel, approbation N1 puis N2, refus avec bon de retour et réclamation, quarantaine,
reste à livrer, facture bloquée puis décision Finance, paiements partiels. Deux scénarios courts couvrent ensuite
les sorties « rejet budgétaire » et « servie par le stock ». Comptez 20 à 25 minutes.

- **Prérequis** : application lancée (voir [guide-lancement.txt](guide-lancement.txt)), base neuve.
- **Mot de passe** de tous les comptes : `1234`.
- **Se déconnecter** (bouton en haut à droite) avant chaque changement de compte.
- **Mails** : laisser l'envoi désactivé (réglage par défaut). S'il est activé, remplacer le destinataire de la
  réclamation par votre propre adresse : les adresses des fournisseurs de démo pourraient exister.

**Cas testé** : la Direction IT a besoin de **10 flash disks** (30 000 Ar estimés l'unité) et de **2 écrans 24 pouces**
(600 000 Ar estimés l'unité). Le stock contient 4 flash disks et aucun écran.

Le même scénario est automatisé dans `src/test/java/com/gestionachats/controller/FluxCompletTest.java` :
```bash
./mvnw test -Dtest=FluxCompletTest
```

---

## Étape 1 — Demande d'achat

**Compte** : `paul@societe.mg` (demandeur, Direction IT)

1. Menu **Nouvelle demande**.
2. Direction demandeuse : *Direction IT* · Type : *Hors matière première* · Justification : *Équipement des nouveaux postes*.
3. Ligne 1 : *Flash disk 32 Go*, quantité `10`, prix estimé `30000`.
4. Ajouter une ligne. Ligne 2 : *Écran 24 pouces*, quantité `2`, prix estimé `600000`.
5. Cliquer **Soumettre**.

**Résultat attendu** : la demande `DA-2026-0001` est **Soumise**, pour un montant estimé de 1 500 000 Ar.

> Contrôle possible : le type *Matière première* est refusé, car il est réservé au Responsable achat.

---

## Étape 2 — Validation budgétaire

Le montant dépasse 100 000 Ar : c'est la Direction financière qui valide, pas le Chef comptable.

1. **Compte** `hery@societe.mg` (Chef comptable), menu **Validation budgétaire** : la ligne `DA-2026-0001` est
   bloquée, avec le message « Réservé au rôle Direction Financière ».
2. **Compte** `lalao@societe.mg` (Direction financière), menu **Validation budgétaire** : sur `DA-2026-0001`,
   cliquer **Valider**.

**Résultat attendu** : la demande passe **Validée budget**.

---

## Étape 3 — Vérification du stock

**Compte** : `jean@societe.mg` (Responsable achat)

1. Menu **Vérification stock** : 4 flash disks sont disponibles, aucun écran.
2. Cliquer **Dispatcher le disponible** : les 4 flash disks sortent du stock pour la demande.
3. Cliquer **Lancer l'achat du reste**.

**Résultat attendu** :
- la demande passe **Consultation fournisseurs** ;
- il reste à acheter **6 flash disks et 2 écrans** ;
- menu **État du stock** : 0 flash disk.

---

## Étape 4 — Consultation : pro-formas et choix du fournisseur

**Compte** : `jean@societe.mg`

1. Menu **Pro-formas & comparaison**, puis le bouton **Pro-formas** de la demande.
2. Saisir 3 pro-formas, une à la fois, en cliquant **Enregistrer la pro-forma** :

   | Fournisseur | N° | Prix flash disk | Prix écran | Livraison (j) | Paiement (j) | Qualité |
   |---|---|---|---|---|---|---|
   | SOMACOU | PF-SOMACOU | 29 000 | 620 000 | 10 | 30 | 4 |
   | SIRAMA | PF-SIRAMA | 28 000 | 580 000 | 5 | 30 | 4 |
   | DISTRIMAD | PF-DISTRIMAD | 31 000 | 600 000 | 3 | 30 | 4 |

3. Revenir à **Pro-formas & comparaison** et cliquer **Comparer** : **SIRAMA est 1ʳᵉ** sur le prix.
4. Fournisseur retenu : *SIRAMA* · Justification : *Meilleur prix*. Cliquer **Valider le choix**.

**Résultat attendu** : la demande passe **En approbation**. Montant TTC : (6 × 28 000 + 2 × 580 000) + 20 % TVA
= **1 593 600 Ar**. Il dépasse 1 000 000 Ar, donc les niveaux **N1 puis N2** sont requis.

> Contrôle possible : avec seulement 2 pro-formas, le bouton **Comparer** n'apparaît pas.

---

## Étape 5 — Approbation N1 puis N2

Les niveaux sont cumulatifs : le N2 n'est possible qu'après le N1.

1. **Compte** `fara@societe.mg` (Directeur de la Direction IT), menu **Approbations** : sur `DA-2026-0001`,
   cliquer **Valider N1**. La demande reste **En approbation**.
2. **Compte** `lalao@societe.mg` (Direction financière), menu **Approbations** : cliquer **Valider N2**.

**Résultat attendu** : la demande passe **Approuvée**.

> Contrôles possibles :
> - avant l'étape 5.1, Lalao ne peut pas valider : le N1 doit d'abord être validé par le directeur ;
> - Paul, le demandeur, ne peut jamais approuver sa propre demande.

---

## Étape 6 — Bon de commande

**Compte** : `jean@societe.mg`

1. Menu **Bons de commande**. Dans le cadre « DA approuvées à commander », cliquer **Créer le BC**.
2. Vérifier : fournisseur *SIRAMA*, 6 flash disks et 2 écrans, total TTC *1 593 600 Ar*.
3. Cliquer **Créer le BC**.

**Résultat attendu** :
- BC `BC-2026-0001` **Envoyé**, demande **Commandée** ;
- menu **Budgets** : le montant engagé de la Direction IT augmente de 1 593 600 Ar ;
- le stock ne change pas : un BC ne crée aucun stock.

---

## Étape 7 — Réception, retour, réclamation, quarantaine et reste à livrer

### 7.1 Première livraison, incomplète et avec des défauts

**Compte** : `tiana@societe.mg` (Magasinier)

1. Menu **Réceptions**. Sur `BC-2026-0001`, cliquer **Réceptionner**.
2. N° BL : `BL-SIR-001`. Saisir :

   | Produit | Sur BL | Reçu réel | Accepté | Refusé | Quarantaine | Motif / échéance |
   |---|---|---|---|---|---|---|
   | Flash disk 32 Go | 6 | 6 | 4 | 2 | 0 | *Défectueux* |
   | Écran 24 pouces | 2 | 1 | 0 | 0 | 1 | *Non conforme mais acceptable*, échéance : **aujourd'hui** |

3. Cliquer **Valider la réception**.

**Résultat attendu** :
- bon de réception `BR-2026-0001`, avec un bon de retour **BRT** (2 flash disks refusés) et un reste à livrer **RAL**
  (2 flash disks et 1 écran) ;
- BC **Réception partielle**, demande toujours **Commandée** ;
- menu **État du stock** : 4 flash disks ; l'écran est en quarantaine, pas dans le stock disponible.

> Contrôle possible : saisir reçu `6` avec accepté `4` et refusé `0` affiche l'erreur
> « Reçu = accepté + refusé + quarantaine n'est pas respecté ».

### 7.2 Réclamation au fournisseur

**Compte** : `jean@societe.mg`

1. Menu **Bons de commande**, ouvrir `BC-2026-0001`.
2. Sur la ligne *Flash disk 32 Go*, cliquer **Réclamation** : le formulaire est prérempli (fournisseur, quantité refusée,
   motif, message).
3. Cliquer **Enregistrer et envoyer par mail**.

**Résultat attendu** : la réclamation apparaît dans le menu **Réclamations**. Avec l'envoi des mails désactivé,
l'application indique que le mail n'a pas été envoyé : la réclamation est tout de même enregistrée.

### 7.3 Libération de la quarantaine

**Compte** : `tiana@societe.mg`

1. Menu **Quarantaine** : le lot d'1 écran est **En quarantaine**, échéance aujourd'hui.
2. Cliquer **Libérer**.

**Résultat attendu** : le lot passe **Libérée en stock** ; menu **État du stock** : 1 écran disponible.

> Variante possible : **Retourner** au lieu de Libérer génère un bon de retour, et l'écran s'ajoute au reste à livrer.
> La suite du script ne serait alors plus valable.

### 7.4 Deuxième livraison : le reste à livrer

**Compte** : `tiana@societe.mg`

1. Menu **Réceptions**. Sur `BC-2026-0001`, cliquer **Réceptionner** : seul le reste est proposé.
2. N° BL : `BL-SIR-002`. Flash disk : sur BL `2`, reçu `2`, accepté `2`. Écran : sur BL `1`, reçu `1`, accepté `1`.
3. Cliquer **Valider la réception**.

**Résultat attendu** :
- BC **Réceptionné**, demande **Réceptionnée**, le RAL est soldé ;
- menu **État du stock** : 6 flash disks et 2 écrans ;
- menu **Mouvements** : chaque entrée, sortie et retour est relié à son document (DA, BR, BRT).

---

## Étape 8 — Facture, rapprochement et décision Finance

### 8.1 Saisie d'une facture avec un écart

**Compte** : `jean@societe.mg`

1. Menu **Factures**. Sur `BC-2026-0001`, cliquer **Saisir la facture**.
2. N° facture : `FA-SIR-001`. Flash disk : quantité **`8`**, prix `28000`. Écran : quantité `2`, prix `580000`.
3. Cliquer **Enregistrer et rapprocher**.

**Résultat attendu** : la ligne flash disk affiche l'écart « Qté facturée > acceptée (+2) » ; la facture est
**Bloquée (écart)**.

> Contrôle possible : saisir de nouveau `FA-SIR-001` affiche l'erreur « Doublon ».

### 8.2 Décision Finance

**Compte** : `lalao@societe.mg` (ou `hery@societe.mg`)

1. Menu **Factures**, ouvrir `FA-SIR-001`.
2. Dans le cadre **Décision (Finance)**, choisir *Payer uniquement les quantités acceptées*. Cliquer **Valider**.

**Résultat attendu** : la facture passe **À payer**, pour 1 593 600 Ar (6 flash disks et 2 écrans, TVA comprise).

> Les autres décisions : *Autoriser une exception motivée* (paie le total facturé) ou *Rejeter la facture*.
> Toutes deux exigent un motif.

---

## Étape 9 — Paiement

**Compte** : `hery@societe.mg` (Chef comptable)

1. Menu **Factures**, ouvrir `FA-SIR-001`.
2. Paiement 1 : montant `1000000`, mode *Virement*. Cliquer **Payer**. La facture passe **Partiellement payée**,
   avec un reste de 593 600 Ar.
3. Paiement 2 : montant `593600`. Cliquer **Payer**.

**Résultat attendu** : la facture passe **Soldée**. Menu **Budgets** : le montant consommé de la Direction IT
augmente de 1 593 600 Ar.

---

## Étape 10 — Clôture

**Compte** : `jean@societe.mg`

1. Menu **Bons de commande**, ouvrir `BC-2026-0001`.
2. Cliquer **Clôturer et marquer la DA terminée**.

**Résultat attendu** : BC **Clôturé**, demande **Terminée**. Sur le détail de la demande, toutes les étapes du
workflow sont vertes et l'historique liste chaque action.

---

## Scénarios complémentaires

### A — Demande rejetée au budget

1. `paul@societe.mg` : nouvelle demande *Stylo bleu*, quantité `20`, prix `1000`, **Soumettre** (20 000 Ar).
2. `hery@societe.mg` : menu **Validation budgétaire**. Le montant est sous 100 000 Ar, le Chef comptable peut
   décider. Motif : *Achat non prioritaire*, cliquer **Rejeter**.

**Résultat attendu** : la demande est **Rejetée**, avec son motif dans l'historique.

### B — Demande entièrement servie par le stock

1. `paul@societe.mg` : nouvelle demande *Ramette papier A4*, quantité `5`, prix `20000`, **Soumettre** (100 000 Ar).
2. `hery@societe.mg` : menu **Validation budgétaire**, cliquer **Valider**.
3. `jean@societe.mg` : menu **Vérification stock**, cliquer **Dispatcher le disponible**.

**Résultat attendu** : la demande passe **Servie par le stock**, sans consultation ni commande. Le stock de ramettes
baisse de 5.

---

## Vérification finale

**Compte** : `admin@societe.mg` ou `mamy@societe.mg`

Menu **Journal d'audit**, rechercher `DA-2026-0001`, `BC-2026-0001` et `FA-SIR-001`. Chaque transition apparaît
avec la date, l'utilisateur, l'ancien état, le nouvel état et le motif.

| # | Étape | Compte(s) | Résultat |
|---|---|---|---|
| 1 | Demande | paul | DA Soumise |
| 2 | Budget | hery (bloqué), lalao | DA Validée budget |
| 3 | Stock | jean | 4 servis, achat du reste, DA en Consultation fournisseurs |
| 4 | Pro-formas et choix | jean | DA En approbation, N2 requis |
| 5 | Approbation | fara (N1), lalao (N2) | DA Approuvée |
| 6 | Bon de commande | jean | BC Envoyé, budget engagé |
| 7 | Réceptions | tiana, jean | BRT, réclamation, quarantaine libérée, RAL reçu, BC Réceptionné |
| 8 | Facture | jean, lalao | Bloquée, puis À payer (quantités acceptées) |
| 9 | Paiement | hery | Partiellement payée, puis Soldée, budget consommé |
| 10 | Clôture | jean | BC Clôturé, DA **Terminée** |
| A | Rejet budget | paul, hery | DA Rejetée |
| B | Servie par le stock | paul, hery, jean | DA Servie par le stock |
