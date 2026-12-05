package com.gestionachats.service;

import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.Role;
import com.gestionachats.model.SeuilValidation;
import com.gestionachats.model.TypeSeuil;
import com.gestionachats.repository.SeuilValidationRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SeuilService {

    private final SeuilValidationRepository seuilRepository;

    public SeuilService(SeuilValidationRepository seuilRepository) {
        this.seuilRepository = seuilRepository;
    }

    public List<SeuilValidation> seuils(TypeSeuil type) {
        return seuilRepository.findByTypeOrderByNiveauAsc(type);
    }

    public Role roleValidationBudget(BigDecimal montant) {
        return premierSeuilCouvrant(TypeSeuil.BUDGET, montant).getRole();
    }

    public int niveauApprobationRequis(BigDecimal montant) {
        return premierSeuilCouvrant(TypeSeuil.APPROBATION, montant).getNiveau();
    }

    public Role roleApprobation(int niveau) {
        return seuils(TypeSeuil.APPROBATION).stream()
                .filter(seuil -> seuil.getNiveau() == niveau)
                .findFirst()
                .orElseThrow(() -> new RegleMetierException("Niveau d'approbation inconnu : N" + niveau))
                .getRole();
    }

    @Transactional
    public void modifier(Long id, BigDecimal montantMax, Role role) {
        SeuilValidation seuil = seuilRepository.findById(id)
                .orElseThrow(() -> new RegleMetierException("Seuil introuvable"));
        seuil.setMontantMax(montantMax);
        seuil.setRole(role);
    }

    private SeuilValidation premierSeuilCouvrant(TypeSeuil type, BigDecimal montant) {
        return seuils(type).stream()
                .filter(seuil -> seuil.couvre(montant))
                .findFirst()
                .orElseThrow(() -> new RegleMetierException("Aucun seuil ne couvre le montant " + montant));
    }
}
