package com.gestionachats.model;

public enum TypeAchat {

    HORS_MATIERE("Hors matière première"),
    MATIERE_PREMIERE("Matière première");

    private final String libelle;

    TypeAchat(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }
}
