package com.gestionachats.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

@Entity
public class Quarantaine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Reception reception;

    @ManyToOne(optional = false)
    private LigneCommande ligneCommande;

    private int quantite;

    private String motif;

    @Column(nullable = false)
    private LocalDate dateEntree = LocalDate.now();

    @Column(nullable = false)
    private LocalDate dateEcheance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private EtatQuarantaine etat = EtatQuarantaine.EN_QUARANTAINE;

    private String numeroRetour;

    protected Quarantaine() {
    }

    public Quarantaine(Reception reception, LigneCommande ligneCommande, int quantite, String motif, LocalDate dateEcheance) {
        this.reception = reception;
        this.ligneCommande = ligneCommande;
        this.quantite = quantite;
        this.motif = motif;
        this.dateEcheance = dateEcheance;
    }

    public long joursRestants() {
        return ChronoUnit.DAYS.between(LocalDate.now(), dateEcheance);
    }

    public boolean peutEtreLiberee() {
        return etat == EtatQuarantaine.EN_QUARANTAINE && joursRestants() <= 0;
    }

    public boolean estEnCours() {
        return etat == EtatQuarantaine.EN_QUARANTAINE;
    }

    public Long getId() {
        return id;
    }

    public Reception getReception() {
        return reception;
    }

    public LigneCommande getLigneCommande() {
        return ligneCommande;
    }

    public int getQuantite() {
        return quantite;
    }

    public String getMotif() {
        return motif;
    }

    public LocalDate getDateEntree() {
        return dateEntree;
    }

    public LocalDate getDateEcheance() {
        return dateEcheance;
    }

    public EtatQuarantaine getEtat() {
        return etat;
    }

    public void setEtat(EtatQuarantaine etat) {
        this.etat = etat;
    }

    public String getNumeroRetour() {
        return numeroRetour;
    }

    public void setNumeroRetour(String numeroRetour) {
        this.numeroRetour = numeroRetour;
    }
}
