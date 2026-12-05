package com.gestionachats.repository;

import com.gestionachats.model.Direction;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DirectionRepository extends JpaRepository<Direction, Long> {

    List<Direction> findAllByOrderByNomAsc();
}
