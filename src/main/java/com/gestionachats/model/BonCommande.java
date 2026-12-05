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
import java.util.ArrayList;
import java.util.List;

@Entity
public class BonCommande {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String numero;

    @ManyToOne(optional = false)
    private DemandeAchat demande;

    @ManyToOne(optional = false)
    private Proforma proforma;

    @ManyToOne(optional = false)
    private Fournisseur fournisseur;

    @Column(nullable = false)
    private LocalDate dateCommande = LocalDate.now();

    private LocalDate dateLivraisonPrevue;

    private int delaiPaiement;

    private String adresseLivraison;

    @Column(length = 1000)
    private String conditions;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatutCommande statut = StatutCommande.ENVOYE;

    @OneToMany(mappedBy = "bonCommande", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<LigneCommande> lignes = new ArrayList<>();

    protected BonCommande() {
    }

    public BonCommande(String numero, DemandeAchat demande) {
        this.numero = numero;
        this.demande = demande;
        this.proforma = demande.getProformaRetenue();
        this.fournisseur = proforma.getFournisseur();
        this.delaiPaiement = proforma.getDelaiPaiement();
        for (LigneProforma ligne : proforma.getLignes()) {
            lignes.add(new LigneCommande(this, ligne));
        }
    }

    public boolean estEntierementLivre() {
        return lignes.stream().allMatch(ligne -> ligne.resteALivrer() == 0);
    }

    public boolean resteAFacturer() {
        return lignes.stream().anyMatch(ligne -> ligne.quantiteAFacturer() > 0);
    }

    public LigneCommande ligne(Long ligneId) {
        return lignes.stream().filter(ligne -> ligne.getId().equals(ligneId)).findFirst().orElseThrow();
    }

    public BigDecimal totalHT() {
        return lignes.stream().map(LigneCommande::montantHT).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal totalTVA() {
        return lignes.stream().map(LigneCommande::montantTVA).reduce(BigDecimal.ZERO, BigDecimal::add);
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

    public Proforma getProforma() {
        return proforma;
    }

    public Fournisseur getFournisseur() {
        return fournisseur;
    }

    public LocalDate getDateCommande() {
        return dateCommande;
    }

    public LocalDate getDateLivraisonPrevue() {
        return dateLivraisonPrevue;
    }

    public void setDateLivraisonPrevue(LocalDate dateLivraisonPrevue) {
        this.dateLivraisonPrevue = dateLivraisonPrevue;
    }

    public int getDelaiPaiement() {
        return delaiPaiement;
    }

    public String getAdresseLivraison() {
        return adresseLivraison;
    }

    public void setAdresseLivraison(String adresseLivraison) {
        this.adresseLivraison = adresseLivraison;
    }

    public String getConditions() {
        return conditions;
    }

    public void setConditions(String conditions) {
        this.conditions = conditions;
    }

    public StatutCommande getStatut() {
        return statut;
    }

    public void setStatut(StatutCommande statut) {
        this.statut = statut;
    }

    public List<LigneCommande> getLignes() {
        return lignes;
    }
}
