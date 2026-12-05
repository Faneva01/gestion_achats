package com.gestionachats.service;

import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.Parametre;
import com.gestionachats.repository.ParametreRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ParametreService {

    private final ParametreRepository parametreRepository;

    public ParametreService(ParametreRepository parametreRepository) {
        this.parametreRepository = parametreRepository;
    }

    public List<Parametre> tous() {
        return parametreRepository.findAll();
    }

    public int nombreMinimumProformas() {
        return Integer.parseInt(valeur(Parametre.NB_PROFORMAS_MIN));
    }

    public BigDecimal tolerancePrixPourcent() {
        return new BigDecimal(valeur(Parametre.TOLERANCE_PRIX));
    }

    @Transactional
    public void modifier(Map<String, String> valeurs) {
        for (Parametre parametre : parametreRepository.findAll()) {
            String valeur = valeurs.get(parametre.getCle());
            if (valeur != null && !valeur.isBlank()) {
                parametre.setValeur(valeur.trim());
            }
        }
    }

    private String valeur(String cle) {
        return parametreRepository.findById(cle)
                .orElseThrow(() -> new RegleMetierException("Paramètre manquant : " + cle))
                .getValeur();
    }
}
