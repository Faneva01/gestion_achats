package com.gestionachats.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

@Entity
public class Reclamation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private LigneCommande ligneCommande;

    private String destinataire;

    private String objet;

    private String motif;

    private int quantite;

    @Column(length = 3000)
    private String message;

    @Column(length = 1000)
    private String commentaire;

    @ManyToOne
    private Utilisateur auteur;

    private LocalDateTime date;

    private boolean envoyee;

    public Reclamation() {
    }

    public String lienMailto() {
        return "mailto:" + (destinataire == null ? "" : destinataire)
                + "?subject=" + encoder(objet) + "&body=" + encoder(message);
    }

    private static String encoder(String texte) {
        return URLEncoder.encode(texte == null ? "" : texte, StandardCharsets.UTF_8).replace("+", "%20");
    }

    public Long getId() {
        return id;
    }

    public LigneCommande getLigneCommande() {
        return ligneCommande;
    }

    public void setLigneCommande(LigneCommande ligneCommande) {
        this.ligneCommande = ligneCommande;
    }

    public String getDestinataire() {
        return destinataire;
    }

    public void setDestinataire(String destinataire) {
        this.destinataire = destinataire;
    }

    public String getObjet() {
        return objet;
    }

    public void setObjet(String objet) {
        this.objet = objet;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getCommentaire() {
        return commentaire;
    }

    public void setCommentaire(String commentaire) {
        this.commentaire = commentaire;
    }

    public Utilisateur getAuteur() {
        return auteur;
    }

    public void setAuteur(Utilisateur auteur) {
        this.auteur = auteur;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }

    public boolean isEnvoyee() {
        return envoyee;
    }

    public void marquerEnvoyee() {
        this.envoyee = true;
    }
}
