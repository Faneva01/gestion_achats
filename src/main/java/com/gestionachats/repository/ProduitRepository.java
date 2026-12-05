package com.gestionachats.repository;

import com.gestionachats.model.Produit;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProduitRepository extends JpaRepository<Produit, Long> {

    List<Produit> findAllByOrderByDesignationAsc();

    boolean existsByCode(String code);
}
