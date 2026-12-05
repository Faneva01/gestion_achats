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
public class LigneProforma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Proforma proforma;

    @ManyToOne(optional = false)
    private LigneDemande ligneDemande;

    @Column(nullable = false)
    private BigDecimal prixUnitaire;

    protected LigneProforma() {
    }

    public LigneProforma(Proforma proforma, LigneDemande ligneDemande, BigDecimal prixUnitaire) {
        this.proforma = proforma;
        this.ligneDemande = ligneDemande;
        this.prixUnitaire = prixUnitaire;
    }

    public int quantite() {
        return ligneDemande.quantiteAAcheter();
    }

    public BigDecimal montantHT() {
        return prixUnitaire.multiply(BigDecimal.valueOf(quantite()));
    }

    public BigDecimal montantTVA() {
        BigDecimal taux = ligneDemande.getProduit().getTauxTva();
        return montantHT().multiply(taux).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    public Long getId() {
        return id;
    }

    public Proforma getProforma() {
        return proforma;
    }

    public LigneDemande getLigneDemande() {
        return ligneDemande;
    }

    public BigDecimal getPrixUnitaire() {
        return prixUnitaire;
    }
}
