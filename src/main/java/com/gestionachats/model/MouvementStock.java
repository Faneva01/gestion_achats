package com.gestionachats.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Entity
public class MouvementStock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Produit produit;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeMouvement type;

    private int quantite;

    @Column(nullable = false)
    private String documentOrigine;

    @Column(nullable = false)
    private String utilisateur;

    @Column(nullable = false)
    private LocalDateTime date = LocalDateTime.now();

    protected MouvementStock() {
    }

    public MouvementStock(Produit produit, TypeMouvement type, int quantite, String documentOrigine, String utilisateur) {
        this.produit = produit;
        this.type = type;
        this.quantite = quantite;
        this.documentOrigine = documentOrigine;
        this.utilisateur = utilisateur;
    }

    public Long getId() {
        return id;
    }

    public Produit getProduit() {
        return produit;
    }

    public TypeMouvement getType() {
        return type;
    }

    public int getQuantite() {
        return quantite;
    }

    public String getDocumentOrigine() {
        return documentOrigine;
    }

    public String getUtilisateur() {
        return utilisateur;
    }

    public LocalDateTime getDate() {
        return date;
    }
}
