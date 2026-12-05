package com.gestionachats.repository;

import com.gestionachats.model.Reclamation;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReclamationRepository extends JpaRepository<Reclamation, Long> {

    List<Reclamation> findAllByOrderByDateDesc();
}
