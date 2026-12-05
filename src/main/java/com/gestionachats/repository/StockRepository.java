package com.gestionachats.repository;

import com.gestionachats.model.Produit;
import com.gestionachats.model.Stock;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface StockRepository extends JpaRepository<Stock, Long> {

    Optional<Stock> findByProduit(Produit produit);

    List<Stock> findAllByOrderByProduitDesignationAsc();
}
