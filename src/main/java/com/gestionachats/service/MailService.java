package com.gestionachats.service;

import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
public class MailService {

    private static final Logger LOG = LoggerFactory.getLogger(MailService.class);

    private final JavaMailSender mailSender;
    private final boolean actif;
    private final String expediteur;
    private final String nomExpediteur;

    public MailService(JavaMailSender mailSender,
                       @Value("${app.mail.actif:false}") boolean actif,
                       @Value("${app.mail.expediteur}") String expediteur,
                       @Value("${app.mail.nom-expediteur}") String nomExpediteur) {
        this.mailSender = mailSender;
        this.actif = actif;
        this.expediteur = expediteur;
        this.nomExpediteur = nomExpediteur;
        LOG.info("Envoi des e-mails : {}", actif ? "ACTIF" : "désactivé (voir config/mail.properties.example)");
    }

    public boolean estActif() {
        return actif;
    }

    public boolean envoyer(String destinataire, String objet, String texte) {
        if (!actif || destinataire == null || destinataire.isBlank()) {
            return false;
        }
        try {
            MimeMessage mail = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mail, false, "UTF-8");
            helper.setFrom(expediteur, nomExpediteur);
            helper.setTo(destinataire.trim());
            helper.setSubject(objet);
            helper.setText(texte);
            mailSender.send(mail);
            return true;
        } catch (Exception e) {
            LOG.warn("Échec de l'envoi du mail à {} : {}", destinataire, e.getMessage());
            return false;
        }
    }
}
