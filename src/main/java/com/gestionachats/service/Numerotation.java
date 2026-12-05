package com.gestionachats.service;

import java.time.LocalDate;

public final class Numerotation {

    private Numerotation() {
    }

    public static String reference(String prefixe, long numero) {
        return String.format("%s-%d-%04d", prefixe, LocalDate.now().getYear(), numero);
    }
}
