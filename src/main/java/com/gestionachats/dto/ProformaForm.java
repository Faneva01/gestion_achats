package com.gestionachats.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

public class ProformaForm {

    private Long fournisseurId;
    private String numero;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateProforma = LocalDate.now();
    private int delaiLivraison;
    private int delaiPaiement;
    private int qualite = 3;
    private String conditions;
    private List<PrixLigne> prix = new ArrayList<>();

    public static class PrixLigne {

        private Long ligneDemandeId;
        private String produit;
        private int quantite;
        private BigDecimal prixUnitaire;

        public PrixLigne() {
        }

        public PrixLigne(Long ligneDemandeId, String produit, int quantite) {
            this.ligneDemandeId = ligneDemandeId;
            this.produit = produit;
            this.quantite = quantite;
        }

        public String getProduit() {
            return produit;
        }

        public int getQuantite() {
            return quantite;
        }

        public Long getLigneDemandeId() {
            return ligneDemandeId;
        }

        public void setLigneDemandeId(Long ligneDemandeId) {
            this.ligneDemandeId = ligneDemandeId;
        }

        public BigDecimal getPrixUnitaire() {
            return prixUnitaire;
        }

        public void setPrixUnitaire(BigDecimal prixUnitaire) {
            this.prixUnitaire = prixUnitaire;
        }
    }

    public Long getFournisseurId() {
        return fournisseurId;
    }

    public void setFournisseurId(Long fournisseurId) {
        this.fournisseurId = fournisseurId;
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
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

    public List<PrixLigne> getPrix() {
        return prix;
    }

    public void setPrix(List<PrixLigne> prix) {
        this.prix = prix;
    }
}
