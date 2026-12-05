package com.gestionachats.service;

import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.MouvementStock;
import com.gestionachats.model.Produit;
import com.gestionachats.model.Stock;
import com.gestionachats.model.TypeMouvement;
import com.gestionachats.model.Utilisateur;
import com.gestionachats.repository.MouvementStockRepository;
import com.gestionachats.repository.StockRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private final StockRepository stockRepository;
    private final MouvementStockRepository mouvementRepository;
    private final UtilisateurConnecte utilisateurConnecte;

    public StockService(StockRepository stockRepository, MouvementStockRepository mouvementRepository,
                        UtilisateurConnecte utilisateurConnecte) {
        this.stockRepository = stockRepository;
        this.mouvementRepository = mouvementRepository;
        this.utilisateurConnecte = utilisateurConnecte;
    }

    public List<Stock> etat() {
        return stockRepository.findAllByOrderByProduitDesignationAsc();
    }

    public List<MouvementStock> derniersMouvements() {
        return mouvementRepository.findTop200ByOrderByDateDesc();
    }

    public List<Stock> sousLeSeuil() {
        return etat().stream().filter(Stock::sousLeSeuil).toList();
    }

    public int disponible(Produit produit) {
        return stockRepository.findByProduit(produit).map(Stock::getQuantiteDisponible).orElse(0);
    }

    @Transactional
    public void entrer(Produit produit, int quantite, String document) {
        stockDe(produit).ajouterDisponible(quantite);
        tracer(produit, TypeMouvement.ENTREE, quantite, document);
    }

    @Transactional
    public void sortir(Produit produit, int quantite, String document) {
        Stock stock = stockDe(produit);
        if (stock.getQuantiteDisponible() < quantite) {
            throw new RegleMetierException("Stock insuffisant pour " + produit.getDesignation());
        }
        stock.retirerDisponible(quantite);
        tracer(produit, TypeMouvement.SORTIE, quantite, document);
    }

    @Transactional
    public void entrerEnQuarantaine(Produit produit, int quantite, String document) {
        stockDe(produit).ajouterQuarantaine(quantite);
        tracer(produit, TypeMouvement.ENTREE_QUARANTAINE, quantite, document);
    }

    @Transactional
    public void libererDeQuarantaine(Produit produit, int quantite, String document) {
        Stock stock = stockDe(produit);
        stock.retirerQuarantaine(quantite);
        stock.ajouterDisponible(quantite);
        tracer(produit, TypeMouvement.LIBERATION_QUARANTAINE, quantite, document);
    }

    @Transactional
    public void sortirDeQuarantaine(Produit produit, int quantite, String document) {
        stockDe(produit).retirerQuarantaine(quantite);
        tracer(produit, TypeMouvement.SORTIE_QUARANTAINE, quantite, document);
    }

    @Transactional
    public void tracerRetourFournisseur(Produit produit, int quantite, String document) {
        tracer(produit, TypeMouvement.RETOUR_FOURNISSEUR, quantite, document);
    }

    private Stock stockDe(Produit produit) {
        return stockRepository.findByProduit(produit)
                .orElseGet(() -> stockRepository.save(new Stock(produit)));
    }

    private void tracer(Produit produit, TypeMouvement type, int quantite, String document) {
        Utilisateur utilisateur = utilisateurConnecte.get();
        String auteur = utilisateur == null ? "Système" : utilisateur.getNom();
        mouvementRepository.save(new MouvementStock(produit, type, quantite, document, auteur));
    }
}
