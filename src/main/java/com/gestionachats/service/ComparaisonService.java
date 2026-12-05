package com.gestionachats.service;

import com.gestionachats.config.Format;
import com.gestionachats.model.CritereComparaison;
import com.gestionachats.model.Proforma;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class ComparaisonService {

    public record OffreClassee(int rang, Proforma proforma, List<String> avantages, List<String> inconvenients) {
    }

    private final Format format;

    public ComparaisonService(Format format) {
        this.format = format;
    }

    public List<CritereComparaison> criteresParDefaut(boolean urgent) {
        if (urgent) {
            return List.of(CritereComparaison.DELAI_LIVRAISON, CritereComparaison.PRIX, CritereComparaison.DELAI_PAIEMENT);
        }
        return List.of(CritereComparaison.PRIX, CritereComparaison.DELAI_LIVRAISON, CritereComparaison.DELAI_PAIEMENT);
    }

    public List<OffreClassee> classer(List<Proforma> proformas, List<CritereComparaison> criteres) {
        Comparator<Proforma> comparateur = (a, b) -> 0;
        for (CritereComparaison critere : criteres) {
            comparateur = comparateur.thenComparing(critere::comparer);
        }
        List<Proforma> triees = proformas.stream().sorted(comparateur).toList();

        List<OffreClassee> offres = new ArrayList<>();
        for (int i = 0; i < triees.size(); i++) {
            Proforma proforma = triees.get(i);
            offres.add(new OffreClassee(i + 1, proforma, avantages(proforma, proformas), inconvenients(proforma, proformas)));
        }
        return offres;
    }

    private List<String> avantages(Proforma proforma, List<Proforma> toutes) {
        List<String> avantages = new ArrayList<>();
        for (CritereComparaison critere : CritereComparaison.values()) {
            if (estMeilleure(proforma, toutes, critere) && !tousEgaux(toutes, critere)) {
                avantages.add("Meilleur " + critere.getNomCourt() + " (" + afficher(critere, proforma) + ")");
            }
        }
        return avantages;
    }

    private List<String> inconvenients(Proforma proforma, List<Proforma> toutes) {
        List<String> inconvenients = new ArrayList<>();
        for (CritereComparaison critere : CritereComparaison.values()) {
            if (estMoinsBonne(proforma, toutes, critere) && !tousEgaux(toutes, critere)) {
                String texte = "Moins bon " + critere.getNomCourt() + " (" + afficher(critere, proforma) + ")";
                if (critere == CritereComparaison.PRIX) {
                    BigDecimal ecart = proforma.totalTTC().subtract(meilleurPrix(toutes));
                    texte += " : +" + format.montant(ecart) + " Ar sur le total";
                }
                inconvenients.add(texte);
            }
        }
        return inconvenients;
    }

    private boolean estMeilleure(Proforma proforma, List<Proforma> toutes, CritereComparaison critere) {
        return toutes.stream().noneMatch(autre -> critere.comparer(autre, proforma) < 0);
    }

    private boolean estMoinsBonne(Proforma proforma, List<Proforma> toutes, CritereComparaison critere) {
        return toutes.stream().noneMatch(autre -> critere.comparer(autre, proforma) > 0);
    }

    private boolean tousEgaux(List<Proforma> toutes, CritereComparaison critere) {
        return toutes.stream().map(critere::valeurDe).distinct().count() <= 1;
    }

    private BigDecimal meilleurPrix(List<Proforma> toutes) {
        return toutes.stream().map(Proforma::totalTTC).min(BigDecimal::compareTo).orElse(BigDecimal.ZERO);
    }

    private String afficher(CritereComparaison critere, Proforma proforma) {
        return switch (critere) {
            case PRIX -> format.montant(proforma.totalTTC()) + " Ar TTC";
            case DELAI_LIVRAISON -> proforma.getDelaiLivraison() + " j";
            case DELAI_PAIEMENT -> proforma.getDelaiPaiement() + " j";
            case QUALITE -> proforma.getQualite() + "/5";
        };
    }
}
