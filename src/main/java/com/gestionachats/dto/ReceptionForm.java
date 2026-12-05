package com.gestionachats.dto;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

public class ReceptionForm {

    private String numeroBL;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateLivraison = LocalDate.now();

    private List<LigneForm> lignes = new ArrayList<>();

    public static class LigneForm {

        private Long ligneCommandeId;
        private String produit;
        private int commande;
        private int reste;
        private int quantiteBL;
        private int quantiteRecue;
        private int quantiteAcceptee;
        private int quantiteRefusee;
        private int quantiteQuarantaine;
        private String motif;

        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate echeanceQuarantaine;

        public LigneForm() {
        }

        public LigneForm(Long ligneCommandeId, String produit, int commande, int reste) {
            this.ligneCommandeId = ligneCommandeId;
            this.produit = produit;
            this.commande = commande;
            this.reste = reste;
            this.quantiteBL = reste;
            this.quantiteRecue = reste;
            this.quantiteAcceptee = reste;
        }

        public boolean estControlee() {
            return quantiteRecue == quantiteAcceptee + quantiteRefusee + quantiteQuarantaine;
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

        public int getCommande() {
            return commande;
        }

        public void setCommande(int commande) {
            this.commande = commande;
        }

        public int getReste() {
            return reste;
        }

        public void setReste(int reste) {
            this.reste = reste;
        }

        public int getQuantiteBL() {
            return quantiteBL;
        }

        public void setQuantiteBL(int quantiteBL) {
            this.quantiteBL = quantiteBL;
        }

        public int getQuantiteRecue() {
            return quantiteRecue;
        }

        public void setQuantiteRecue(int quantiteRecue) {
            this.quantiteRecue = quantiteRecue;
        }

        public int getQuantiteAcceptee() {
            return quantiteAcceptee;
        }

        public void setQuantiteAcceptee(int quantiteAcceptee) {
            this.quantiteAcceptee = quantiteAcceptee;
        }

        public int getQuantiteRefusee() {
            return quantiteRefusee;
        }

        public void setQuantiteRefusee(int quantiteRefusee) {
            this.quantiteRefusee = quantiteRefusee;
        }

        public int getQuantiteQuarantaine() {
            return quantiteQuarantaine;
        }

        public void setQuantiteQuarantaine(int quantiteQuarantaine) {
            this.quantiteQuarantaine = quantiteQuarantaine;
        }

        public String getMotif() {
            return motif;
        }

        public void setMotif(String motif) {
            this.motif = motif;
        }

        public LocalDate getEcheanceQuarantaine() {
            return echeanceQuarantaine;
        }

        public void setEcheanceQuarantaine(LocalDate echeanceQuarantaine) {
            this.echeanceQuarantaine = echeanceQuarantaine;
        }
    }

    public String getNumeroBL() {
        return numeroBL;
    }

    public void setNumeroBL(String numeroBL) {
        this.numeroBL = numeroBL;
    }

    public LocalDate getDateLivraison() {
        return dateLivraison;
    }

    public void setDateLivraison(LocalDate dateLivraison) {
        this.dateLivraison = dateLivraison;
    }

    public List<LigneForm> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneForm> lignes) {
        this.lignes = lignes;
    }
}
