package com.gestionachats.service;

import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.Direction;
import com.gestionachats.model.Role;
import com.gestionachats.model.Utilisateur;
import com.gestionachats.repository.DirectionRepository;
import com.gestionachats.repository.UtilisateurRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UtilisateurService {

    private final UtilisateurRepository utilisateurRepository;
    private final DirectionRepository directionRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuditService auditService;

    public UtilisateurService(UtilisateurRepository utilisateurRepository,
                              DirectionRepository directionRepository,
                              PasswordEncoder passwordEncoder,
                              AuditService auditService) {
        this.utilisateurRepository = utilisateurRepository;
        this.directionRepository = directionRepository;
        this.passwordEncoder = passwordEncoder;
        this.auditService = auditService;
    }

    public List<Utilisateur> tous() {
        return utilisateurRepository.findAllByOrderByNomAsc();
    }

    public Utilisateur trouver(Long id) {
        return utilisateurRepository.findById(id)
                .orElseThrow(() -> new RegleMetierException("Utilisateur introuvable"));
    }

    @Transactional
    public void enregistrer(Long id, String nom, String email, String motDePasse,
                            Long directionId, List<Role> roles, boolean actif) {
        Direction direction = directionRepository.findById(directionId)
                .orElseThrow(() -> new RegleMetierException("Direction introuvable"));

        Utilisateur utilisateur;
        if (id == null) {
            if (motDePasse == null || motDePasse.isBlank()) {
                throw new RegleMetierException("Le mot de passe est obligatoire pour un nouvel utilisateur");
            }
            if (utilisateurRepository.findByEmail(email).isPresent()) {
                throw new RegleMetierException("Cet email est déjà utilisé");
            }
            utilisateur = new Utilisateur(nom, email, passwordEncoder.encode(motDePasse), direction);
        } else {
            utilisateur = trouver(id);
            utilisateur.setNom(nom);
            utilisateur.setEmail(email);
            utilisateur.setDirection(direction);
            if (motDePasse != null && !motDePasse.isBlank()) {
                utilisateur.setMotDePasse(passwordEncoder.encode(motDePasse));
            }
        }
        Set<Role> nouveauxRoles = roles == null ? new HashSet<>() : new HashSet<>(roles);
        utilisateur.setRoles(nouveauxRoles);
        utilisateur.setActif(actif);
        utilisateurRepository.save(utilisateur);
        auditService.enregistrer(id == null ? "CREATION_UTILISATEUR" : "MODIFICATION_UTILISATEUR",
                utilisateur.getEmail(), null, nouveauxRoles, null);
    }
}
