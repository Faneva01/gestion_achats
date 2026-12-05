package com.gestionachats.repository;

import com.gestionachats.model.Fournisseur;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FournisseurRepository extends JpaRepository<Fournisseur, Long> {

    List<Fournisseur> findAllByOrderByNomAsc();

    List<Fournisseur> findByActifTrueOrderByNomAsc();
}
