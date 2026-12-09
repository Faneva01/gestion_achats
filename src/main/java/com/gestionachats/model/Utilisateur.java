package com.gestionachats.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

@Entity
public class Utilisateur {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String motDePasse;

    @ManyToOne(optional = false)
    private Direction direction;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "utilisateur_role", joinColumns = @JoinColumn(name = "utilisateur_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "role")
    private Set<Role> roles = new HashSet<>();

    private boolean actif = true;

    protected Utilisateur() {
    }

    public Utilisateur(String nom, String email, String motDePasse, Direction direction, Role... roles) {
        this.nom = nom;
        this.email = email;
        this.motDePasse = motDePasse;
        this.direction = direction;
        this.roles.addAll(Arrays.asList(roles));
    }

    public boolean aLeRole(Role role) {
        return roles.contains(role);
    }

    public boolean aUnDesRoles(String... nomsRoles) {
        for (String nom : nomsRoles) {
            if (roles.contains(Role.valueOf(nom))) {
                return true;
            }
        }
        return false;
    }

    public Role rolePrincipal() {
        for (Role role : Role.values()) {
            if (roles.contains(role)) {
                return role;
            }
        }
        return null;
    }

    public String libelleEspace() {
        Role role = rolePrincipal();
        if (role == null) {
            return "Utilisateur";
        }
        if (role == Role.DIRECTEUR) {
            return direction.getNom();
        }
        return role.getLibelle();
    }

    public String couleurEspace() {
        Role role = rolePrincipal();
        return role == null ? "#6c757d" : role.getCouleur();
    }

    public String urlEspace() {
        Role role = rolePrincipal();
        return "/espace/" + (role == null ? "utilisateur" : role.getEspace());
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    public Direction getDirection() {
        return direction;
    }

    public void setDirection(Direction direction) {
        this.direction = direction;
    }

    public Set<Role> getRoles() {
        return roles;
    }

    public void setRoles(Set<Role> roles) {
        this.roles = roles;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }
}
