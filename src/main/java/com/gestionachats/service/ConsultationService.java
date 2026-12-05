package com.gestionachats.service;

import com.gestionachats.dto.ProformaForm;
import com.gestionachats.dto.ProformaForm.PrixLigne;
import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.Fournisseur;
import com.gestionachats.model.LigneDemande;
import com.gestionachats.model.Proforma;
import com.gestionachats.model.StatutDemande;
import com.gestionachats.repository.FournisseurRepository;
import com.gestionachats.repository.ProformaRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ConsultationService {

    private final DemandeService demandeService;
    private final ProformaRepository proformaRepository;
    private final FournisseurRepository fournisseurRepository;
    private final ParametreService parametreService;
    private final SeuilService seuilService;
    private final AuditService auditService;

    public ConsultationService(DemandeService demandeService, ProformaRepository proformaRepository,
                               FournisseurRepository fournisseurRepository, ParametreService parametreService,
                               SeuilService seuilService, AuditService auditService) {
        this.demandeService = demandeService;
        this.proformaRepository = proformaRepository;
        this.fournisseurRepository = fournisseurRepository;
        this.parametreService = parametreService;
        this.seuilService = seuilService;
        this.auditService = auditService;
    }

    public List<DemandeAchat> consultationsOuvertes() {
        return demandeService.parStatut(StatutDemande.EN_CONSULTATION);
    }

    public List<Proforma> proformas(DemandeAchat demande) {
        return proformaRepository.findByDemandeOrderByIdAsc(demande);
    }

    public long nombreProformas(DemandeAchat demande) {
        return proformaRepository.countByDemande(demande);
    }

    public ProformaForm nouveauFormulaire(DemandeAchat demande) {
        ProformaForm form = new ProformaForm();
        for (LigneDemande ligne : demande.getLignes()) {
            if (ligne.quantiteAAcheter() > 0) {
                form.getPrix().add(new PrixLigne(ligne.getId(), ligne.getProduit().getDesignation(), ligne.quantiteAAcheter()));
            }
        }
        return form;
    }

    @Transactional
    public Proforma enregistrer(Long demandeId, ProformaForm form) {
        DemandeAchat demande = demandeService.trouver(demandeId);
        demandeService.verifierStatut(demande, StatutDemande.EN_CONSULTATION);
        Fournisseur fournisseur = fournisseurRepository.findById(form.getFournisseurId())
                .orElseThrow(() -> new RegleMetierException("Fournisseur introuvable"));
        if (proformaRepository.existsByDemandeAndFournisseur(demande, fournisseur)) {
            throw new RegleMetierException("Une pro-forma de " + fournisseur.getNom() + " existe déjà pour cette demande");
        }

        Proforma proforma = new Proforma(demande, fournisseur, form.getNumero());
        proforma.setDateProforma(form.getDateProforma());
        proforma.setDelaiLivraison(form.getDelaiLivraison());
        proforma.setDelaiPaiement(form.getDelaiPaiement());
        proforma.setQualite(form.getQualite());
        proforma.setConditions(form.getConditions());
        for (PrixLigne prix : form.getPrix()) {
            if (prix.getPrixUnitaire() == null || prix.getPrixUnitaire().compareTo(BigDecimal.ZERO) <= 0) {
                throw new RegleMetierException("Saisissez un prix unitaire pour chaque ligne");
            }
            LigneDemande ligne = demande.getLignes().stream()
                    .filter(l -> l.getId().equals(prix.getLigneDemandeId()))
                    .findFirst()
                    .orElseThrow();
            proforma.ajouterLigne(ligne, prix.getPrixUnitaire());
        }
        proformaRepository.save(proforma);
        auditService.enregistrer("SAISIE_PROFORMA", demande.getReference(), null, null,
                fournisseur.getNom() + " — " + form.getNumero());
        return proforma;
    }

    @Transactional
    public void supprimer(Long proformaId) {
        Proforma proforma = proformaRepository.findById(proformaId)
                .orElseThrow(() -> new RegleMetierException("Pro-forma introuvable"));
        demandeService.verifierStatut(proforma.getDemande(), StatutDemande.EN_CONSULTATION);
        proformaRepository.delete(proforma);
    }

    public void verifierNombreMinimum(DemandeAchat demande) {
        int minimum = parametreService.nombreMinimumProformas();
        if (nombreProformas(demande) < minimum) {
            throw new RegleMetierException("Il faut au moins " + minimum + " pro-formas pour comparer les fournisseurs");
        }
    }

    @Transactional
    public void choisirFournisseur(Long demandeId, Long proformaId, String justification) {
        DemandeAchat demande = demandeService.trouver(demandeId);
        demandeService.verifierStatut(demande, StatutDemande.EN_CONSULTATION);
        verifierNombreMinimum(demande);
        Proforma proforma = proformaRepository.findById(proformaId)
                .filter(p -> p.getDemande().getId().equals(demandeId))
                .orElseThrow(() -> new RegleMetierException("Pro-forma invalide"));

        demande.setProformaRetenue(proforma);
        demande.setJustificationChoix(justification);
        demande.setNiveauRequis(seuilService.niveauApprobationRequis(proforma.totalTTC()));
        demande.setNiveauValide(0);
        demandeService.changerStatut(demande, StatutDemande.EN_APPROBATION, "CHOIX_FOURNISSEUR",
                proforma.getFournisseur().getNom() + (justification == null || justification.isBlank() ? "" : " — " + justification));
    }
}
