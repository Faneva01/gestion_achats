package com.gestionachats.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.math.BigDecimal;

@Entity
public class SeuilValidation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TypeSeuil type;

    private int niveau;

    private BigDecimal montantMax;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Role role;

    protected SeuilValidation() {
    }

    public SeuilValidation(TypeSeuil type, int niveau, BigDecimal montantMax, Role role) {
        this.type = type;
        this.niveau = niveau;
        this.montantMax = montantMax;
        this.role = role;
    }

    public boolean couvre(BigDecimal montant) {
        return montantMax == null || montant.compareTo(montantMax) <= 0;
    }

    public Long getId() {
        return id;
    }

    public TypeSeuil getType() {
        return type;
    }

    public int getNiveau() {
        return niveau;
    }

    public BigDecimal getMontantMax() {
        return montantMax;
    }

    public void setMontantMax(BigDecimal montantMax) {
        this.montantMax = montantMax;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
