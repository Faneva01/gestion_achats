package com.gestionachats.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    private static final String ADMIN = "ADMIN";
    private static final String DG = "DIRECTION_GENERALE";
    private static final String DF = "DIRECTION_FINANCIERE";
    private static final String COMPTABLE = "CHEF_COMPTABLE";
    private static final String ACHAT = "RESP_ACHAT";
    private static final String MAGASIN = "MAGASINIER";
    private static final String DIRECTEUR = "DIRECTEUR";

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/login", "/css/**", "/fonts/**", "/favicon.svg", "/error").permitAll()
                .requestMatchers("/espace/admin", "/admin/**").hasRole(ADMIN)
                .requestMatchers("/espace/direction-generale").hasRole(DG)
                .requestMatchers("/espace/finance").hasAnyRole(DF, COMPTABLE)
                .requestMatchers("/espace/achat").hasRole(ACHAT)
                .requestMatchers("/espace/magasin").hasRole(MAGASIN)
                .requestMatchers("/espace/direction").hasRole(DIRECTEUR)
                .requestMatchers("/parametres/**").hasAnyRole(ADMIN, DF)
                .requestMatchers(HttpMethod.POST, "/budgets/**").hasAnyRole(ADMIN, DF)
                .requestMatchers("/budgets/**").hasAnyRole(ADMIN, DF, COMPTABLE, DG)
                .requestMatchers("/finance/**").hasAnyRole(DF, COMPTABLE)
                .requestMatchers("/achat/**").hasRole(ACHAT)
                .requestMatchers("/approbations/**").hasAnyRole(DIRECTEUR, DF, DG)
                .requestMatchers("/commandes/nouvelle/**", "/commandes/*/cloturer").hasRole(ACHAT)
                .requestMatchers("/commandes/**").hasAnyRole(ACHAT, MAGASIN, DG)
                .requestMatchers("/receptions/**", "/stock/**").hasAnyRole(ACHAT, MAGASIN)
                .requestMatchers("/reclamations/**").hasRole(ACHAT)
                .requestMatchers("/factures/nouvelle/**").hasRole(ACHAT)
                .requestMatchers("/factures/*/decision", "/factures/*/paiement").hasAnyRole(DF, COMPTABLE)
                .requestMatchers("/factures/**").hasAnyRole(ACHAT, DF, COMPTABLE, DG)
                .requestMatchers("/fournisseurs/**", "/produits/**").hasAnyRole(ADMIN, ACHAT)
                .requestMatchers("/audit/**").hasAnyRole(ADMIN, DG)
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("email")
                .defaultSuccessUrl("/espace", true)
                .permitAll()
            )
            .logout(logout -> logout
                .logoutSuccessUrl("/login?deconnexion")
                .permitAll()
            );
        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
