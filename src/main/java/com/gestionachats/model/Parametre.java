package com.gestionachats.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Parametre {

    public static final String NB_PROFORMAS_MIN = "NB_PROFORMAS_MIN";
    public static final String TOLERANCE_PRIX = "TOLERANCE_PRIX";

    @Id
    private String cle;

    @Column(nullable = false)
    private String libelle;

    @Column(nullable = false)
    private String valeur;

    protected Parametre() {
    }

    public Parametre(String cle, String libelle, String valeur) {
        this.cle = cle;
        this.libelle = libelle;
        this.valeur = valeur;
    }

    public String getCle() {
        return cle;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getValeur() {
        return valeur;
    }

    public void setValeur(String valeur) {
        this.valeur = valeur;
    }
}
