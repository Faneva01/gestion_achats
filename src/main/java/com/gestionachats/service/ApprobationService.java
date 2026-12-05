package com.gestionachats.service;

import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.Approbation;
import com.gestionachats.model.Decision;
import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.Role;
import com.gestionachats.model.StatutDemande;
import com.gestionachats.model.Utilisateur;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ApprobationService {

    private final DemandeService demandeService;
    private final SeuilService seuilService;

    public ApprobationService(DemandeService demandeService, SeuilService seuilService) {
        this.demandeService = demandeService;
        this.seuilService = seuilService;
    }

    public List<DemandeAchat> demandesVisibles(Utilisateur utilisateur) {
        return demandeService.parStatut(StatutDemande.EN_APPROBATION).stream()
                .filter(demande -> utilisateur.aLeRole(Role.DIRECTION_GENERALE) || peutApprouver(demande, utilisateur))
                .toList();
    }

    public List<DemandeAchat> aApprouverPar(Utilisateur utilisateur) {
        return demandeService.parStatut(StatutDemande.EN_APPROBATION).stream()
                .filter(demande -> peutApprouver(demande, utilisateur))
                .toList();
    }

    public int prochainNiveau(DemandeAchat demande) {
        return demande.getNiveauValide() + 1;
    }

    public Role roleDuProchainNiveau(DemandeAchat demande) {
        return seuilService.roleApprobation(prochainNiveau(demande));
    }

    public boolean peutApprouver(DemandeAchat demande, Utilisateur utilisateur) {
        if (demande.getDemandeur().getId().equals(utilisateur.getId())) {
            return false;
        }
        Role roleRequis = roleDuProchainNiveau(demande);
        if (roleRequis == Role.DIRECTEUR) {
            return utilisateur.aLeRole(Role.DIRECTEUR)
                    && utilisateur.getDirection().getId().equals(demande.getDirection().getId());
        }
        return utilisateur.aLeRole(roleRequis);
    }

    @Transactional
    public void decider(Long demandeId, Decision decision, String motif, Utilisateur utilisateur) {
        DemandeAchat demande = demandeService.trouver(demandeId);
        demandeService.verifierStatut(demande, StatutDemande.EN_APPROBATION);
        if (!peutApprouver(demande, utilisateur)) {
            throw new RegleMetierException("Le niveau N" + prochainNiveau(demande) + " doit être validé par : "
                    + roleDuProchainNiveau(demande).getLibelle() + " (le demandeur ne peut pas approuver)");
        }
        verifierMotif(decision, motif);

        int niveau = prochainNiveau(demande);
        demande.ajouterApprobation(new Approbation(demande, "N" + niveau, utilisateur, decision, motif));
        if (decision == Decision.REJETEE) {
            demandeService.changerStatut(demande, StatutDemande.REJETEE, "APPROBATION_N" + niveau, motif);
            return;
        }
        demande.setNiveauValide(niveau);
        if (niveau >= demande.getNiveauRequis()) {
            demandeService.changerStatut(demande, StatutDemande.APPROUVEE, "APPROBATION_N" + niveau, motif);
        }
    }

    @Transactional
    public void deciderDirectementDG(Long demandeId, Decision decision, String motif, Utilisateur utilisateur) {
        DemandeAchat demande = demandeService.trouver(demandeId);
        demandeService.verifierStatut(demande, StatutDemande.EN_APPROBATION);
        if (!utilisateur.aLeRole(Role.DIRECTION_GENERALE)) {
            throw new RegleMetierException("Seule la Direction Générale peut décider directement");
        }
        if (demande.getDemandeur().getId().equals(utilisateur.getId())) {
            throw new RegleMetierException("Vous ne pouvez pas approuver votre propre demande");
        }
        verifierMotif(decision, motif);

        demande.ajouterApprobation(new Approbation(demande, "DG", utilisateur, decision, motif));
        StatutDemande nouveau = decision == Decision.APPROUVEE ? StatutDemande.APPROUVEE : StatutDemande.REJETEE;
        if (decision == Decision.APPROUVEE) {
            demande.setNiveauValide(demande.getNiveauRequis());
        }
        demandeService.changerStatut(demande, nouveau, "DECISION_DG", motif);
    }

    private void verifierMotif(Decision decision, String motif) {
        if (decision == Decision.REJETEE && (motif == null || motif.isBlank())) {
            throw new RegleMetierException("Le motif est obligatoire pour un rejet");
        }
    }
}
