package com.gestionachats.service;

import com.gestionachats.model.Role;
import com.gestionachats.model.Utilisateur;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class MenuService {

    public record MenuItem(String url, String icone, String libelle) {
    }

    public record MenuSection(String titre, List<MenuItem> items) {
    }

    public List<MenuSection> construireMenu(Utilisateur utilisateur) {
        List<MenuSection> menu = new ArrayList<>();
        menu.add(new MenuSection(null, List.of(
                new MenuItem(utilisateur.urlEspace(), "bi-house", "Mon espace"))));

        for (Role role : Role.values()) {
            if (utilisateur.aLeRole(role)) {
                menu.addAll(sectionsDuRole(role));
            }
        }
        return menu;
    }

    private List<MenuSection> sectionsDuRole(Role role) {
        return switch (role) {
            default -> List.of();
        };
    }

    public String itemActif(List<MenuSection> menu, String uri) {
        String meilleur = null;
        for (MenuSection section : menu) {
            for (MenuItem item : section.items()) {
                boolean correspond = uri.equals(item.url()) || uri.startsWith(item.url() + "/");
                if (correspond && (meilleur == null || item.url().length() > meilleur.length())) {
                    meilleur = item.url();
                }
            }
        }
        return meilleur;
    }
}
