package com.gestionachats.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Paiement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Facture facture;

    @Column(nullable = false)
    private BigDecimal montant;

    @Column(nullable = false)
    private LocalDate date;

    private String mode;

    private String reference;

    @ManyToOne
    private Utilisateur auteur;

    protected Paiement() {
    }

    public Paiement(Facture facture, BigDecimal montant, LocalDate date, String mode, String reference, Utilisateur auteur) {
        this.facture = facture;
        this.montant = montant;
        this.date = date;
        this.mode = mode;
        this.reference = reference;
        this.auteur = auteur;
    }

    public Long getId() {
        return id;
    }

    public Facture getFacture() {
        return facture;
    }

    public BigDecimal getMontant() {
        return montant;
    }

    public LocalDate getDate() {
        return date;
    }

    public String getMode() {
        return mode;
    }

    public String getReference() {
        return reference;
    }

    public Utilisateur getAuteur() {
        return auteur;
    }
}
