# Gestion des Achats

Application web de gestion des achats d'une entreprise : de l'expression d'un besoin par une direction
jusqu'au paiement du fournisseur. Chaque étape est validée par le bon rôle, horodatée et tracée dans un
journal d'audit.

**Stack** : Spring Boot 4 · Java 21 · PostgreSQL · Thymeleaf · Spring Security

Lancer le projet : voir [guide-lancement.txt](guide-lancement.txt) · Comptes de démo : [comptes-demo.txt](comptes-demo.txt) · Règles métier : [REGLES_GESTION.md](REGLES_GESTION.md) · Script de test : [SCRIPT_TEST.md](SCRIPT_TEST.md)

---

## Workflow global

```mermaid
flowchart TD
    A([Besoin d'une direction]) --> B[1. Demande d'achat<br/><i>Demandeur</i>]
    B --> C{2. Validation budgétaire<br/><i>Chef comptable / DF</i>}
    C -- Rejet --> R([Demande rejetée])
    C -- OK --> D{3. Produit en stock ?<br/><i>Responsable achat</i>}
    D -- Oui, tout --> S([Servie par le stock])
    D -- Non / en partie --> E[4. Consultation : 3 pro-formas minimum<br/>comparaison et choix du fournisseur<br/><i>Responsable achat</i>]
    E --> F{5. Approbation N1 / N2 / N3<br/><i>Directeur · DF · DG</i>}
    F -- Rejet --> R
    F -- OK --> G[6. Bon de commande<br/>engagement du budget<br/><i>Responsable achat</i>]
    G --> H[7. Réception BL / BR<br/>accepté · refusé · quarantaine<br/><i>Magasinier</i>]
    H -- refus --> BRT[Bon de retour BRT<br/>+ réclamation par mail]
    H -- manque --> RAL[Reste à livrer RAL]
    RAL --> H
    H --> I{8. Facture et rapprochement<br/>BC, BR et facture<br/><i>Responsable achat</i>}
    I -- écart --> J{Décision Finance<br/><i>DF / Chef comptable</i>}
    J -- Rejet --> X([Facture rejetée])
    J -- Payer l'accepté / exception --> K
    I -- conforme --> K[9. Paiement, partiel possible<br/>consommation du budget<br/><i>DF / Chef comptable</i>]
    K --> L([10. Clôture : DA terminée<br/><i>Responsable achat</i>])
```

---

## Les étapes en détail

| # | Étape | Qui | Règles métier | Résultat |
|---|---|---|---|---|
| 1 | **Demande d'achat (DA)** | Tout utilisateur | Brouillon modifiable, puis soumission. Les matières premières sont réservées à la Direction Achats. | DA `SOUMISE` |
| 2 | **Validation budgétaire** | ≤ 100 000 Ar : Chef comptable · au-delà : Direction financière | Le créateur ne peut pas valider sa propre DA. Le budget de la direction doit suffire. Motif obligatoire en cas de rejet. | `VALIDEE_FINANCE` ou `REJETEE` |
| 3 | **Vérification du stock** | Responsable achat | Si le stock suffit, la DA est servie (sortie de stock). Sinon, seul le manquant est acheté. | `DISPATCHEE` ou `EN_CONSULTATION` |
| 4 | **Consultation fournisseurs** | Responsable achat | Au moins 3 pro-formas, une par fournisseur. Comparaison selon les critères choisis (prix, délai de livraison, délai de paiement, qualité). Choix justifié. | `EN_APPROBATION` |
| 5 | **Approbation hiérarchique** | N1 ≤ 1 M Ar : directeur de la direction · N2 ≤ 5 M : DF · N3 au-delà : DG | Niveaux **cumulatifs** (N1 puis N2 puis N3). Le demandeur ne peut pas approuver. La DG peut décider directement. | `APPROUVEE` ou `REJETEE` |
| 6 | **Bon de commande (BC)** | Responsable achat | Créé à partir de la pro-forma retenue. **Engage** le budget. Ne crée aucun stock. | DA `COMMANDEE`, BC `ENVOYE` |
| 7 | **Réception** | Magasinier / Responsable achat | Pour chaque ligne : reçu = accepté + refusé + quarantaine. Seul l'accepté entre en stock (une seule fois). Génère un **BRT** (refus) et un **RAL** (reste à livrer), recalculé à chaque livraison. Un lot en quarantaine est libéré après l'échéance ou retourné. Une **réclamation** préremplie peut être envoyée par mail au fournisseur. | BC `RECEPTION_PARTIELLE` / `RECEPTIONNE`, DA `RECEPTIONNEE` |
| 8 | **Facture et rapprochement** | Responsable achat (saisie), Finance (décision) | Refusée s'il n'y a aucun bon de réception. Anti-doublon : fournisseur + n° unique. Contrôle ligne par ligne : quantité facturée ≤ quantité acceptée, prix dans la tolérance (2 %). En cas d'écart, la facture est **bloquée** : la Finance paie l'accepté, accorde une exception motivée ou rejette. | `A_PAYER`, `BLOQUEE` ou `REJETEE` |
| 9 | **Paiement** | DF / Chef comptable | Paiements partiels possibles. Chaque paiement **consomme** le budget. | `PARTIELLEMENT_PAYEE` puis `SOLDEE` |
| 10 | **Clôture** | Responsable achat | Possible quand tout est réceptionné, facturé et soldé. | BC `CLOTURE`, DA `TERMINEE` |

---

## Cycle de vie des documents

**Demande d'achat**

```
BROUILLON → SOUMISE → VALIDEE_FINANCE → EN_CONSULTATION → EN_APPROBATION → APPROUVEE
          → COMMANDEE → RECEPTIONNEE → TERMINEE
Sorties possibles : REJETEE (budget ou approbation) · DISPATCHEE (servie par le stock)
```

**Bon de commande** : `ENVOYE → RECEPTION_PARTIELLE → RECEPTIONNE → CLOTURE`

**Quarantaine** : `EN_QUARANTAINE → LIBEREE` (après échéance) ou `RETOURNEE` (bon de retour)

**Facture** : `BLOQUEE` (écart) ou `A_PAYER → PARTIELLEMENT_PAYEE → SOLDEE` · `REJETEE`

**Budget d'une direction** : `alloué` → `engagé` au BC → `consommé` au paiement

---

## Rôles et espaces

Chaque utilisateur arrive dans l'espace de son rôle, avec son propre menu et un tableau de bord de ses tâches.

| Rôle | Espace | Responsabilités |
|---|---|---|
| Demandeur (toute direction) | `/espace/utilisateur` | Créer et suivre ses demandes d'achat |
| Directeur | `/espace/direction` | Approbation N1 des demandes de sa direction |
| Chef comptable | `/espace/finance` | Validation budgétaire ≤ 100 000 Ar, factures, paiements |
| Direction financière | `/espace/finance` | Validation budgétaire, approbation N2, factures, paiements, paramètres |
| Responsable achat | `/espace/achat` | Stock, consultations, bons de commande, factures, réclamations, clôture |
| Magasinier | `/espace/magasin` | Réceptions, stock, quarantaine |
| Direction générale | `/espace/direction-generale` | Approbation N3, suivi des budgets et des achats |
| Administrateur | `/espace/admin` | Utilisateurs, directions, référentiels, journal d'audit |

---

## Traçabilité et sécurité

- **Journal d'audit** : chaque transition enregistre qui, quand, l'ancien état, le nouvel état et le motif.
- **Mouvements de stock** : chacun est relié à son document d'origine (BR, BRT, DA).
- **Contrôles côté serveur** : rôle requis par URL (Spring Security) et règles vérifiées dans les services.
- **Mots de passe** chiffrés en BCrypt. Les identifiants SMTP restent hors du dépôt (`~/.gestionachats/mail.properties`).

---

## Structure du projet

```
src/main/java/com/gestionachats/
├── config/       sécurité, formatage, données de démo
├── model/        entités JPA et énumérations de statuts
├── repository/   accès aux données
├── service/      règles métier (une classe par étape du workflow)
├── controller/   pages web
└── dto/          formulaires
src/main/resources/templates/   pages Thymeleaf (un dossier par module)
database/         init.sql, schema.sql, tables.md
maquette/         maquette HTML d'origine
```

Les tables de la base sont décrites dans [database/tables.md](database/tables.md).
