package com.example.ordereasy.util;

import java.util.Calendar;
import java.util.Date;

/**
 * Filtros del historial y del panel del admin: Hoy, Esta semana (desde el lunes) y Este mes.
 * Se cuentan por jornada, no por día de calendario: la jornada empieza a las
 * {@link Constantes#HORA_INICIO_JORNADA} (5:00 a.m.), así lo vendido a las 12:30 a.m. pertenece a la
 * noche anterior.
 */
public enum Periodo {
    HOY,
    SEMANA,
    MES;

    /** Fecha y hora en que empieza el periodo, contando desde {@code ahoraMillis}. */
    public Date desde(long ahoraMillis) {
        Calendar c = inicioDeJornada(ahoraMillis);
        switch (this) {
            case SEMANA:
                // Calendar.DAY_OF_WEEK: domingo = 1, lunes = 2 ... sábado = 7
                int diasDesdeLunes = (c.get(Calendar.DAY_OF_WEEK) + 5) % 7;
                c.add(Calendar.DAY_OF_YEAR, -diasDesdeLunes);
                break;
            case MES:
                c.set(Calendar.DAY_OF_MONTH, 1);
                break;
            case HOY:
            default:
                break;
        }
        return c.getTime();
    }

    /** Las 5:00 a.m. del día de operación al que pertenece el momento indicado. */
    public static Calendar inicioDeJornada(long millis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(millis);
        if (c.get(Calendar.HOUR_OF_DAY) < Constantes.HORA_INICIO_JORNADA) {
            c.add(Calendar.DAY_OF_YEAR, -1); // madrugada: todavía es la jornada de ayer
        }
        c.set(Calendar.HOUR_OF_DAY, Constantes.HORA_INICIO_JORNADA);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
        return c;
    }
}
