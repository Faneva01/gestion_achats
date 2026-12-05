package com.gestionachats.model;

import java.math.BigDecimal;
import java.util.function.Function;

public enum CritereComparaison {

    PRIX("Prix total (marge — Finance)", "prix", true, Proforma::totalTTC),
    DELAI_LIVRAISON("Délai de livraison (disponibilité — demandeur)", "délai de livraison", true,
            proforma -> BigDecimal.valueOf(proforma.getDelaiLivraison())),
    DELAI_PAIEMENT("Délai de paiement", "délai de paiement", false,
            proforma -> BigDecimal.valueOf(proforma.getDelaiPaiement())),
    QUALITE("Qualité", "niveau de qualité", false,
            proforma -> BigDecimal.valueOf(proforma.getQualite()));

    private final String libelle;
    private final String nomCourt;
    private final boolean plusPetitEstMeilleur;
    private final Function<Proforma, BigDecimal> valeur;

    CritereComparaison(String libelle, String nomCourt, boolean plusPetitEstMeilleur,
                       Function<Proforma, BigDecimal> valeur) {
        this.libelle = libelle;
        this.nomCourt = nomCourt;
        this.plusPetitEstMeilleur = plusPetitEstMeilleur;
        this.valeur = valeur;
    }

    public BigDecimal valeurDe(Proforma proforma) {
        return valeur.apply(proforma);
    }

    public int comparer(Proforma a, Proforma b) {
        int resultat = valeurDe(a).compareTo(valeurDe(b));
        return plusPetitEstMeilleur ? resultat : -resultat;
    }

    public String getLibelle() {
        return libelle;
    }

    public String getNomCourt() {
        return nomCourt;
    }
}
