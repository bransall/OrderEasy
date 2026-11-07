package com.example.ordereasy.util;

import java.util.Calendar;
import java.util.Date;

/** Filtros del historial y del panel del admin: Hoy, Esta semana (desde el lunes) y Este mes. */
public enum Periodo {
    HOY,
    SEMANA,
    MES;

    /** Fecha y hora en que empieza el periodo, contando desde {@code ahoraMillis}. */
    public Date desde(long ahoraMillis) {
        Calendar c = Calendar.getInstance();
        c.setTimeInMillis(ahoraMillis);
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        c.set(Calendar.MILLISECOND, 0);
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
}
