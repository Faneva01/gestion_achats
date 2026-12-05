package com.gestionachats.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;

@Entity
public class LigneReception {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Reception reception;

    @ManyToOne(optional = false)
    private LigneCommande ligneCommande;

    private int quantiteBL;

    private int quantiteRecue;

    private int quantiteAcceptee;

    private int quantiteRefusee;

    private int quantiteQuarantaine;

    private String motif;

    private int resteApres;

    protected LigneReception() {
    }

    public LigneReception(Reception reception, LigneCommande ligneCommande, int quantiteBL, int quantiteRecue,
                          int quantiteAcceptee, int quantiteRefusee, int quantiteQuarantaine, String motif) {
        this.reception = reception;
        this.ligneCommande = ligneCommande;
        this.quantiteBL = quantiteBL;
        this.quantiteRecue = quantiteRecue;
        this.quantiteAcceptee = quantiteAcceptee;
        this.quantiteRefusee = quantiteRefusee;
        this.quantiteQuarantaine = quantiteQuarantaine;
        this.motif = motif;
        this.resteApres = ligneCommande.resteALivrer() - quantiteAcceptee - quantiteQuarantaine;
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

    public int getQuantiteBL() {
        return quantiteBL;
    }

    public int getQuantiteRecue() {
        return quantiteRecue;
    }

    public int getQuantiteAcceptee() {
        return quantiteAcceptee;
    }

    public int getQuantiteRefusee() {
        return quantiteRefusee;
    }

    public int getQuantiteQuarantaine() {
        return quantiteQuarantaine;
    }

    public String getMotif() {
        return motif;
    }

    public int getResteApres() {
        return resteApres;
    }
}
