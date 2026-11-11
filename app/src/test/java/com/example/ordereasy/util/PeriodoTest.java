package com.example.ordereasy.util;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.util.Calendar;
import java.util.Date;

public class PeriodoTest {

    private static long momento(int anio, int mes, int dia, int hora, int minuto) {
        Calendar c = Calendar.getInstance();
        c.clear();
        c.set(anio, mes - 1, dia, hora, minuto, 0);
        return c.getTimeInMillis();
    }

    /** Inicio de jornada: 5:00 a.m. de ese día. */
    private static Date dia(int anio, int mes, int dia) {
        return new Date(momento(anio, mes, dia, 5, 0));
    }

    @Test
    public void hoyEmpiezaALasCincoDeLaManana() {
        assertEquals(dia(2026, 10, 28), Periodo.HOY.desde(momento(2026, 10, 28, 15, 30)));
        assertEquals(dia(2026, 10, 28), Periodo.HOY.desde(momento(2026, 10, 28, 5, 0)));
        assertEquals(dia(2026, 10, 28), Periodo.HOY.desde(momento(2026, 10, 28, 23, 59)));
    }

    @Test
    public void laMadrugadaEsDeLaJornadaAnterior() {
        // 12:30 a.m. del 29 → todavía es la jornada del 28
        assertEquals(dia(2026, 10, 28), Periodo.HOY.desde(momento(2026, 10, 29, 0, 30)));
        assertEquals(dia(2026, 10, 28), Periodo.HOY.desde(momento(2026, 10, 29, 4, 59)));
        // 1 de noviembre a la 1 a.m. → la jornada (y el mes) siguen siendo de octubre
        assertEquals(dia(2026, 10, 1), Periodo.MES.desde(momento(2026, 11, 1, 1, 0)));
    }

    @Test
    public void semanaEmpiezaElLunes() {
        // 28/10/2026 es miércoles → lunes 26
        assertEquals(dia(2026, 10, 26), Periodo.SEMANA.desde(momento(2026, 10, 28, 15, 30)));
        // Lunes → el mismo día
        assertEquals(dia(2026, 10, 26), Periodo.SEMANA.desde(momento(2026, 10, 26, 8, 0)));
        // Domingo 1/11 → lunes 26/10 (cruza de mes)
        assertEquals(dia(2026, 10, 26), Periodo.SEMANA.desde(momento(2026, 11, 1, 20, 0)));
    }

    @Test
    public void mesEmpiezaElDiaUno() {
        assertEquals(dia(2026, 10, 1), Periodo.MES.desde(momento(2026, 10, 28, 15, 30)));
    }
}
