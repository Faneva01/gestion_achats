package com.gestionachats.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Proforma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String numero;

    @ManyToOne(optional = false)
    private DemandeAchat demande;

    @ManyToOne(optional = false)
    private Fournisseur fournisseur;

    private LocalDate dateProforma;

    private int delaiLivraison;

    private int delaiPaiement;

    private int qualite;

    @Column(length = 1000)
    private String conditions;

    @OneToMany(mappedBy = "proforma", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<LigneProforma> lignes = new ArrayList<>();

    protected Proforma() {
    }

    public Proforma(DemandeAchat demande, Fournisseur fournisseur, String numero) {
        this.demande = demande;
        this.fournisseur = fournisseur;
        this.numero = numero;
    }

    public void ajouterLigne(LigneDemande ligneDemande, BigDecimal prixUnitaire) {
        lignes.add(new LigneProforma(this, ligneDemande, prixUnitaire));
    }

    public BigDecimal totalHT() {
        return lignes.stream().map(LigneProforma::montantHT).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal totalTVA() {
        return lignes.stream().map(LigneProforma::montantTVA).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal totalTTC() {
        return totalHT().add(totalTVA());
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public DemandeAchat getDemande() {
        return demande;
    }

    public Fournisseur getFournisseur() {
        return fournisseur;
    }

    public LocalDate getDateProforma() {
        return dateProforma;
    }

    public void setDateProforma(LocalDate dateProforma) {
        this.dateProforma = dateProforma;
    }

    public int getDelaiLivraison() {
        return delaiLivraison;
    }

    public void setDelaiLivraison(int delaiLivraison) {
        this.delaiLivraison = delaiLivraison;
    }

    public int getDelaiPaiement() {
        return delaiPaiement;
    }

    public void setDelaiPaiement(int delaiPaiement) {
        this.delaiPaiement = delaiPaiement;
    }

    public int getQualite() {
        return qualite;
    }

    public void setQualite(int qualite) {
        this.qualite = qualite;
    }

    public String getConditions() {
        return conditions;
    }

    public void setConditions(String conditions) {
        this.conditions = conditions;
    }

    public List<LigneProforma> getLignes() {
        return lignes;
    }
}
