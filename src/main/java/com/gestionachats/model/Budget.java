package com.gestionachats.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.math.BigDecimal;
import java.math.RoundingMode;

@Entity
@Table(uniqueConstraints = @UniqueConstraint(columnNames = {"direction_id", "annee"}))
public class Budget {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    private Direction direction;

    private int annee;

    @Column(nullable = false)
    private BigDecimal montantAlloue = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal montantEngage = BigDecimal.ZERO;

    @Column(nullable = false)
    private BigDecimal montantConsomme = BigDecimal.ZERO;

    protected Budget() {
    }

    public Budget(Direction direction, int annee, BigDecimal montantAlloue) {
        this.direction = direction;
        this.annee = annee;
        this.montantAlloue = montantAlloue;
    }

    public BigDecimal disponible() {
        return montantAlloue.subtract(montantEngage);
    }

    public int pourcentageUtilise() {
        if (montantAlloue.signum() == 0) {
            return 0;
        }
        return montantEngage.multiply(BigDecimal.valueOf(100))
                .divide(montantAlloue, 0, RoundingMode.HALF_UP)
                .intValue();
    }

    public void engager(BigDecimal montant) {
        montantEngage = montantEngage.add(montant);
    }

    public void consommer(BigDecimal montant) {
        montantConsomme = montantConsomme.add(montant);
    }

    public Long getId() {
        return id;
    }

    public Direction getDirection() {
        return direction;
    }

    public int getAnnee() {
        return annee;
    }

    public BigDecimal getMontantAlloue() {
        return montantAlloue;
    }

    public void setMontantAlloue(BigDecimal montantAlloue) {
        this.montantAlloue = montantAlloue;
    }

    public BigDecimal getMontantEngage() {
        return montantEngage;
    }

    public BigDecimal getMontantConsomme() {
        return montantConsomme;
    }
}
