package com.gestionachats.model;

public enum Role {

    ADMIN("Administrateur", "#212529", "admin"),
    DIRECTION_GENERALE("Direction Générale", "#b91c1c", "direction-generale"),
    DIRECTION_FINANCIERE("Direction Financière", "#0f766e", "finance"),
    CHEF_COMPTABLE("Chef comptable", "#15803d", "finance"),
    RESP_ACHAT("Responsable Achat", "#c2410c", "achat"),
    MAGASINIER("Magasinier", "#0e7490", "magasin"),
    DIRECTEUR("Directeur", "#2563eb", "direction");

    private final String libelle;
    private final String couleur;
    private final String espace;

    Role(String libelle, String couleur, String espace) {
        this.libelle = libelle;
        this.couleur = couleur;
        this.espace = espace;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getCouleur() {
        return couleur;
    }

    public String getEspace() {
        return espace;
    }
}
