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
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
public class Reception {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String numero;

    @ManyToOne(optional = false)
    private BonCommande bonCommande;

    @Column(nullable = false)
    private String numeroBL;

    private LocalDate dateLivraison;

    @Column(nullable = false)
    private LocalDate dateReception = LocalDate.now();

    @ManyToOne(optional = false)
    private Utilisateur receptionnaire;

    private String numeroRetour;

    private String numeroResteALivrer;

    private boolean resteALivrerOuvert;

    @OneToMany(mappedBy = "reception", cascade = CascadeType.ALL)
    @OrderBy("id")
    private List<LigneReception> lignes = new ArrayList<>();

    protected Reception() {
    }

    public Reception(String numero, BonCommande bonCommande, String numeroBL, Utilisateur receptionnaire) {
        this.numero = numero;
        this.bonCommande = bonCommande;
        this.numeroBL = numeroBL;
        this.receptionnaire = receptionnaire;
    }

    public void ajouterLigne(LigneReception ligne) {
        lignes.add(ligne);
    }

    public List<LigneReception> lignesRefusees() {
        return lignes.stream().filter(ligne -> ligne.getQuantiteRefusee() > 0).toList();
    }

    public List<LigneReception> lignesResteALivrer() {
        return lignes.stream().filter(ligne -> ligne.getResteApres() > 0).toList();
    }

    public void ouvrirResteALivrer(String numero) {
        this.numeroResteALivrer = numero;
        this.resteALivrerOuvert = true;
    }

    public void fermerResteALivrer() {
        this.resteALivrerOuvert = false;
    }

    public Long getId() {
        return id;
    }

    public String getNumero() {
        return numero;
    }

    public BonCommande getBonCommande() {
        return bonCommande;
    }

    public String getNumeroBL() {
        return numeroBL;
    }

    public LocalDate getDateLivraison() {
        return dateLivraison;
    }

    public void setDateLivraison(LocalDate dateLivraison) {
        this.dateLivraison = dateLivraison;
    }

    public LocalDate getDateReception() {
        return dateReception;
    }

    public Utilisateur getReceptionnaire() {
        return receptionnaire;
    }

    public String getNumeroRetour() {
        return numeroRetour;
    }

    public void setNumeroRetour(String numeroRetour) {
        this.numeroRetour = numeroRetour;
    }

    public String getNumeroResteALivrer() {
        return numeroResteALivrer;
    }

    public boolean isResteALivrerOuvert() {
        return resteALivrerOuvert;
    }

    public List<LigneReception> getLignes() {
        return lignes;
    }
}
