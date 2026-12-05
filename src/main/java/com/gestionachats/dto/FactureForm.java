package com.gestionachats.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

public class FactureForm {

    private String numero;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateFacture = LocalDate.now();

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateEcheance;

    private List<LigneForm> lignes = new ArrayList<>();

    public static class LigneForm {

        private Long ligneCommandeId;
        private String produit;
        private int quantiteAFacturer;
        private int quantite;
        private BigDecimal prixUnitaire;
        private BigDecimal tauxTva;

        public LigneForm() {
        }

        public LigneForm(Long ligneCommandeId, String produit, int quantiteAFacturer, BigDecimal prixUnitaire, BigDecimal tauxTva) {
            this.ligneCommandeId = ligneCommandeId;
            this.produit = produit;
            this.quantiteAFacturer = quantiteAFacturer;
            this.quantite = quantiteAFacturer;
            this.prixUnitaire = prixUnitaire;
            this.tauxTva = tauxTva;
        }

        public Long getLigneCommandeId() {
            return ligneCommandeId;
        }

        public void setLigneCommandeId(Long ligneCommandeId) {
            this.ligneCommandeId = ligneCommandeId;
        }

        public String getProduit() {
            return produit;
        }

        public void setProduit(String produit) {
            this.produit = produit;
        }

        public int getQuantiteAFacturer() {
            return quantiteAFacturer;
        }

        public void setQuantiteAFacturer(int quantiteAFacturer) {
            this.quantiteAFacturer = quantiteAFacturer;
        }

        public int getQuantite() {
            return quantite;
        }

        public void setQuantite(int quantite) {
            this.quantite = quantite;
        }

        public BigDecimal getPrixUnitaire() {
            return prixUnitaire;
        }

        public void setPrixUnitaire(BigDecimal prixUnitaire) {
            this.prixUnitaire = prixUnitaire;
        }

        public BigDecimal getTauxTva() {
            return tauxTva;
        }

        public void setTauxTva(BigDecimal tauxTva) {
            this.tauxTva = tauxTva;
        }
    }

    public String getNumero() {
        return numero;
    }

    public void setNumero(String numero) {
        this.numero = numero;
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

    public List<LigneForm> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneForm> lignes) {
        this.lignes = lignes;
    }
}
