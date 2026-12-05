package com.gestionachats.model;

public enum EtatQuarantaine {

    EN_QUARANTAINE("En quarantaine", "st-quarantaine"),
    LIBEREE("Libérée en stock", "st-valide"),
    RETOURNEE("Retournée au fournisseur", "st-rejete");

    private final String libelle;
    private final String css;

    EtatQuarantaine(String libelle, String css) {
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
