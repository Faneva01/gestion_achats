# Tables de la base `gestionachats`

Les tables sont créées par Hibernate à partir des entités du package `com.gestionachats.model`
(`spring.jpa.hibernate.ddl-auto=update`). Le script SQL complet est dans [schema.sql](schema.sql).

| Table | Rôle |
|---|---|
| **Référentiels** | |
| `direction` | Directions de la société (IT, Finance, Achats, Logistique, Générale) |
| `utilisateur` | Comptes (nom, email, mot de passe BCrypt, direction) |
| `utilisateur_role` | Rôles de chaque utilisateur (ADMIN, DIRECTEUR, RESP_ACHAT…) |
| `produit` | Produits (type matière / hors matière, unité, TVA, seuil minimum) |
| `fournisseur` | Fournisseurs (code, nom, email, téléphone, NIF) |
| `budget` | Budget annuel par direction : alloué, engagé, consommé |
| `seuil_validation` | Seuils de validation budgétaire et d'approbation N1/N2/N3 |
| `parametre` | Paramètres (nombre minimum de pro-formas, tolérance prix) |
| **Demande d'achat** | |
| `demande_achat` | Demande d'achat (DA) : statut, direction, pro-forma retenue, niveaux d'approbation |
| `ligne_demande` | Lignes de la DA (produit, quantité, prix estimé, quantité servie par le stock) |
| `approbation` | Décisions de validation et d'approbation (étape, approbateur, motif) |
| **Consultation** | |
| `proforma` | Pro-formas des fournisseurs (délais, qualité, conditions) |
| `ligne_proforma` | Prix proposé pour chaque ligne de la DA |
| **Commande et réception** | |
| `bon_commande` | Bon de commande (BC) créé depuis la pro-forma retenue |
| `ligne_commande` | Lignes du BC : commandé, reçu, accepté, refusé, quarantaine, facturé |
| `reception` | Bon de réception (BR) avec n° de BL, BRT et RAL générés |
| `ligne_reception` | Détail ligne par ligne de chaque réception |
| `quarantaine` | Lots en quarantaine (échéance, état, n° de retour) |
| `reclamation` | Réclamations envoyées aux fournisseurs |
| **Stock** | |
| `stock` | Quantités disponible et en quarantaine par produit |
| `mouvement_stock` | Historique des mouvements avec leur document d'origine |
| **Facturation** | |
| `facture` | Factures fournisseurs (unique par fournisseur + numéro), décision et statut |
| `ligne_facture` | Lignes facturées et résultat du rapprochement à trois pièces |
| `paiement` | Paiements (partiels possibles) |
| **Traçabilité** | |
| `journal_audit` | Journal d'audit : qui, quand, quelle action, ancien / nouvel état, motif |
