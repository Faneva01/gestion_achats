package com.gestionachats.model;

public enum TypeMouvement {

    ENTREE("Entrée (réception)", "bg-success"),
    SORTIE("Sortie (dispatch)", "bg-secondary"),
    ENTREE_QUARANTAINE("Entrée quarantaine", "bg-warning text-dark"),
    LIBERATION_QUARANTAINE("Libération quarantaine", "bg-info text-dark"),
    SORTIE_QUARANTAINE("Retour depuis quarantaine", "bg-danger"),
    RETOUR_FOURNISSEUR("Retour fournisseur", "bg-danger");

    private final String libelle;
    private final String css;

    TypeMouvement(String libelle, String css) {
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
