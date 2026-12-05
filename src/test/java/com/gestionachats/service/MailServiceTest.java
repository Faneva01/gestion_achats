package com.gestionachats.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import java.util.Properties;
import org.junit.jupiter.api.Test;
import org.springframework.mail.MailSendException;
import org.springframework.mail.javamail.JavaMailSender;

class MailServiceTest {

    private final JavaMailSender mailSender = mock(JavaMailSender.class);

    private MailService service(boolean actif) {
        when(mailSender.createMimeMessage()).thenReturn(new MimeMessage(Session.getInstance(new Properties())));
        return new MailService(mailSender, actif, "achat@societe.mg", "Service Achat");
    }

    @Test
    void envoieLeMailQuandLEnvoiEstActif() {
        assertThat(service(true).envoyer("contact@sirama.mg", "Réclamation", "Bonjour")).isTrue();
        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void nEnvoieRienQuandLEnvoiEstDesactive() {
        assertThat(service(false).envoyer("contact@sirama.mg", "Réclamation", "Bonjour")).isFalse();
        verify(mailSender, never()).send(any(MimeMessage.class));
    }

    @Test
    void unEchecSmtpNeBloquePasLaReclamation() {
        MailService service = service(true);
        doThrow(new MailSendException("SMTP indisponible")).when(mailSender).send(any(MimeMessage.class));
        assertThat(service.envoyer("contact@sirama.mg", "Réclamation", "Bonjour")).isFalse();
    }
}
