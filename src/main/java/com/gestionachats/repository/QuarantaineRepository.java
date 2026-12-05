package com.gestionachats.repository;

import com.gestionachats.model.EtatQuarantaine;
import com.gestionachats.model.Quarantaine;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface QuarantaineRepository extends JpaRepository<Quarantaine, Long> {

    List<Quarantaine> findAllByOrderByEtatAscDateEcheanceAsc();

    long countByEtat(EtatQuarantaine etat);
}
