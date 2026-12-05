package com.gestionachats.model;

public enum StatutCommande {

    ENVOYE("Envoyé", "st-commande"),
    RECEPTION_PARTIELLE("Réception partielle", "st-attente"),
    RECEPTIONNE("Réceptionné", "st-valide"),
    CLOTURE("Clôturé", "st-termine");

    private final String libelle;
    private final String css;

    StatutCommande(String libelle, String css) {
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
