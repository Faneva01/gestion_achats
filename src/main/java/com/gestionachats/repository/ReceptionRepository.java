package com.gestionachats.repository;

import com.gestionachats.model.BonCommande;
import com.gestionachats.model.Reception;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReceptionRepository extends JpaRepository<Reception, Long> {

    List<Reception> findAllByOrderByIdDesc();

    List<Reception> findByBonCommandeOrderByIdAsc(BonCommande bonCommande);

    long countByNumeroRetourIsNotNull();

    long countByNumeroResteALivrerIsNotNull();
}
