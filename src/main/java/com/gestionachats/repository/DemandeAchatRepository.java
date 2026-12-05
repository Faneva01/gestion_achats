package com.gestionachats.repository;

import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.Direction;
import com.gestionachats.model.StatutDemande;
import com.gestionachats.model.Utilisateur;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DemandeAchatRepository extends JpaRepository<DemandeAchat, Long> {

    List<DemandeAchat> findByDemandeurOrderByDateCreationDesc(Utilisateur demandeur);

    List<DemandeAchat> findByDirectionOrderByDateCreationDesc(Direction direction);

    List<DemandeAchat> findAllByOrderByDateCreationDesc();

    List<DemandeAchat> findByStatutOrderByDateCreationAsc(StatutDemande statut);

    long countByStatut(StatutDemande statut);

    long countByDemandeurAndStatutNotIn(Utilisateur demandeur, List<StatutDemande> statuts);
}
