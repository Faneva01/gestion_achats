package com.gestionachats.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"fournisseur_id", "numero"}))
public class Facture {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String numero;

    @ManyToOne(optional = false)
    private Fournisseur fournisseur;

    @ManyToOne(optional = false)
    private BonCommande bonCommande;

    private LocalDate dateFacture;

    private LocalDate dateEcheance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutFacture statut;

    private BigDecimal montantAPayer;

    @Enumerated(EnumType.STRING)
    private DecisionFacture decision;

    @Column(length = 1000)
    private String motifDecision;

    @OneToMany(mappedBy = "facture", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<LigneFacture> lignes = new ArrayList<>();

    @OneToMany(mappedBy = "facture", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<Paiement> paiements = new ArrayList<>();

    protected Facture() {
    }

    public Facture(String numero, BonCommande bonCommande) {
        this.numero = numero;
        this.bonCommande = bonCommande;
        this.fournisseur = bonCommande.getFournisseur();
    }

    public void ajouterLigne(LigneFacture ligne) {
        lignes.add(ligne);
    }

    public boolean estConforme() {
        return lignes.stream().allMatch(LigneFacture::isConforme);
    }

    public BigDecimal totalHT() {
        return lignes.stream().map(LigneFacture::montantHT).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal totalTVA() {
        return lignes.stream().map(LigneFacture::montantTVA).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal totalTTC() {
        return totalHT().add(totalTVA());
    }

    public void ajouterPaiement(Paiement paiement) {
        paiements.add(paiement);
    }

    public BigDecimal montantPaye() {
        return paiements.stream().map(Paiement::getMontant).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal resteAPayer() {
        return montantAPayer == null ? BigDecimal.ZERO : montantAPayer.subtract(montantPaye());
    }

    public boolean estPayable() {
        return statut == StatutFacture.A_PAYER || statut == StatutFacture.PARTIELLEMENT_PAYEE;
    }

    public boolean estTraitee() {
        return statut == StatutFacture.SOLDEE || statut == StatutFacture.REJETEE;
    }

    public BigDecimal montantPayableAccepte() {
        return lignes.stream().map(LigneFacture::montantPayableTTC).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public Fournisseur getFournisseur() {
        return fournisseur;
    }

    public BonCommande getBonCommande() {
        return bonCommande;
    }

    public LocalDate getDateFacture() {
        return dateFacture;
    }

    public void setDateFacture(LocalDate dateFacture) {
        this.dateFacture = dateFacture;
    }

    public LocalDate getDateEcheance() {
        return dateEcheance;
    }

    public void setDateEcheance(LocalDate dateEcheance) {
        this.dateEcheance = dateEcheance;
    }

    public StatutFacture getStatut() {
        return statut;
    }

    public void setStatut(StatutFacture statut) {
        this.statut = statut;
    }

    public BigDecimal getMontantAPayer() {
        return montantAPayer;
    }

    public void setMontantAPayer(BigDecimal montantAPayer) {
        this.montantAPayer = montantAPayer;
    }

    public DecisionFacture getDecision() {
        return decision;
    }

    public void setDecision(DecisionFacture decision) {
        this.decision = decision;
    }

    public String getMotifDecision() {
        return motifDecision;
    }

    public void setMotifDecision(String motifDecision) {
        this.motifDecision = motifDecision;
    }

    public List<LigneFacture> getLignes() {
        return lignes;
    }

    public List<Paiement> getPaiements() {
        return paiements;
    }
}
