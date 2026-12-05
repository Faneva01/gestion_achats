package com.gestionachats.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;

@Entity
public class LigneDemande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private DemandeAchat demande;

    @ManyToOne(optional = false)
    private Produit produit;

    private int quantite;

    @Column(nullable = false)
    private BigDecimal prixEstime = BigDecimal.ZERO;

    private int quantiteDispatchee;

    protected LigneDemande() {
    }

    public LigneDemande(Produit produit, int quantite, BigDecimal prixEstime) {
        this.produit = produit;
        this.quantite = quantite;
        this.prixEstime = prixEstime;
    }

    public BigDecimal montantEstime() {
        return prixEstime.multiply(BigDecimal.valueOf(quantite));
    }

    public int quantiteAAcheter() {
        return quantite - quantiteDispatchee;
    }

    public Long getId() {
        return id;
    }

    public DemandeAchat getDemande() {
        return demande;
    }

    void setDemande(DemandeAchat demande) {
        this.demande = demande;
    }

    public Produit getProduit() {
        return produit;
    }

    public int getQuantite() {
        return quantite;
    }

    public BigDecimal getPrixEstime() {
        return prixEstime;
    }

    public int getQuantiteDispatchee() {
        return quantiteDispatchee;
    }

    public void ajouterQuantiteDispatchee(int quantite) {
        this.quantiteDispatchee += quantite;
    }
}
