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

    private static Date dia(int anio, int mes, int dia) {
        return new Date(momento(anio, mes, dia, 0, 0));
    }

    @Test
    public void hoyEmpiezaALaMedianoche() {
        assertEquals(dia(2026, 10, 28), Periodo.HOY.desde(momento(2026, 10, 28, 15, 30)));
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
