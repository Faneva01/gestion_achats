package com.gestionachats.service;

import com.gestionachats.model.JournalAudit;
import com.gestionachats.model.Utilisateur;
import com.gestionachats.repository.JournalAuditRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class AuditService {

    private final JournalAuditRepository journalRepository;
    private final UtilisateurConnecte utilisateurConnecte;

    public AuditService(JournalAuditRepository journalRepository, UtilisateurConnecte utilisateurConnecte) {
        this.journalRepository = journalRepository;
        this.utilisateurConnecte = utilisateurConnecte;
    }

    public void enregistrer(String action, String document, Object ancienEtat, Object nouvelEtat, String motif) {
        Utilisateur utilisateur = utilisateurConnecte.get();
        String auteur = utilisateur == null ? "Système" : utilisateur.getNom();
        journalRepository.save(new JournalAudit(auteur, action, document,
                ancienEtat == null ? null : ancienEtat.toString(),
                nouvelEtat == null ? null : nouvelEtat.toString(),
                motif));
    }

    public List<JournalAudit> rechercher(String document) {
        if (document == null || document.isBlank()) {
            return journalRepository.findTop200ByOrderByDateDesc();
        }
        return journalRepository.findTop200ByDocumentContainingIgnoreCaseOrderByDateDesc(document.trim());
    }

    public List<JournalAudit> historique(String document) {
        return journalRepository.findByDocumentOrderByDateAsc(document);
    }
}
