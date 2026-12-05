package com.gestionachats.service;

import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.LigneDemande;
import com.gestionachats.model.StatutDemande;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class TraitementDemandeService {

    private final DemandeService demandeService;
    private final StockService stockService;

    public TraitementDemandeService(DemandeService demandeService, StockService stockService) {
        this.demandeService = demandeService;
        this.stockService = stockService;
    }

    public List<DemandeAchat> demandesATraiter() {
        return demandeService.parStatut(StatutDemande.VALIDEE_FINANCE);
    }

    public int disponible(LigneDemande ligne) {
        return stockService.disponible(ligne.getProduit());
    }

    @Transactional
    public void dispatcherDepuisLeStock(Long demandeId) {
        DemandeAchat demande = demandeService.trouver(demandeId);
        demandeService.verifierStatut(demande, StatutDemande.VALIDEE_FINANCE);

        int totalDispatche = 0;
        for (LigneDemande ligne : demande.getLignes()) {
            int quantite = Math.min(ligne.quantiteAAcheter(), disponible(ligne));
            if (quantite > 0) {
                stockService.sortir(ligne.getProduit(), quantite, demande.getReference());
                ligne.ajouterQuantiteDispatchee(quantite);
                totalDispatche += quantite;
            }
        }
        if (totalDispatche == 0) {
            throw new RegleMetierException("Aucun produit de cette demande n'est disponible en stock");
        }
        if (demande.getLignes().stream().allMatch(ligne -> ligne.quantiteAAcheter() == 0)) {
            demandeService.changerStatut(demande, StatutDemande.DISPATCHEE, "DISPATCH_STOCK",
                    "Demande entièrement servie par le stock");
        }
    }

    @Transactional
    public void lancerAchat(Long demandeId) {
        DemandeAchat demande = demandeService.trouver(demandeId);
        demandeService.verifierStatut(demande, StatutDemande.VALIDEE_FINANCE);
        if (demande.getLignes().stream().allMatch(ligne -> ligne.quantiteAAcheter() == 0)) {
            throw new RegleMetierException("Rien à acheter : la demande est déjà servie");
        }
        demandeService.changerStatut(demande, StatutDemande.EN_CONSULTATION, "LANCEMENT_ACHAT", null);
    }
}
