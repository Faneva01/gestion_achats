package com.gestionachats.controller;

import com.gestionachats.service.StockService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/stock")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @GetMapping
    public String etat(Model model) {
        model.addAttribute("stocks", stockService.etat());
        return "stock/etat";
    }

    @GetMapping("/mouvements")
    public String mouvements(Model model) {
        model.addAttribute("mouvements", stockService.derniersMouvements());
        return "stock/mouvements";
    }
}
