package com.example.ordereasy.domain.usecase.admin;

import static org.junit.Assert.assertEquals;

import com.example.ordereasy.data.enums.EstadoMesa;
import com.example.ordereasy.data.model.Mesa;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class AyudasAdminTest {

    private static Mesa mesa(int numero, EstadoMesa estado) {
        Mesa m = new Mesa(numero);
        m.setEstado(estado);
        return m;
    }

    @Test
    public void mesasOcupadasSobreElTotal() {
        List<Mesa> mesas = Arrays.asList(mesa(1, EstadoMesa.LIBRE), mesa(2, EstadoMesa.OCUPADA),
                mesa(3, EstadoMesa.OCUPADA), mesa(4, EstadoMesa.LIBRE));
        assertEquals("2/4", ObtenerResumenDelDia.textoMesasOcupadas(mesas));
        assertEquals("0/0", ObtenerResumenDelDia.textoMesasOcupadas(Collections.emptyList()));
    }

    @Test
    public void siguienteNumeroDeMesa() {
        assertEquals(1, GestionarMesas.siguienteNumero(Collections.emptyList()));
        assertEquals(9, GestionarMesas.siguienteNumero(Arrays.asList(
                mesa(1, EstadoMesa.LIBRE), mesa(8, EstadoMesa.LIBRE), mesa(3, EstadoMesa.LIBRE))));
    }
}
