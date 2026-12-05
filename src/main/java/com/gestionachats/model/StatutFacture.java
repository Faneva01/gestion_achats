package com.gestionachats.model;

public enum StatutFacture {

    BLOQUEE("Bloquée (écart)", "st-rejete"),
    A_PAYER("À payer", "st-attente"),
    PARTIELLEMENT_PAYEE("Partiellement payée", "st-soumis"),
    SOLDEE("Soldée", "st-termine"),
    REJETEE("Rejetée", "st-rejete");

    private final String libelle;
    private final String css;

    StatutFacture(String libelle, String css) {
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
