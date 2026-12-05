package com.gestionachats.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDateTime;

@Entity
public class JournalAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime date;

    @Column(nullable = false)
    private String utilisateur;

    @Column(nullable = false)
    private String action;

    @Column(nullable = false)
    private String document;

    private String ancienEtat;

    private String nouvelEtat;

    @Column(length = 1000)
    private String motif;

    protected JournalAudit() {
    }

    public JournalAudit(String utilisateur, String action, String document,
                        String ancienEtat, String nouvelEtat, String motif) {
        this.date = LocalDateTime.now();
        this.utilisateur = utilisateur;
        this.action = action;
        this.document = document;
        this.ancienEtat = ancienEtat;
        this.nouvelEtat = nouvelEtat;
        this.motif = motif;
    }

    public Long getId() {
        return id;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getUtilisateur() {
        return utilisateur;
    }

    public String getAction() {
        return action;
    }

    public String getDocument() {
        return document;
    }

    public String getAncienEtat() {
        return ancienEtat;
    }

    public String getNouvelEtat() {
        return nouvelEtat;
    }

    public String getMotif() {
        return motif;
    }
}
