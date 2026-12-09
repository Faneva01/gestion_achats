package com.gestionachats.service;

import com.gestionachats.dto.DemandeForm;
import com.gestionachats.dto.DemandeForm.LigneForm;
import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.LigneDemande;
import com.gestionachats.model.Produit;
import com.gestionachats.model.Role;
import com.gestionachats.model.StatutDemande;
import com.gestionachats.model.TypeAchat;
import com.gestionachats.model.Utilisateur;
import com.gestionachats.repository.DemandeAchatRepository;
import com.gestionachats.repository.DirectionRepository;
import com.gestionachats.repository.ProduitRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DemandeService {

    private final DemandeAchatRepository demandeRepository;
    private final ProduitRepository produitRepository;
    private final DirectionRepository directionRepository;
    private final AuditService auditService;

    public DemandeService(DemandeAchatRepository demandeRepository, ProduitRepository produitRepository,
                          DirectionRepository directionRepository, AuditService auditService) {
        this.demandeRepository = demandeRepository;
        this.produitRepository = produitRepository;
        this.directionRepository = directionRepository;
        this.auditService = auditService;
    }

    public DemandeAchat trouver(Long id) {
        return demandeRepository.findById(id)
                .orElseThrow(() -> new RegleMetierException("Demande d'achat introuvable"));
    }

    public List<DemandeAchat> lister(String vue, Utilisateur utilisateur) {
        return switch (vue) {
            case "direction" -> demandeRepository.findByDirectionOrderByDateCreationDesc(utilisateur.getDirection());
            case "toutes" -> {
                verifierPeutVoirToutes(utilisateur);
                yield demandeRepository.findAllByOrderByDateCreationDesc();
            }
            default -> demandeRepository.findByDemandeurOrderByDateCreationDesc(utilisateur);
        };
    }

    public List<DemandeAchat> enCours(List<DemandeAchat> demandes) {
        List<StatutDemande> finis = List.of(StatutDemande.TERMINEE, StatutDemande.DISPATCHEE, StatutDemande.REJETEE);
        return demandes.stream().filter(demande -> !finis.contains(demande.getStatut())).toList();
    }

    public List<DemandeAchat> parStatut(StatutDemande statut) {
        return demandeRepository.findByStatutOrderByDateCreationAsc(statut);
    }

    public boolean peutVoirToutes(Utilisateur utilisateur) {
        return utilisateur.aUnDesRoles("RESP_ACHAT", "CHEF_COMPTABLE", "DIRECTION_FINANCIERE",
                "DIRECTION_GENERALE", "ADMIN", "MAGASINIER");
    }

    public void verifierAcces(DemandeAchat demande, Utilisateur utilisateur) {
        boolean memeDirection = demande.getDirection().getId().equals(utilisateur.getDirection().getId());
        if (!memeDirection && !peutVoirToutes(utilisateur)) {
            throw new RegleMetierException("Vous n'avez pas accès à cette demande");
        }
    }

    public DemandeForm formulaire(DemandeAchat demande) {
        DemandeForm form = new DemandeForm();
        if (demande != null) {
            form.setId(demande.getId());
            form.setDirectionId(demande.getDirection().getId());
            form.setType(demande.getType());
            form.setDateSouhaitee(demande.getDateSouhaitee());
            form.setJustification(demande.getJustification());
            form.setUrgent(demande.isUrgent());
            for (LigneDemande ligne : demande.getLignes()) {
                form.getLignes().add(new LigneForm(ligne.getProduit().getId(), ligne.getQuantite(), ligne.getPrixEstime()));
            }
        }
        form.completerAuMoinsUneLigne();
        return form;
    }

    @Transactional
    public DemandeAchat enregistrer(DemandeForm form, boolean soumettre, Utilisateur utilisateur) {
        verifierFormulaire(form, utilisateur);

        DemandeAchat demande;
        if (form.getId() == null) {
            String reference = Numerotation.reference("DA", demandeRepository.count() + 1);
            demande = new DemandeAchat(reference, utilisateur);
        } else {
            demande = trouver(form.getId());
            verifierBrouillonDe(demande, utilisateur);
            demande.getLignes().clear();
        }

        demande.setDirection(directionRepository.findById(form.getDirectionId())
                .orElseThrow(() -> new RegleMetierException("Direction demandeuse introuvable")));
        demande.setType(form.getType());
        demande.setDateSouhaitee(form.getDateSouhaitee());
        demande.setJustification(form.getJustification());
        demande.setUrgent(form.isUrgent());
        for (LigneForm ligneForm : form.getLignes()) {
            if (ligneForm.estRemplie()) {
                Produit produit = produitRepository.findById(ligneForm.getProduitId()).orElseThrow();
                BigDecimal prix = ligneForm.getPrixEstime() == null ? BigDecimal.ZERO : ligneForm.getPrixEstime();
                demande.ajouterLigne(new LigneDemande(produit, ligneForm.getQuantite(), prix));
            }
        }
        demandeRepository.save(demande);

        if (form.getId() == null) {
            auditService.enregistrer("CREATION_DA", demande.getReference(), null, StatutDemande.BROUILLON, null);
        }
        if (soumettre) {
            changerStatut(demande, StatutDemande.SOUMISE, "SOUMISSION_DA", null);
        }
        return demande;
    }

    @Transactional
    public void soumettre(Long id, Utilisateur utilisateur) {
        DemandeAchat demande = trouver(id);
        verifierBrouillonDe(demande, utilisateur);
        changerStatut(demande, StatutDemande.SOUMISE, "SOUMISSION_DA", null);
    }

    @Transactional
    public void supprimer(Long id, Utilisateur utilisateur) {
        DemandeAchat demande = trouver(id);
        verifierBrouillonDe(demande, utilisateur);
        auditService.enregistrer("SUPPRESSION_DA", demande.getReference(), demande.getStatut(), null, null);
        demandeRepository.delete(demande);
    }

    @Transactional
    public void changerStatut(DemandeAchat demande, StatutDemande nouveauStatut, String action, String motif) {
        StatutDemande ancien = demande.getStatut();
        demande.setStatut(nouveauStatut);
        auditService.enregistrer(action, demande.getReference(), ancien, nouveauStatut, motif);
    }

    public void verifierStatut(DemandeAchat demande, StatutDemande attendu) {
        if (demande.getStatut() != attendu) {
            throw new RegleMetierException("La demande " + demande.getReference() + " est « "
                    + demande.getStatut().getLibelle() + " » : action impossible à cette étape");
        }
    }

    private void verifierBrouillonDe(DemandeAchat demande, Utilisateur utilisateur) {
        verifierStatut(demande, StatutDemande.BROUILLON);
        if (!demande.getDemandeur().getId().equals(utilisateur.getId())) {
            throw new RegleMetierException("Seul le créateur peut modifier ce brouillon");
        }
    }

    private void verifierPeutVoirToutes(Utilisateur utilisateur) {
        if (!peutVoirToutes(utilisateur)) {
            throw new RegleMetierException("Vous ne pouvez voir que les demandes de votre direction");
        }
    }

    private void verifierFormulaire(DemandeForm form, Utilisateur utilisateur) {
        if (form.getDirectionId() == null) {
            throw new RegleMetierException("Choisissez la direction demandeuse");
        }
        if (form.getLignes().stream().noneMatch(LigneForm::estRemplie)) {
            throw new RegleMetierException("Ajoutez au moins une ligne (produit et quantité)");
        }
        if (form.getDateSouhaitee() != null && form.getDateSouhaitee().isBefore(LocalDate.now())) {
            throw new RegleMetierException("La date souhaitée ne peut pas être dans le passé");
        }
        if (form.getType() == TypeAchat.MATIERE_PREMIERE && !utilisateur.aLeRole(Role.RESP_ACHAT)) {
            throw new RegleMetierException("Seule la Direction Achats peut demander des matières premières");
        }
    }
}
