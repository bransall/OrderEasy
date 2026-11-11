package com.example.ordereasy.util;

import java.math.BigDecimal;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Formatos de texto que usan las pantallas: precios, horas y tiempos transcurridos. */
public final class Formato {

    private Formato() {
    }

    // ---------- Dinero ----------

    /** 625 → "$6.25" */
    public static String precio(long centavos) {
        String signo = centavos < 0 ? "-" : "";
        long abs = Math.abs(centavos);
        return String.format(Locale.US, "%s$%d.%02d", signo, abs / 100, abs % 100);
    }

    /**
     * Convierte lo que escribe el admin en centavos: "$6.25", "6.25", "6,25" o "6" → 625 / 600.
     * Devuelve null si el texto no es un precio válido (vacío, negativo, cero o más de 2 decimales).
     */
    public static Long parsearPrecio(String texto) {
        if (texto == null) {
            return null;
        }
        String limpio = texto.trim().replace("$", "").replace(" ", "").replace(',', '.');
        if (limpio.isEmpty()) {
            return null;
        }
        try {
            BigDecimal valor = new BigDecimal(limpio);
            if (valor.signum() <= 0 || valor.stripTrailingZeros().scale() > 2) {
                return null;
            }
            return valor.movePointRight(2).longValueExact();
        } catch (NumberFormatException | ArithmeticException e) {
            return null;
        }
    }

    // ---------- Órdenes ----------

    /** 128 → "#128" */
    public static String numeroOrden(long numero) {
        return "#" + numero;
    }

    /** "1 pedido pendiente" / "4 pedidos pendientes" (Órdenes activas de cocina). */
    public static String pedidosPendientes(int cantidad) {
        return cantidad == 1 ? "1 pedido pendiente" : cantidad + " pedidos pendientes";
    }

    /** "1 pedido por entregar" / "2 pedidos por entregar" (Órdenes listas del mesero). */
    public static String pedidosPorEntregar(int cantidad) {
        return cantidad == 1 ? "1 pedido por entregar" : cantidad + " pedidos por entregar";
    }

    // ---------- Horas y tiempos ----------

    /** "12:40 pm" */
    public static String hora(Date fecha) {
        if (fecha == null) {
            return "";
        }
        Calendar c = Calendar.getInstance();
        c.setTime(fecha);
        int h = c.get(Calendar.HOUR);
        if (h == 0) {
            h = 12;
        }
        String ampm = c.get(Calendar.AM_PM) == Calendar.AM ? "am" : "pm";
        return String.format(Locale.US, "%d:%02d %s", h, c.get(Calendar.MINUTE), ampm);
    }

    /**
     * "Hoy, 11:20 am", "Ayer, 7:40 pm" o "12/10, 7:40 pm" (historial del admin). "Hoy" y "Ayer" son
     * jornadas (desde las 5:00 a.m.), igual que el filtro: una orden de las 12:30 a.m. es de "Ayer"
     * cuando ya empezó la jornada siguiente.
     */
    public static String fechaHistorial(Date fecha, long ahoraMillis) {
        if (fecha == null) {
            return "";
        }
        Calendar f = Periodo.inicioDeJornada(fecha.getTime());
        Calendar hoy = Periodo.inicioDeJornada(ahoraMillis);
        Calendar ayer = (Calendar) hoy.clone();
        ayer.add(Calendar.DAY_OF_YEAR, -1);

        String dia;
        if (mismoDia(f, hoy)) {
            dia = "Hoy";
        } else if (mismoDia(f, ayer)) {
            dia = "Ayer";
        } else {
            Calendar calendario = Calendar.getInstance();
            calendario.setTime(fecha);
            dia = String.format(Locale.US, "%d/%d", calendario.get(Calendar.DAY_OF_MONTH),
                    calendario.get(Calendar.MONTH) + 1);
        }
        return dia + ", " + hora(fecha);
    }

    /** Minutos completos desde {@code desde} hasta ahora. Nunca negativo. */
    public static long minutosTranscurridos(Date desde, long ahoraMillis) {
        if (desde == null) {
            return 0;
        }
        return Math.max(0, (ahoraMillis - desde.getTime()) / 60_000L);
    }

    /** "hace 3 min" o "hace un momento" (pantalla del mesero). */
    public static String haceMinutos(Date desde, long ahoraMillis) {
        long min = minutosTranscurridos(desde, ahoraMillis);
        return min < 1 ? "hace un momento" : "hace " + min + " min";
    }

    /**
     * Minutos que faltan para que la orden esté lista, según la hora de inicio y el estimado.
     * Puede ser 0 o negativo si ya se pasó del tiempo.
     */
    public static long minutosRestantes(Date inicioPreparacion, int minutosEstimados, long ahoraMillis) {
        if (inicioPreparacion == null) {
            return minutosEstimados;
        }
        long finMillis = inicioPreparacion.getTime() + minutosEstimados * 60_000L;
        long restanteMillis = finMillis - ahoraMillis;
        // Redondea hacia arriba: con 30 segundos restantes se muestra "~1 min".
        return restanteMillis <= 0 ? 0 : (restanteMillis + 59_999L) / 60_000L;
    }

    /** True si ya pasó el tiempo estimado desde que empezó la preparación. */
    public static boolean estaAtrasada(Date inicioPreparacion, int minutosEstimados, long ahoraMillis) {
        return inicioPreparacion != null
                && ahoraMillis >= inicioPreparacion.getTime() + minutosEstimados * 60_000L;
    }

    /** Minutos completos que pasaron después del tiempo estimado (0 si todavía está a tiempo). */
    public static long minutosDeAtraso(Date inicioPreparacion, int minutosEstimados, long ahoraMillis) {
        if (inicioPreparacion == null) {
            return 0;
        }
        long finMillis = inicioPreparacion.getTime() + minutosEstimados * 60_000L;
        return ahoraMillis <= finMillis ? 0 : (ahoraMillis - finMillis) / 60_000L;
    }

    /**
     * Cocina: "Listo en ~10 min" mientras está a tiempo; al cumplirse, "Tiempo cumplido";
     * después, "Atrasada +3 min".
     */
    public static String textoTiempoRestante(Date inicioPreparacion, int minutosEstimados, long ahoraMillis) {
        if (!estaAtrasada(inicioPreparacion, minutosEstimados, ahoraMillis)) {
            return "Listo en ~" + minutosRestantes(inicioPreparacion, minutosEstimados, ahoraMillis) + " min";
        }
        long atraso = minutosDeAtraso(inicioPreparacion, minutosEstimados, ahoraMillis);
        return atraso < 1 ? "Tiempo cumplido" : "Atrasada +" + atraso + " min";
    }

    /**
     * Cliente: "Listo en ~10 min" mientras está a tiempo; si se pasa, un mensaje tranquilo en
     * lugar de un contador de atraso.
     */
    public static String textoTiempoParaCliente(Date inicioPreparacion, int minutosEstimados, long ahoraMillis) {
        if (!estaAtrasada(inicioPreparacion, minutosEstimados, ahoraMillis)) {
            return "Listo en ~" + minutosRestantes(inicioPreparacion, minutosEstimados, ahoraMillis) + " min";
        }
        return "Está tomando un poco más de lo previsto";
    }

    private static boolean mismoDia(Calendar a, Calendar b) {
        return a.get(Calendar.YEAR) == b.get(Calendar.YEAR)
                && a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR);
    }
}
