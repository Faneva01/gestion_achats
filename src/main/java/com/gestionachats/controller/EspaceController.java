package com.gestionachats.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/espace")
public class EspaceController {

    @GetMapping("/utilisateur")
    public String utilisateur() {
        return "espace/utilisateur";
    }

    @GetMapping("/direction")
    public String direction() {
        return "espace/direction";
    }

    @GetMapping("/finance")
    public String finance() {
        return "espace/finance";
    }

    @GetMapping("/achat")
    public String achat() {
        return "espace/achat";
    }

    @GetMapping("/magasin")
    public String magasin() {
        return "espace/magasin";
    }

    @GetMapping("/direction-generale")
    public String directionGenerale() {
        return "espace/direction-generale";
    }

    @GetMapping("/admin")
    public String admin() {
        return "espace/admin";
    }
}
