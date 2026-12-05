package com.gestionachats.repository;

import com.gestionachats.model.Direction;
import com.gestionachats.model.Role;
import com.gestionachats.model.Utilisateur;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UtilisateurRepository extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByEmail(String email);

    List<Utilisateur> findAllByOrderByNomAsc();

    List<Utilisateur> findByDirectionAndRolesContaining(Direction direction, Role role);
}
