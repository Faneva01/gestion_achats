package com.gestionachats.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;

@Entity
public class LigneFacture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Facture facture;

    @ManyToOne(optional = false)
    private LigneCommande ligneCommande;

    private int quantite;

    @Column(nullable = false)
    private BigDecimal prixUnitaire;

    private int quantiteAFacturer;

    private boolean conforme;

    private String ecart;

    protected LigneFacture() {
    }

    public LigneFacture(Facture facture, LigneCommande ligneCommande, int quantite, BigDecimal prixUnitaire) {
        this.facture = facture;
        this.ligneCommande = ligneCommande;
        this.quantite = quantite;
        this.prixUnitaire = prixUnitaire;
        this.quantiteAFacturer = ligneCommande.quantiteAFacturer();
    }

    public void controler(BigDecimal tolerancePourcent) {
        BigDecimal prixBC = ligneCommande.getPrixUnitaire();
        BigDecimal ecartMax = prixBC.multiply(tolerancePourcent).divide(BigDecimal.valueOf(100));
        boolean prixOk = prixUnitaire.subtract(prixBC).abs().compareTo(ecartMax) <= 0;
        boolean quantiteOk = quantite <= quantiteAFacturer;

        conforme = prixOk && quantiteOk;
        if (!quantiteOk) {
            ecart = "Qté facturée > acceptée (+" + (quantite - quantiteAFacturer) + ")";
        } else if (!prixOk) {
            ecart = "Prix hors tolérance (± " + tolerancePourcent.stripTrailingZeros().toPlainString() + " %)";
        } else {
            ecart = "Conforme";
        }
    }

    public int quantitePayable() {
        return Math.min(quantite, quantiteAFacturer);
    }

    public BigDecimal montantHT() {
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite));
    }

    public BigDecimal montantTVA() {
        return ligneCommande.appliquerTva(montantHT());
    }

    public BigDecimal montantPayableTTC() {
        BigDecimal prix = prixUnitaire.min(ligneCommande.getPrixUnitaire());
        BigDecimal montantHT = prix.multiply(BigDecimal.valueOf(quantitePayable()));
        return montantHT.add(ligneCommande.appliquerTva(montantHT));
    }

    public Long getId() {
        return id;
    }

    public Facture getFacture() {
        return facture;
    }

    public LigneCommande getLigneCommande() {
        return ligneCommande;
    }

    public int getQuantite() {
        return quantite;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }

    public int getQuantiteAFacturer() {
        return quantiteAFacturer;
    }

    public boolean isConforme() {
        return conforme;
    }

    public String getEcart() {
        return ecart;
    }
}
