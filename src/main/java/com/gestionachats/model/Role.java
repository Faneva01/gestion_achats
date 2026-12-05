package com.gestionachats.model;

public enum Role {

    ADMIN("Administrateur", "#212529", "admin"),
    DIRECTION_GENERALE("Direction Générale", "#dc3545", "direction-generale"),
    DIRECTION_FINANCIERE("Direction Financière", "#20c997", "finance"),
    CHEF_COMPTABLE("Chef comptable", "#198754", "finance"),
    RESP_ACHAT("Responsable Achat", "#fd7e14", "achat"),
    MAGASINIER("Magasinier", "#6f42c1", "magasin"),
    DIRECTEUR("Directeur", "#0d6efd", "direction");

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
