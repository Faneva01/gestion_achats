package com.gestionachats.model;

public enum Decision {

    APPROUVEE("Approuvée", "st-valide"),
    REJETEE("Rejetée", "st-rejete");

    private final String libelle;
    private final String css;

    Decision(String libelle, String css) {
        this.libelle = libelle;
        this.css = css;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getCss() {
        return css;
    }
}
