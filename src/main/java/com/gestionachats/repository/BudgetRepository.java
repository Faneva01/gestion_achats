package com.gestionachats.repository;

import com.gestionachats.model.Budget;
import com.gestionachats.model.Direction;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    Optional<Budget> findByDirectionAndAnnee(Direction direction, int annee);

    List<Budget> findAllByOrderByAnneeDescDirectionNomAsc();
}
