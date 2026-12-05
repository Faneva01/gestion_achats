package com.gestionachats.model;

public enum DecisionFacture {

    PAYER_ACCEPTE("Payer uniquement les quantités acceptées"),
    EXCEPTION("Autoriser une exception motivée"),
    REJETER("Rejeter la facture (demander un avoir)");

    private final String libelle;

    DecisionFacture(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
