package com.gestionachats.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;

@Entity
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(optional = false)
    private Produit produit;

    private int quantiteDisponible;

    private int quantiteQuarantaine;

    protected Stock() {
    }

    public Stock(Produit produit) {
        this.produit = produit;
    }

    public boolean sousLeSeuil() {
        return quantiteDisponible < produit.getSeuilMinimum();
    }

    public void ajouterDisponible(int quantite) {
        quantiteDisponible += quantite;
    }

    public void retirerDisponible(int quantite) {
        quantiteDisponible -= quantite;
    }

    public void ajouterQuarantaine(int quantite) {
        quantiteQuarantaine += quantite;
    }

    public void retirerQuarantaine(int quantite) {
        quantiteQuarantaine -= quantite;
    }

    public Long getId() {
        return id;
    }

    public Produit getProduit() {
        return produit;
    }

    public int getQuantiteDisponible() {
        return quantiteDisponible;
    }

    public int getQuantiteQuarantaine() {
        return quantiteQuarantaine;
    }
}
