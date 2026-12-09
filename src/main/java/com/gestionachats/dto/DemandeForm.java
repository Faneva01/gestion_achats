package com.gestionachats.dto;

import com.gestionachats.model.TypeAchat;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;

public class DemandeForm {

    private Long id;
    private Long directionId;
    private TypeAchat type = TypeAchat.HORS_MATIERE;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate dateSouhaitee;
    private String justification;
    private boolean urgent;
    private List<LigneForm> lignes = new ArrayList<>();

    public static class LigneForm {

        private Long produitId;
        private Integer quantite;
        private BigDecimal prixEstime;

        public LigneForm() {
        }

        public LigneForm(Long produitId, Integer quantite, BigDecimal prixEstime) {
            this.produitId = produitId;
            this.quantite = quantite;
            this.prixEstime = prixEstime;
        }

        public boolean estRemplie() {
            return produitId != null && quantite != null && quantite > 0;
        }

        public Long getProduitId() {
            return produitId;
        }

        public void setProduitId(Long produitId) {
            this.produitId = produitId;
        }

        public Integer getQuantite() {
            return quantite;
        }

        public void setQuantite(Integer quantite) {
            this.quantite = quantite;
        }

        public BigDecimal getPrixEstime() {
            return prixEstime;
        }

        public void setPrixEstime(BigDecimal prixEstime) {
            this.prixEstime = prixEstime;
        }
    }

    /** Au moins une ligne affichée : les lignes supplémentaires s'ajoutent côté interface. */
    public void completerAuMoinsUneLigne() {
        if (lignes.isEmpty()) {
            lignes.add(new LigneForm());
        }
    }

    public Long getDirectionId() {
        return directionId;
    }

    public void setDirectionId(Long directionId) {
        this.directionId = directionId;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public List<LigneForm> getLignes() {
        return lignes;
    }

    public void setLignes(List<LigneForm> lignes) {
        this.lignes = lignes;
    }
}
