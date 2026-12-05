package com.gestionachats.repository;

import com.gestionachats.model.BonCommande;
import com.gestionachats.model.Facture;
import com.gestionachats.model.Fournisseur;
import com.gestionachats.model.StatutFacture;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FactureRepository extends JpaRepository<Facture, Long> {

    List<Facture> findAllByOrderByIdDesc();

    List<Facture> findByStatutOrderByIdAsc(StatutFacture statut);

    List<Facture> findByBonCommandeOrderByIdAsc(BonCommande bonCommande);

    boolean existsByFournisseurAndNumeroIgnoreCase(Fournisseur fournisseur, String numero);
}
