package com.gestionachats.repository;

import com.gestionachats.model.BonCommande;
import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.StatutCommande;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BonCommandeRepository extends JpaRepository<BonCommande, Long> {

    List<BonCommande> findAllByOrderByIdDesc();

    List<BonCommande> findByStatutInOrderByIdAsc(List<StatutCommande> statuts);

    Optional<BonCommande> findByDemande(DemandeAchat demande);
}
