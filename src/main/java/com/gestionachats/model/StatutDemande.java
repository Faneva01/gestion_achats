package com.gestionachats.model;

public enum StatutDemande {

    BROUILLON("Brouillon", "st-brouillon", 1),
    SOUMISE("Soumise", "st-soumis", 2),
    VALIDEE_FINANCE("Validée budget", "st-valide", 3),
    EN_CONSULTATION("Consultation fournisseurs", "st-attente", 4),
    EN_APPROBATION("En approbation", "st-attente", 5),
    APPROUVEE("Approuvée", "st-valide", 6),
    COMMANDEE("Commandée", "st-commande", 7),
    RECEPTIONNEE("Réceptionnée", "st-valide", 8),
    TERMINEE("Terminée", "st-termine", 9),
    DISPATCHEE("Servie par le stock", "st-termine", 9),
    REJETEE("Rejetée", "st-rejete", 0);

    private final String libelle;
    private final String css;
    private final int ordre;

    StatutDemande(String libelle, String css, int ordre) {
        this.libelle = libelle;
        this.css = css;
        this.ordre = ordre;
    }

    public static StatutDemande[] etapesDuFlux() {
        return new StatutDemande[]{BROUILLON, SOUMISE, VALIDEE_FINANCE, EN_CONSULTATION,
                EN_APPROBATION, APPROUVEE, COMMANDEE, RECEPTIONNEE, TERMINEE};
    }

    public String getLibelle() {
        return libelle;
    }

    public String getCss() {
        return css;
    }

    public int getOrdre() {
        return ordre;
    }
}
