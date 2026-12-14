# Règles de gestion — Gestion des Achats

Ce document liste les règles métier appliquées par l'application. Elles sont toutes vérifiées **côté serveur**,
dans les services (`src/main/java/com/gestionachats/service`) : un utilisateur ne peut pas les contourner
depuis le navigateur. Une règle non respectée bloque l'action et affiche un message d'erreur.

Le workflow global est décrit dans le [README](README.md).

---

## RG 0 — Règles générales

| Code | Règle |
|---|---|
| RG-0.1 | Chaque action est réservée à un ou plusieurs rôles (contrôle par URL avec Spring Security, puis vérification dans le service). |
| RG-0.2 | **Séparation des tâches** : le créateur d'une demande ne peut ni la valider (budget) ni l'approuver (hiérarchie). |
| RG-0.3 | Chaque changement d'état est inscrit au **journal d'audit** : date, utilisateur, action, document, ancien état, nouvel état, motif. |
| RG-0.4 | Un **motif est obligatoire** pour tout rejet (budget, approbation, facture) et pour toute exception accordée sur une facture. |
| RG-0.5 | Une action n'est possible que si le document est **dans le bon statut** (par exemple, on ne commande pas une DA non approuvée). |
| RG-0.6 | Les documents sont numérotés automatiquement par type et par année : `DA-2026-0001`, `BC-…`, `BR-…`, `BRT-…`, `RAL-…`. |
| RG-0.7 | Les seuils de validation, le nombre minimum de pro-formas et la tolérance de prix sont des **paramètres** modifiables par l'administrateur et la Direction financière. Chaque modification est auditée. |

---

## RG 1 — Demande d'achat (DA)

| Code | Règle |
|---|---|
| RG-1.1 | Toute personne connectée peut créer une DA, quelle que soit sa direction. |
| RG-1.2 | La **direction demandeuse** est obligatoire ; par défaut, c'est celle du créateur. |
| RG-1.3 | Une DA contient **au moins une ligne** (produit et quantité). |
| RG-1.4 | La date souhaitée ne peut pas être dans le passé. |
| RG-1.5 | Les **matières premières** ne peuvent être demandées que par le Responsable achat (Direction Achats). |
| RG-1.6 | Une DA en **brouillon** peut être modifiée, soumise ou supprimée, et **uniquement par son créateur**. Après soumission, elle n'est plus modifiable. |
| RG-1.7 | Un utilisateur voit les DA de sa direction. Achat, Finance, DG, Magasin et Admin voient toutes les DA. |

---

## RG 2 — Validation budgétaire

| Code | Règle |
|---|---|
| RG-2.1 | Le validateur dépend du **montant estimé** de la DA : **≤ 100 000 Ar → Chef comptable** ; **au-delà → Direction financière**. |
| RG-2.2 | Le budget de l'année de la direction demandeuse doit couvrir le montant : sinon, la validation est refusée. |
| RG-2.3 | Le créateur de la DA ne peut pas la valider (RG-0.2). |
| RG-2.4 | Résultat : DA `VALIDEE_FINANCE`, ou `REJETEE` avec un motif. |

**Budget** : disponible = alloué − engagé. Le budget est **engagé** à la création du bon de commande et **consommé** à chaque paiement.

---

## RG 3 — Vérification du stock

| Code | Règle |
|---|---|
| RG-3.1 | Avant tout achat, le Responsable achat vérifie si les produits demandés sont disponibles en stock. |
| RG-3.2 | **Dispatch** : la quantité servie est le minimum entre la quantité demandée et le stock disponible. Chaque sortie crée un mouvement de stock lié à la DA. |
| RG-3.3 | Si toutes les lignes sont servies, la DA passe en `DISPATCHEE` et s'arrête là. |
| RG-3.4 | Sinon, seule la **quantité restante** est achetée (lancement de l'achat → `EN_CONSULTATION`). |
| RG-3.5 | Une sortie de stock est impossible si le stock disponible est insuffisant. |

---

## RG 4 — Consultation et choix du fournisseur

| Code | Règle |
|---|---|
| RG-4.1 | **Au moins 3 pro-formas** (paramétrable) sont nécessaires pour comparer et choisir un fournisseur. |
| RG-4.2 | Une seule pro-forma par fournisseur pour une même DA. |
| RG-4.3 | Chaque ligne de la pro-forma doit avoir un prix unitaire. |
| RG-4.4 | Les offres sont classées selon des **critères ordonnés** : prix total, délai de livraison, délai de paiement, qualité. Le critère 1 départage d'abord, puis le 2, puis le 3. |
| RG-4.5 | Critères par défaut : prix → délai de livraison → délai de paiement. Pour une **DA urgente** : délai de livraison → prix → délai de paiement. |
| RG-4.6 | Le choix du fournisseur peut être justifié (par exemple « même prix, livraison plus rapide »). La DA passe alors `EN_APPROBATION`. |

---

## RG 5 — Approbation hiérarchique

| Code | Règle |
|---|---|
| RG-5.1 | Le niveau requis dépend du **montant TTC de la pro-forma retenue** : **N1 ≤ 1 000 000 Ar** · **N2 ≤ 5 000 000 Ar** · **N3 au-delà**. |
| RG-5.2 | Les niveaux sont **cumulatifs** : une DA de niveau N3 doit être validée par N1, puis N2, puis N3. |
| RG-5.3 | N1 = **Directeur de la direction demandeuse** · N2 = **Direction financière** · N3 = **Direction générale**. |
| RG-5.4 | Le demandeur ne peut pas approuver sa propre DA (RG-0.2). |
| RG-5.5 | La **Direction générale** peut approuver ou rejeter directement, sans attendre les niveaux inférieurs. |
| RG-5.6 | Un rejet à n'importe quel niveau rend la DA `REJETEE` (motif obligatoire). Quand le dernier niveau requis est validé, la DA est `APPROUVEE`. |

---

## RG 6 — Bon de commande (BC)

| Code | Règle |
|---|---|
| RG-6.1 | Un BC ne se crée qu'à partir d'une DA `APPROUVEE`. Le fournisseur, les prix et le délai de paiement sont repris de la **pro-forma retenue**. |
| RG-6.2 | Chaque ligne du BC garde le lien vers la ligne de DA d'origine. Les quantités sont celles qui restent à acheter après le dispatch. |
| RG-6.3 | La date de livraison prévue doit être aujourd'hui ou plus tard. |
| RG-6.4 | Le montant TTC du BC est **engagé** sur le budget de la direction. Création refusée si le budget disponible est insuffisant. |
| RG-6.5 | Le BC **ne crée aucun stock** : le stock ne change qu'à la réception. |
| RG-6.6 | La DA passe `COMMANDEE` et le BC `ENVOYE`. |

---

## RG 7 — Réception (BL / BR / BRT / RAL)

| Code | Règle |
|---|---|
| RG-7.1 | Une réception n'est possible que pour un BC `ENVOYE` ou en `RECEPTION_PARTIELLE`. Le **numéro de BL** du fournisseur est obligatoire. |
| RG-7.2 | Pour chaque ligne : **reçu = accepté + refusé + quarantaine**, et aucune quantité négative. |
| RG-7.3 | **Accepté + quarantaine ≤ reste à livrer**. Un surplus doit être refusé. |
| RG-7.4 | Un motif est obligatoire pour tout refus ou toute mise en quarantaine. |
| RG-7.5 | Seule la quantité **acceptée** entre en stock disponible, **une seule fois**, à la validation du bon de réception (BR). |
| RG-7.6 | En cas de refus, un **bon de retour (BRT)** est généré et le retour fournisseur est tracé dans les mouvements. |
| RG-7.7 | S'il reste des quantités à livrer, un **reste à livrer (RAL)** est généré. À chaque nouvelle réception, le RAL est **recalculé** : l'ancien est fermé, un nouveau est ouvert si besoin. |
| RG-7.8 | Reste à livrer = commandé − accepté − en quarantaine. Quand il est nul partout, le BC passe `RECEPTIONNE` et la DA `RECEPTIONNEE`. Sinon le BC est en `RECEPTION_PARTIELLE`. |

### Quarantaine

| Code | Règle |
|---|---|
| RG-7.9 | La quarantaine concerne un produit **non conforme mais acceptable** (par exemple du sucre roux livré au lieu du sucre blanc). Il est stocké à part, avec une **échéance de remplacement** obligatoire. |
| RG-7.10 | **Libération** vers le stock disponible : possible seulement **à partir de l'échéance**. La quantité est alors considérée comme acceptée. |
| RG-7.11 | **Retour au fournisseur** : génère un BRT. La quantité redevient à livrer, et le BC (et la DA) repassent en réception partielle. |
| RG-7.12 | Un lot déjà libéré ou retourné ne peut plus être traité. |

---

## RG 8 — Réclamation fournisseur

| Code | Règle |
|---|---|
| RG-8.1 | Chaque ligne de BC déjà reçue a un bouton de réclamation. Le formulaire est **prérempli** à partir de ce qui a été reçu (quantités non conformes ou manquantes, n° de BL). |
| RG-8.2 | Le message est obligatoire. Un commentaire interne peut être ajouté. |
| RG-8.3 | La réclamation est enregistrée, auditée, puis **envoyée par mail** (SMTP) à l'adresse du fournisseur. Si l'envoi échoue, elle reste enregistrée et peut être envoyée depuis la messagerie de l'utilisateur. |

---

## RG 9 — Facture et rapprochement à trois pièces

| Code | Règle |
|---|---|
| RG-9.1 | Une facture est **refusée s'il n'existe aucun bon de réception** pour le BC. |
| RG-9.2 | **Anti-doublon** : le couple fournisseur + numéro de facture est unique (sans tenir compte des majuscules). |
| RG-9.3 | Rapprochement **BC, BR et facture**, ligne par ligne : la quantité facturée doit être **≤ quantité acceptée non encore facturée**, et le prix facturé doit rester dans la **tolérance de ± 2 %** (paramétrable) du prix du BC. |
| RG-9.4 | Facture conforme : statut `A_PAYER`, montant à payer = total TTC de la facture. |
| RG-9.5 | Facture avec un écart : statut `BLOQUEE`, en attente d'une décision de la Finance. |
| RG-9.6 | Décisions possibles (DF ou Chef comptable) : **payer uniquement les quantités acceptées**, au prix le plus bas entre facture et BC ; **exception motivée** : payer le montant facturé ; **rejet motivé** : demande d'avoir au fournisseur. |
| RG-9.7 | Les quantités payées sont comptées comme facturées : elles ne peuvent pas être facturées une seconde fois. |

---

## RG 10 — Paiement et clôture

| Code | Règle |
|---|---|
| RG-10.1 | Seule une facture `A_PAYER` ou `PARTIELLEMENT_PAYEE` peut être payée, par la DF ou le Chef comptable. |
| RG-10.2 | Les paiements peuvent être **partiels**. Le montant doit être > 0 et ≤ reste à payer. |
| RG-10.3 | Chaque paiement **consomme** le budget de la direction demandeuse. |
| RG-10.4 | Reste à payer nul : la facture est `SOLDEE`. Sinon, elle est `PARTIELLEMENT_PAYEE`. |
| RG-10.5 | La **clôture** (par le Responsable achat) n'est possible que si le BC est entièrement réceptionné, qu'il ne reste rien à facturer et que toutes ses factures sont soldées ou rejetées. Le BC passe alors `CLOTURE` et la DA `TERMINEE`. |

---

## Paramètres par défaut

| Paramètre | Valeur |
|---|---|
| Validation budgétaire | ≤ 100 000 Ar : Chef comptable · au-delà : Direction financière |
| Approbation | N1 ≤ 1 000 000 Ar · N2 ≤ 5 000 000 Ar · N3 au-delà |
| Nombre minimum de pro-formas | 3 |
| Tolérance de prix (facture / BC) | ± 2 % |
