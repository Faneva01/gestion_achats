package com.gestionachats.repository;

import com.gestionachats.model.MouvementStock;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MouvementStockRepository extends JpaRepository<MouvementStock, Long> {

    List<MouvementStock> findTop200ByOrderByDateDesc();
}
