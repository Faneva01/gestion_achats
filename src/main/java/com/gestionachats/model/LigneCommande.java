package com.gestionachats.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
public class LigneCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private BonCommande bonCommande;

    @ManyToOne(optional = false)
    private LigneDemande ligneDemande;

    @ManyToOne(optional = false)
    private Produit produit;

    private int quantite;

    @Column(nullable = false)
    private BigDecimal prixUnitaire;

    @Column(nullable = false)
    private BigDecimal tauxTva;

    private int quantiteRecue;

    private int quantiteAcceptee;

    private int quantiteRefusee;

    private int quantiteQuarantaine;

    private int quantiteFacturee;

    protected LigneCommande() {
    }

    public LigneCommande(BonCommande bonCommande, LigneProforma ligneProforma) {
        this.bonCommande = bonCommande;
        this.ligneDemande = ligneProforma.getLigneDemande();
        this.produit = ligneDemande.getProduit();
        this.quantite = ligneProforma.quantite();
        this.prixUnitaire = ligneProforma.getPrixUnitaire();
        this.tauxTva = produit.getTauxTva();
    }

    public int resteALivrer() {
        return quantite - quantiteAcceptee - quantiteQuarantaine;
    }

    public void enregistrerReception(int recue, int acceptee, int refusee, int quarantaine) {
        quantiteRecue += recue;
        quantiteAcceptee += acceptee;
        quantiteRefusee += refusee;
        quantiteQuarantaine += quarantaine;
    }

    public int quantiteAFacturer() {
        return quantiteAcceptee - quantiteFacturee;
    }

    public void facturer(int quantite) {
        quantiteFacturee += quantite;
    }

    public void libererQuarantaine(int quantite) {
        quantiteQuarantaine -= quantite;
        quantiteAcceptee += quantite;
    }

    public void retournerQuarantaine(int quantite) {
        quantiteQuarantaine -= quantite;
        quantiteRefusee += quantite;
    }

    public BigDecimal montantHT() {
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite));
    }

    public BigDecimal montantTVA() {
        return appliquerTva(montantHT());
    }

    public BigDecimal appliquerTva(BigDecimal montantHT) {
        return montantHT.multiply(tauxTva).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public BonCommande getBonCommande() {
        return bonCommande;
    }

    public LigneDemande getLigneDemande() {
        return ligneDemande;
    }

    public Produit getProduit() {
        return produit;
    }

    public int getQuantite() {
        return quantite;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public BigDecimal getTauxTva() {
        return tauxTva;
    }

    public int getQuantiteRecue() {
        return quantiteRecue;
    }

    public int getQuantiteAcceptee() {
        return quantiteAcceptee;
    }

    public int getQuantiteRefusee() {
        return quantiteRefusee;
    }

    public int getQuantiteQuarantaine() {
        return quantiteQuarantaine;
    }

    public int getQuantiteFacturee() {
        return quantiteFacturee;
    }
}
