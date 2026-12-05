package com.gestionachats.repository;

import com.gestionachats.model.SeuilValidation;
import com.gestionachats.model.TypeSeuil;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SeuilValidationRepository extends JpaRepository<SeuilValidation, Long> {

    List<SeuilValidation> findByTypeOrderByNiveauAsc(TypeSeuil type);
}
