package com.gestionachats.service;

import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.BonCommande;
import com.gestionachats.model.LigneCommande;
import com.gestionachats.model.Reception;
import com.gestionachats.model.Reclamation;
import com.gestionachats.model.Utilisateur;
import com.gestionachats.repository.ReclamationRepository;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReclamationService {

    private final ReclamationRepository reclamationRepository;
    private final CommandeService commandeService;
    private final ReceptionService receptionService;
    private final MailService mailService;
    private final AuditService auditService;

    public ReclamationService(ReclamationRepository reclamationRepository, CommandeService commandeService,
                              ReceptionService receptionService, MailService mailService,
                              AuditService auditService) {
        this.reclamationRepository = reclamationRepository;
        this.commandeService = commandeService;
        this.receptionService = receptionService;
        this.mailService = mailService;
        this.auditService = auditService;
    }

    public List<Reclamation> toutes() {
        return reclamationRepository.findAllByOrderByDateDesc();
    }

    public Reclamation trouver(Long id) {
        return reclamationRepository.findById(id)
                .orElseThrow(() -> new RegleMetierException("Réclamation introuvable"));
    }

    public Reclamation preremplir(Long commandeId, Long ligneId) {
        BonCommande commande = commandeService.trouver(commandeId);
        LigneCommande ligne = commande.ligne(ligneId);
        int nonConforme = ligne.getQuantiteRefusee() + ligne.getQuantiteQuarantaine();

        Reclamation reclamation = new Reclamation();
        reclamation.setLigneCommande(ligne);
        reclamation.setDestinataire(commande.getFournisseur().getEmail());
        reclamation.setObjet("Réclamation " + commande.getNumero() + " — " + ligne.getProduit().getDesignation());
        reclamation.setQuantite(nonConforme > 0 ? nonConforme : ligne.resteALivrer());
        reclamation.setMotif(nonConforme > 0 ? "Défectueux" : "Manquant");
        reclamation.setMessage(messageParDefaut(commande, ligne, nonConforme));
        return reclamation;
    }

    @Transactional
    public Reclamation enregistrer(Long commandeId, Long ligneId, Reclamation saisie, Utilisateur auteur) {
        if (saisie.getMessage() == null || saisie.getMessage().isBlank()) {
            throw new RegleMetierException("Le message de la réclamation est obligatoire");
        }
        LigneCommande ligne = commandeService.trouver(commandeId).ligne(ligneId);
        saisie.setLigneCommande(ligne);
        saisie.setAuteur(auteur);
        saisie.setDate(LocalDateTime.now());
        if (mailService.envoyer(saisie.getDestinataire(), saisie.getObjet(), saisie.getMessage())) {
            saisie.marquerEnvoyee();
        }
        reclamationRepository.save(saisie);
        auditService.enregistrer("RECLAMATION", ligne.getBonCommande().getNumero(), null,
                saisie.getMotif() + " × " + saisie.getQuantite(), saisie.getCommentaire());
        return saisie;
    }

    private String messageParDefaut(BonCommande commande, LigneCommande ligne, int nonConforme) {
        List<Reception> receptions = receptionService.receptionsDe(commande);
        String livraison = receptions.isEmpty() ? "" : " à la livraison " + receptions.getLast().getNumeroBL();
        String constat = nonConforme > 0
                ? nonConforme + " unité(s) de « " + ligne.getProduit().getDesignation() + " » sur "
                  + ligne.getQuantiteRecue() + " reçue(s) ne sont pas conformes."
                : ligne.resteALivrer() + " unité(s) de « " + ligne.getProduit().getDesignation()
                  + " » restent à livrer sur " + ligne.getQuantite() + " commandée(s).";
        return "Madame, Monsieur,\n\n"
                + "Suite" + livraison + " relative à notre bon de commande " + commande.getNumero()
                + ", nous constatons que " + constat + "\n"
                + "Nous vous prions de bien vouloir procéder à leur remplacement ou à leur livraison dans les meilleurs délais.\n\n"
                + "Cordialement,\nService Achat";
    }
}
