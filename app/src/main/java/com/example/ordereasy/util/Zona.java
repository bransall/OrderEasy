package com.example.ordereasy.util;

import java.util.Calendar;
import java.util.TimeZone;

/**
 * Zona horaria del restaurante. Todas las horas que se muestran ("Hoy, 11:20 pm") y los periodos
 * (jornada, semana, mes) se calculan con ella, no con la del teléfono: así un teléfono o emulador
 * configurado en otra zona (UTC, EE. UU.) no corre las horas ni cambia de día antes de tiempo.
 * Firestore guarda los momentos en UTC; esto solo decide cómo se leen.
 */
public final class Zona {

    public static final TimeZone RESTAURANTE = TimeZone.getTimeZone(Constantes.ZONA_HORARIA);

    private Zona() {
    }

    /** Un calendario en la hora del restaurante, en este momento. */
    public static Calendar calendario() {
        return Calendar.getInstance(RESTAURANTE);
    }
}
