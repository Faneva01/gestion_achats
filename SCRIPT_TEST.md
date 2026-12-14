# Script de test — flux normal complet

Ce script déroule un achat de bout en bout, de la demande jusqu'à la clôture, sans incident.
Il dure une dizaine de minutes.

- **Prérequis** : application lancée (voir [guide-lancement.txt](guide-lancement.txt)), base neuve.
- **Mot de passe** de tous les comptes : `1234`.
- **Se déconnecter** (bouton en haut à droite) avant chaque changement de compte.

**Cas testé** : la Direction IT a besoin de **10 câbles USB-C**, estimés à 15 000 Ar l'unité. Il n'y a pas de câble en stock.

Ce même scénario est automatisé dans `src/test/java/com/gestionachats/controller/FluxCompletTest.java` :
```bash
./mvnw test -Dtest=FluxCompletTest
```

---

## Étape 1 — Créer la demande d'achat

**Compte** : `paul@societe.mg` (demandeur, Direction IT)

1. Menu **Nouvelle demande**.
2. Direction demandeuse : *Direction IT* · Type : *Hors matière première* · Justification : *Câbles pour la salle de réunion*.
3. Ligne : produit *Câble USB-C*, quantité `10`, prix estimé `15000`.
4. Cliquer **Soumettre**.

**Résultat attendu** : la demande `DA-2026-0001` est au statut **Soumise**, pour un montant estimé de 150 000 Ar.

---

## Étape 2 — Validation budgétaire

**Compte** : `lalao@societe.mg` (Direction financière)

Le montant (150 000 Ar) dépasse 100 000 Ar : c'est donc la DF qui valide, pas le Chef comptable.

1. Menu **Validation budgétaire**.
2. Sur la ligne `DA-2026-0001`, cliquer **Valider**.

**Résultat attendu** : la demande passe **Validée budget**.

> Contrôle possible : avec `hery@societe.mg` (Chef comptable), le bouton est bloqué, avec le message « Réservé au rôle Direction Financière ».

---

## Étape 3 — Vérification du stock

**Compte** : `jean@societe.mg` (Responsable achat)

1. Menu **Vérification stock** : le stock de câbles USB-C est à 0.
2. Cliquer **Lancer l'achat du reste**.

**Résultat attendu** : la demande passe **Consultation fournisseurs**.

---

## Étape 4 — Pro-formas et choix du fournisseur

**Compte** : `jean@societe.mg`

1. Menu **Pro-formas & comparaison**, puis le bouton **Pro-formas** de la demande.
2. Saisir 3 pro-formas, une à la fois, en cliquant **Enregistrer la pro-forma** :

   | Fournisseur | N° | Prix unitaire | Livraison (j) | Paiement (j) | Qualité |
   |---|---|---|---|---|---|
   | SOMACOU | PF-SOMACOU | 15 000 | 10 | 30 | 4 |
   | SIRAMA | PF-SIRAMA | 14 500 | 5 | 30 | 4 |
   | DISTRIMAD | PF-DISTRIMAD | 16 000 | 3 | 30 | 4 |

3. Revenir à **Pro-formas & comparaison** et cliquer **Comparer**.
4. Vérifier le classement : **SIRAMA est 1ʳᵉ**, avec l'avantage « Meilleur prix ».
5. Fournisseur retenu : *SIRAMA* · Justification : *Meilleur prix*. Cliquer **Valider le choix**.

**Résultat attendu** : la demande passe **En approbation**. Montant TTC : 10 × 14 500 + 20 % TVA = **174 000 Ar**, soit le niveau **N1** seulement.

> Contrôle possible : avec seulement 2 pro-formas, le bouton **Comparer** n'apparaît pas.

---

## Étape 5 — Approbation N1

**Compte** : `fara@societe.mg` (Directeur de la Direction IT)

1. Menu **Approbations**.
2. Sur `DA-2026-0001`, cliquer **Valider N1**.

**Résultat attendu** : la demande passe **Approuvée**.

---

## Étape 6 — Bon de commande

**Compte** : `jean@societe.mg`

1. Menu **Bons de commande**. Dans le cadre « DA approuvées à commander », cliquer **Créer le BC**.
2. Vérifier : fournisseur *SIRAMA*, total TTC *174 000 Ar*. Laisser la date de livraison proposée.
3. Cliquer **Créer le BC**.

**Résultat attendu** :
- BC `BC-2026-0001` au statut **Envoyé** ;
- demande **Commandée** ;
- menu **Budgets** : le montant engagé de la Direction IT a augmenté de 174 000 Ar.

---

## Étape 7 — Réception

**Compte** : `tiana@societe.mg` (Magasinier)

1. Menu **Réceptions**. Sur `BC-2026-0001`, cliquer **Réceptionner**.
2. N° BL : `BL-SIR-001`. Ligne câble : sur BL `10`, reçu `10`, accepté `10`, refusé `0`, quarantaine `0`.
3. Cliquer **Valider la réception**.

**Résultat attendu** :
- bon de réception `BR-2026-0001` créé, sans BRT ni reste à livrer ;
- BC **Réceptionné**, demande **Réceptionnée** ;
- menu **État du stock** : 10 câbles USB-C disponibles ;
- menu **Mouvements** : une entrée de 10, liée au BR.

---

## Étape 8 — Facture et rapprochement

**Compte** : `jean@societe.mg`

1. Menu **Factures**. Sur `BC-2026-0001`, cliquer **Saisir la facture**.
2. N° facture : `FA-SIR-001` · quantité `10` · prix unitaire `14500`.
3. Cliquer **Enregistrer et rapprocher**.

**Résultat attendu** : la ligne est **Conforme** (BC, BR et facture concordent) et la facture passe **À payer**, pour 174 000 Ar.

> Contrôle possible : saisir de nouveau `FA-SIR-001` affiche l'erreur « Doublon ».

---

## Étape 9 — Paiement

**Compte** : `hery@societe.mg` (Chef comptable)

1. Menu **Factures**, ouvrir `FA-SIR-001`.
2. Paiement 1 : montant `100000`, mode *Virement*. Cliquer **Payer**. La facture passe **Partiellement payée**, avec un reste de 74 000 Ar.
3. Paiement 2 : montant `74000`. Cliquer **Payer**.

**Résultat attendu** : la facture passe **Soldée**. Menu **Budgets** : le montant consommé de la Direction IT a augmenté de 174 000 Ar.

---

## Étape 10 — Clôture

**Compte** : `jean@societe.mg`

1. Menu **Bons de commande**, ouvrir `BC-2026-0001`.
2. Cliquer **Clôturer et marquer la DA terminée**.

**Résultat attendu** : BC **Clôturé**, demande **Terminée**. Sur le détail de la demande, toutes les étapes du workflow sont vertes et l'historique liste chaque action.

---

## Vérification finale

**Compte** : `admin@societe.mg` ou `mamy@societe.mg`

Menu **Journal d'audit**, rechercher `DA-2026-0001`. Chaque transition doit apparaître avec la date, l'utilisateur, l'ancien et le nouvel état.

| # | Étape | Compte | Statut de la DA après l'étape |
|---|---|---|---|
| 1 | Demande | paul | Soumise |
| 2 | Budget | lalao | Validée budget |
| 3 | Stock | jean | Consultation fournisseurs |
| 4 | Pro-formas et choix | jean | En approbation |
| 5 | Approbation N1 | fara | Approuvée |
| 6 | Bon de commande | jean | Commandée |
| 7 | Réception | tiana | Réceptionnée |
| 8 | Facture | jean | Réceptionnée (facture à payer) |
| 9 | Paiement | hery | Réceptionnée (facture soldée) |
| 10 | Clôture | jean | **Terminée** |
