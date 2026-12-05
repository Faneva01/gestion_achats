package com.gestionachats.service;

import com.gestionachats.exception.RegleMetierException;
import com.gestionachats.model.Budget;
import com.gestionachats.model.Direction;
import com.gestionachats.repository.BudgetRepository;
import com.gestionachats.repository.DirectionRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BudgetService {

    private final BudgetRepository budgetRepository;
    private final DirectionRepository directionRepository;
    private final AuditService auditService;

    public BudgetService(BudgetRepository budgetRepository, DirectionRepository directionRepository,
                         AuditService auditService) {
        this.budgetRepository = budgetRepository;
        this.directionRepository = directionRepository;
        this.auditService = auditService;
    }

    public List<Budget> tous() {
        return budgetRepository.findAllByOrderByAnneeDescDirectionNomAsc();
    }

    public Budget budgetActuel(Direction direction) {
        int annee = LocalDate.now().getYear();
        return budgetRepository.findByDirectionAndAnnee(direction, annee)
                .orElseThrow(() -> new RegleMetierException(
                        "Aucun budget " + annee + " défini pour la " + direction.getNom()));
    }

    public Optional<Budget> budgetDe(Direction direction) {
        return budgetRepository.findByDirectionAndAnnee(direction, LocalDate.now().getYear());
    }

    public BigDecimal totalEngage() {
        return budgetsActuels().stream().map(Budget::getMontantEngage).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<Budget> budgetsActuels() {
        int annee = LocalDate.now().getYear();
        return tous().stream().filter(budget -> budget.getAnnee() == annee).toList();
    }

    @Transactional
    public void enregistrer(Long directionId, int annee, BigDecimal montantAlloue) {
        Direction direction = directionRepository.findById(directionId)
                .orElseThrow(() -> new RegleMetierException("Direction introuvable"));
        Budget budget = budgetRepository.findByDirectionAndAnnee(direction, annee)
                .orElseGet(() -> new Budget(direction, annee, BigDecimal.ZERO));
        BigDecimal ancienMontant = budget.getMontantAlloue();
        budget.setMontantAlloue(montantAlloue);
        budgetRepository.save(budget);
        auditService.enregistrer("MODIFICATION_BUDGET", "Budget " + direction.getCode() + " " + annee,
                ancienMontant, montantAlloue, null);
    }

    @Transactional
    public void engager(Direction direction, BigDecimal montant) {
        budgetActuel(direction).engager(montant);
    }

    @Transactional
    public void consommer(Direction direction, BigDecimal montant) {
        budgetActuel(direction).consommer(montant);
    }
}
