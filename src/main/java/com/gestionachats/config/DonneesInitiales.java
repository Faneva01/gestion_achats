package com.gestionachats.config;

import com.gestionachats.model.Budget;
import com.gestionachats.model.Direction;
import com.gestionachats.model.Fournisseur;
import com.gestionachats.model.Parametre;
import com.gestionachats.model.Produit;
import com.gestionachats.model.Role;
import com.gestionachats.model.SeuilValidation;
import com.gestionachats.model.TypeAchat;
import com.gestionachats.model.TypeSeuil;
import com.gestionachats.model.Utilisateur;
import com.gestionachats.repository.BudgetRepository;
import com.gestionachats.repository.DirectionRepository;
import com.gestionachats.repository.FournisseurRepository;
import com.gestionachats.repository.ParametreRepository;
import com.gestionachats.repository.ProduitRepository;
import com.gestionachats.repository.SeuilValidationRepository;
import com.gestionachats.repository.UtilisateurRepository;
import com.gestionachats.service.StockService;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DonneesInitiales implements CommandLineRunner {

    public static final String MOT_DE_PASSE_DEMO = "1234";

    private final DirectionRepository directionRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final ProduitRepository produitRepository;
    private final FournisseurRepository fournisseurRepository;
    private final BudgetRepository budgetRepository;
    private final SeuilValidationRepository seuilRepository;
    private final ParametreRepository parametreRepository;
    private final StockService stockService;
    private final PasswordEncoder passwordEncoder;

    public DonneesInitiales(DirectionRepository directionRepository,
                            UtilisateurRepository utilisateurRepository,
                            ProduitRepository produitRepository,
                            FournisseurRepository fournisseurRepository,
                            BudgetRepository budgetRepository,
                            SeuilValidationRepository seuilRepository,
                            ParametreRepository parametreRepository,
                            StockService stockService,
                            PasswordEncoder passwordEncoder) {
        this.directionRepository = directionRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.produitRepository = produitRepository;
        this.fournisseurRepository = fournisseurRepository;
        this.budgetRepository = budgetRepository;
        this.seuilRepository = seuilRepository;
        this.parametreRepository = parametreRepository;
        this.stockService = stockService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (directionRepository.count() == 0) {
            creerDirectionsEtUtilisateurs();
        }
        if (produitRepository.count() == 0) {
            creerProduitsEtFournisseurs();
        }
        if (budgetRepository.count() == 0) {
            creerBudgets();
        }
        if (seuilRepository.count() == 0) {
            creerSeuilsEtParametres();
        }
    }

    private void creerDirectionsEtUtilisateurs() {
        Direction it = directionRepository.save(new Direction("IT", "Direction IT"));
        Direction finance = directionRepository.save(new Direction("FIN", "Direction Financière"));
        Direction achats = directionRepository.save(new Direction("ACH", "Direction Achats"));
        Direction logistique = directionRepository.save(new Direction("LOG", "Direction Logistique"));
        Direction generale = directionRepository.save(new Direction("DG", "Direction Générale"));

        creerUtilisateur("Admin SI", "admin@societe.mg", it, Role.ADMIN);
        creerUtilisateur("Rasolo Fara", "fara@societe.mg", it, Role.DIRECTEUR);
        creerUtilisateur("Randria Paul", "paul@societe.mg", it);
        creerUtilisateur("Rabe Hery", "hery@societe.mg", finance, Role.CHEF_COMPTABLE);
        creerUtilisateur("Rasoa Lalao", "lalao@societe.mg", finance, Role.DIRECTION_FINANCIERE, Role.DIRECTEUR);
        creerUtilisateur("Rakoto Jean", "jean@societe.mg", achats, Role.RESP_ACHAT);
        creerUtilisateur("Ravelo Hasina", "hasina@societe.mg", achats, Role.DIRECTEUR);
        creerUtilisateur("Rajao Tiana", "tiana@societe.mg", logistique, Role.MAGASINIER, Role.DIRECTEUR);
        creerUtilisateur("Andria Mamy", "mamy@societe.mg", generale, Role.DIRECTION_GENERALE, Role.DIRECTEUR);
    }

    private void creerUtilisateur(String nom, String email, Direction direction, Role... roles) {
        String motDePasse = passwordEncoder.encode(MOT_DE_PASSE_DEMO);
        utilisateurRepository.save(new Utilisateur(nom, email, motDePasse, direction, roles));
    }

    private void creerProduitsEtFournisseurs() {
        produitRepository.save(new Produit("P-001", "Flash disk 32 Go", "pièce", TypeAchat.HORS_MATIERE, 5));
        produitRepository.save(new Produit("P-002", "Câble USB-C", "pièce", TypeAchat.HORS_MATIERE, 5));
        produitRepository.save(new Produit("P-003", "Ramette papier A4", "ramette", TypeAchat.HORS_MATIERE, 10));
        produitRepository.save(new Produit("P-004", "Stylo bleu", "pièce", TypeAchat.HORS_MATIERE, 50));
        produitRepository.save(new Produit("P-005", "Écran 24 pouces", "pièce", TypeAchat.HORS_MATIERE, 0));
        produitRepository.save(new Produit("MP-001", "Sucre blanc", "kg", TypeAchat.MATIERE_PREMIERE, 2000));
        produitRepository.save(new Produit("MP-002", "Farine de blé", "kg", TypeAchat.MATIERE_PREMIERE, 1000));

        fournisseurRepository.save(new Fournisseur("F-001", "SOMACOU", "achat@somacou.mg", "034 00 000 01"));
        fournisseurRepository.save(new Fournisseur("F-002", "SIRAMA", "vente@sirama.mg", "034 00 000 02"));
        fournisseurRepository.save(new Fournisseur("F-003", "DISTRIMAD", "contact@distrimad.mg", "034 00 000 03"));
        fournisseurRepository.save(new Fournisseur("F-004", "INFOSTORE", "contact@infostore.mg", "034 00 000 04"));
        fournisseurRepository.save(new Fournisseur("F-005", "PAPMAD", "commercial@papmad.mg", "034 00 000 05"));
        fournisseurRepository.save(new Fournisseur("F-006", "BUROMAD", "vente@buromad.mg", "034 00 000 06"));

        stockService.entrer(produitParCode("P-001"), 4, "Stock initial");
        stockService.entrer(produitParCode("P-003"), 20, "Stock initial");
        stockService.entrer(produitParCode("P-004"), 340, "Stock initial");
    }

    private Produit produitParCode(String code) {
        return produitRepository.findAll().stream()
                .filter(produit -> produit.getCode().equals(code))
                .findFirst()
                .orElseThrow();
    }

    private void creerBudgets() {
        int annee = LocalDate.now().getYear();
        for (Direction direction : directionRepository.findAll()) {
            BigDecimal montant = direction.getCode().equals("ACH") ? new BigDecimal("80000000") : new BigDecimal("10000000");
            budgetRepository.save(new Budget(direction, annee, montant));
        }
    }

    private void creerSeuilsEtParametres() {
        seuilRepository.save(new SeuilValidation(TypeSeuil.BUDGET, 1, new BigDecimal("100000"), Role.CHEF_COMPTABLE));
        seuilRepository.save(new SeuilValidation(TypeSeuil.BUDGET, 2, null, Role.DIRECTION_FINANCIERE));
        seuilRepository.save(new SeuilValidation(TypeSeuil.APPROBATION, 1, new BigDecimal("1000000"), Role.DIRECTEUR));
        seuilRepository.save(new SeuilValidation(TypeSeuil.APPROBATION, 2, new BigDecimal("5000000"), Role.DIRECTION_FINANCIERE));
        seuilRepository.save(new SeuilValidation(TypeSeuil.APPROBATION, 3, null, Role.DIRECTION_GENERALE));

        parametreRepository.save(new Parametre(Parametre.NB_PROFORMAS_MIN, "Nombre minimum de pro-formas", "3"));
        parametreRepository.save(new Parametre(Parametre.TOLERANCE_PRIX, "Tolérance d'écart de prix sur facture (%)", "2"));
    }
}
