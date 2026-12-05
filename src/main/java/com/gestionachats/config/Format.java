package com.gestionachats.config;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import org.springframework.stereotype.Component;

@Component("fmt")
public class Format {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_HEURE = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public String montant(BigDecimal valeur) {
        if (valeur == null) {
            return "0";
        }
        DecimalFormatSymbols symboles = new DecimalFormatSymbols();
        symboles.setGroupingSeparator(' ');
        symboles.setDecimalSeparator(',');
        return new DecimalFormat("#,##0.##", symboles).format(valeur);
    }

    public String nombre(int valeur) {
        return montant(BigDecimal.valueOf(valeur));
    }

    public String date(LocalDate date) {
        return date == null ? "—" : date.format(DATE);
    }

    public String dateHeure(LocalDateTime date) {
        return date == null ? "—" : date.format(DATE_HEURE);
    }
}
