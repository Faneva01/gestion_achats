package com.gestionachats.repository;

import com.gestionachats.model.DemandeAchat;
import com.gestionachats.model.Fournisseur;
import com.gestionachats.model.Proforma;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProformaRepository extends JpaRepository<Proforma, Long> {

    List<Proforma> findByDemandeOrderByIdAsc(DemandeAchat demande);

    boolean existsByDemandeAndFournisseur(DemandeAchat demande, Fournisseur fournisseur);

    long countByDemande(DemandeAchat demande);
}
