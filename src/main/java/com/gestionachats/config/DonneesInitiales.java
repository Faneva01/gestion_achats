package com.gestionachats.config;

import com.gestionachats.model.Direction;
import com.gestionachats.model.Role;
import com.gestionachats.model.Utilisateur;
import com.gestionachats.repository.DirectionRepository;
import com.gestionachats.repository.UtilisateurRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class DonneesInitiales implements CommandLineRunner {

    public static final String MOT_DE_PASSE_DEMO = "1234";

    private final DirectionRepository directionRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final PasswordEncoder passwordEncoder;

    public DonneesInitiales(DirectionRepository directionRepository,
                            UtilisateurRepository utilisateurRepository,
                            PasswordEncoder passwordEncoder) {
        this.directionRepository = directionRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(String... args) {
        if (directionRepository.count() == 0) {
            creerDirectionsEtUtilisateurs();
        }
    }

    private void creerDirectionsEtUtilisateurs() {
        Direction it = directionRepository.save(new Direction("IT", "Direction IT"));
        Direction finance = directionRepository.save(new Direction("FIN", "Direction Financière"));
        Direction achats = directionRepository.save(new Direction("ACH", "Direction Achats"));
        Direction logistique = directionRepository.save(new Direction("LOG", "Direction Logistique"));
        Direction generale = directionRepository.save(new Direction("DG", "Direction Générale"));

        creerUtilisateur("Admin SI", "admin@societe.mg", it, Role.ADMIN);
        creerUtilisateur("Rasolo Fara", "fara@societe.mg", it, Role.DIRECTEUR);
        creerUtilisateur("Randria Paul", "paul@societe.mg", it);
        creerUtilisateur("Rabe Hery", "hery@societe.mg", finance, Role.CHEF_COMPTABLE);
        creerUtilisateur("Rasoa Lalao", "lalao@societe.mg", finance, Role.DIRECTION_FINANCIERE, Role.DIRECTEUR);
        creerUtilisateur("Rakoto Jean", "jean@societe.mg", achats, Role.RESP_ACHAT);
        creerUtilisateur("Ravelo Hasina", "hasina@societe.mg", achats, Role.DIRECTEUR);
        creerUtilisateur("Rajao Tiana", "tiana@societe.mg", logistique, Role.MAGASINIER, Role.DIRECTEUR);
        creerUtilisateur("Andria Mamy", "mamy@societe.mg", generale, Role.DIRECTION_GENERALE, Role.DIRECTEUR);
    }

    private void creerUtilisateur(String nom, String email, Direction direction, Role... roles) {
        String motDePasse = passwordEncoder.encode(MOT_DE_PASSE_DEMO);
        utilisateurRepository.save(new Utilisateur(nom, email, motDePasse, direction, roles));
    }
}
