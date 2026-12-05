package com.gestionachats.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDateTime;

@Entity
public class Approbation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private DemandeAchat demande;

    @Column(nullable = false)
    private String etape;

    @ManyToOne(optional = false)
    private Utilisateur approbateur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Decision decision;

    @Column(length = 1000)
    private String motif;

    @Column(nullable = false)
    private LocalDateTime date = LocalDateTime.now();

    protected Approbation() {
    }

    public Approbation(DemandeAchat demande, String etape, Utilisateur approbateur, Decision decision, String motif) {
        this.demande = demande;
        this.etape = etape;
        this.approbateur = approbateur;
        this.decision = decision;
        this.motif = motif;
    }

    public Long getId() {
        return id;
    }

    public DemandeAchat getDemande() {
        return demande;
    }

    public String getEtape() {
        return etape;
    }

    public Utilisateur getApprobateur() {
        return approbateur;
    }

    public Decision getDecision() {
        return decision;
    }

    public String getMotif() {
        return motif;
    }

    public LocalDateTime getDate() {
        return date;
    }
}
