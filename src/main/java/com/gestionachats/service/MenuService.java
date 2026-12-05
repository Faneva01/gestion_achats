package com.gestionachats.service;

import com.gestionachats.model.Role;
import com.gestionachats.model.Utilisateur;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;

@Service
public class MenuService {

    public record MenuItem(String url, String icone, String libelle) {
    }

    public record MenuSection(String titre, List<MenuItem> items) {
    }

    private static final MenuItem UTILISATEURS = new MenuItem("/admin/utilisateurs", "bi-people", "Utilisateurs & rôles");
    private static final MenuItem DIRECTIONS = new MenuItem("/admin/directions", "bi-diagram-2", "Directions");
    private static final MenuItem PARAMETRES = new MenuItem("/parametres", "bi-sliders", "Seuils & paramètres");
    private static final MenuItem FOURNISSEURS = new MenuItem("/fournisseurs", "bi-building", "Fournisseurs");
    private static final MenuItem PRODUITS = new MenuItem("/produits", "bi-tags", "Produits");
    private static final MenuItem BUDGETS = new MenuItem("/budgets", "bi-wallet2", "Budgets");
    private static final MenuItem VALIDATION_BUDGET = new MenuItem("/finance/validations", "bi-cash-coin", "Validation budgétaire");
    private static final MenuItem TRAITEMENT_DA = new MenuItem("/achat/demandes", "bi-box-seam", "Vérification stock");
    private static final MenuItem CONSULTATIONS = new MenuItem("/achat/consultations", "bi-receipt", "Pro-formas & comparaison");
    private static final MenuItem STOCK = new MenuItem("/stock", "bi-boxes", "État du stock");
    private static final MenuItem MOUVEMENTS = new MenuItem("/stock/mouvements", "bi-arrow-left-right", "Mouvements");
    private static final MenuItem APPROBATIONS = new MenuItem("/approbations", "bi-patch-check", "Approbations");
    private static final MenuItem COMMANDES = new MenuItem("/commandes", "bi-file-earmark-text", "Bons de commande");
    private static final MenuItem RECEPTIONS = new MenuItem("/receptions", "bi-truck", "Réceptions");
    private static final MenuItem QUARANTAINE = new MenuItem("/stock/quarantaine", "bi-shield-exclamation", "Quarantaine");
    private static final MenuItem RECLAMATIONS = new MenuItem("/reclamations", "bi-megaphone", "Réclamations");
    private static final MenuItem FACTURES = new MenuItem("/factures", "bi-receipt-cutoff", "Factures");
    private static final MenuItem AUDIT = new MenuItem("/audit", "bi-journal-text", "Journal d'audit");

    public List<MenuSection> construireMenu(Utilisateur utilisateur) {
        List<MenuSection> menu = new ArrayList<>();
        menu.add(new MenuSection(null, List.of(
                new MenuItem(utilisateur.urlEspace(), "bi-house", "Mon espace"))));
        menu.add(new MenuSection("Demandes d'achat", List.of(
                new MenuItem("/demandes", "bi-list-check", "Mes demandes"),
                new MenuItem("/demandes/nouvelle", "bi-plus-circle", "Nouvelle demande"))));

        Set<String> urlsDejaAjoutees = new HashSet<>();
        for (Role role : Role.values()) {
            if (utilisateur.aLeRole(role)) {
                for (MenuSection section : sectionsDuRole(role)) {
                    List<MenuItem> nouveaux = section.items().stream()
                            .filter(item -> urlsDejaAjoutees.add(item.url()))
                            .toList();
                    if (!nouveaux.isEmpty()) {
                        menu.add(new MenuSection(section.titre(), nouveaux));
                    }
                }
            }
        }
        return menu;
    }

    private List<MenuSection> sectionsDuRole(Role role) {
        return switch (role) {
            case ADMIN -> List.of(
                    new MenuSection("Administration", List.of(UTILISATEURS, DIRECTIONS)),
                    new MenuSection("Paramétrage", List.of(PARAMETRES, FOURNISSEURS, PRODUITS, BUDGETS)),
                    new MenuSection("Traçabilité", List.of(AUDIT)));
            case DIRECTION_GENERALE -> List.of(
                    new MenuSection("Décisions", List.of(APPROBATIONS)),
                    new MenuSection("Suivi", List.of(COMMANDES, FACTURES, BUDGETS)),
                    new MenuSection("Contrôle", List.of(AUDIT)));
            case DIRECTION_FINANCIERE -> List.of(
                    new MenuSection("Budget", List.of(VALIDATION_BUDGET, BUDGETS)),
                    new MenuSection("Approbation", List.of(APPROBATIONS)),
                    new MenuSection("Facturation", List.of(FACTURES)),
                    new MenuSection("Paramétrage", List.of(PARAMETRES)));
            case CHEF_COMPTABLE -> List.of(
                    new MenuSection("Budget", List.of(VALIDATION_BUDGET, BUDGETS)),
                    new MenuSection("Facturation", List.of(FACTURES)));
            case RESP_ACHAT -> List.of(
                    new MenuSection("Traitement des DA", List.of(TRAITEMENT_DA, CONSULTATIONS)),
                    new MenuSection("Commandes", List.of(COMMANDES, RECEPTIONS, RECLAMATIONS)),
                    new MenuSection("Facturation", List.of(FACTURES)),
                    new MenuSection("Stock", List.of(STOCK, MOUVEMENTS, QUARANTAINE)),
                    new MenuSection("Référentiels", List.of(FOURNISSEURS, PRODUITS)));
            case MAGASINIER -> List.of(
                    new MenuSection("Réception", List.of(RECEPTIONS, COMMANDES)),
                    new MenuSection("Stock", List.of(STOCK, MOUVEMENTS, QUARANTAINE)));
            case DIRECTEUR -> List.of(
                    new MenuSection("Validation", List.of(APPROBATIONS)));
            default -> List.of();
        };
    }

    public String itemActif(List<MenuSection> menu, String uri) {
        String meilleur = null;
        for (MenuSection section : menu) {
            for (MenuItem item : section.items()) {
                boolean correspond = uri.equals(item.url()) || uri.startsWith(item.url() + "/");
                if (correspond && (meilleur == null || item.url().length() > meilleur.length())) {
                    meilleur = item.url();
                }
            }
        }
        return meilleur;
    }
}
