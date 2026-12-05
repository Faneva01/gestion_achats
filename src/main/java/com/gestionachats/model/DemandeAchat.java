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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
public class DemandeAchat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String reference;

    @ManyToOne(optional = false)
    private Utilisateur demandeur;

    @ManyToOne(optional = false)
    private Direction direction;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeAchat type;

    private LocalDate dateSouhaitee;

    @Column(length = 1000)
    private String justification;

    private boolean urgent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutDemande statut = StatutDemande.BROUILLON;

    @Column(nullable = false)
    private LocalDateTime dateCreation = LocalDateTime.now();

    @OneToMany(mappedBy = "demande", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<LigneDemande> lignes = new ArrayList<>();

    @OneToMany(mappedBy = "demande", cascade = CascadeType.ALL)
    @OrderBy("date")
    private List<Approbation> approbations = new ArrayList<>();

    protected DemandeAchat() {
    }

    public DemandeAchat(String reference, Utilisateur demandeur) {
        this.reference = reference;
        this.demandeur = demandeur;
        this.direction = demandeur.getDirection();
    }

    public BigDecimal montantEstime() {
        return lignes.stream()
                .map(LigneDemande::montantEstime)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void ajouterLigne(LigneDemande ligne) {
        ligne.setDemande(this);
        lignes.add(ligne);
    }

    public void ajouterApprobation(Approbation approbation) {
        approbations.add(approbation);
    }

    public boolean estDansLeFlux(StatutDemande etape) {
        return statut != StatutDemande.REJETEE && statut.getOrdre() >= etape.getOrdre();
    }

    public Long getId() {
        return id;
    }

    public String getReference() {
        return reference;
    }

    public Utilisateur getDemandeur() {
        return demandeur;
    }

    public Direction getDirection() {
        return direction;
    }

    public TypeAchat getType() {
        return type;
    }

    public void setType(TypeAchat type) {
        this.type = type;
    }

    public LocalDate getDateSouhaitee() {
        return dateSouhaitee;
    }

    public void setDateSouhaitee(LocalDate dateSouhaitee) {
        this.dateSouhaitee = dateSouhaitee;
    }

    public String getJustification() {
        return justification;
    }

    public void setJustification(String justification) {
        this.justification = justification;
    }

    public boolean isUrgent() {
        return urgent;
    }

    public void setUrgent(boolean urgent) {
        this.urgent = urgent;
    }

    public StatutDemande getStatut() {
        return statut;
    }

    public void setStatut(StatutDemande statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public List<LigneDemande> getLignes() {
        return lignes;
    }

    public List<Approbation> getApprobations() {
        return approbations;
    }
}
