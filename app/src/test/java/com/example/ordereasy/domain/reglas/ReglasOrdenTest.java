package com.example.ordereasy.domain.reglas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;

import org.junit.Test;

public class ReglasOrdenTest {

    private static void esperarError(ErrorApp esperado, Runnable accion) {
        try {
            accion.run();
            fail("Se esperaba " + esperado);
        } catch (ErrorNegocioException e) {
            assertEquals(esperado, e.getError());
        }
    }

    @Test
    public void flujoNormalDelPersonal() {
        ReglasOrden.validarCambio(EstadoOrden.RECIBIDA, EstadoOrden.COCINANDO, Rol.COCINA, 15);
        ReglasOrden.validarCambio(EstadoOrden.COCINANDO, EstadoOrden.LISTA, Rol.COCINA, null);
        ReglasOrden.validarCambio(EstadoOrden.LISTA, EstadoOrden.ENTREGADA, Rol.MESERO, null);
    }

    @Test
    public void siOtroEmpleadoYaLaAvanzoSeIndicaElEstadoActual() {
        try {
            ReglasOrden.validarCambio(EstadoOrden.COCINANDO, EstadoOrden.COCINANDO, Rol.COCINA, 10);
            fail();
        } catch (ErrorNegocioException e) {
            assertEquals(ErrorApp.TRANSICION_INVALIDA, e.getError());
            assertEquals("ya está cocinando", e.getDetalle());
        }
        esperarError(ErrorApp.TRANSICION_INVALIDA,
                () -> ReglasOrden.validarCambio(EstadoOrden.RECIBIDA, EstadoOrden.LISTA, Rol.COCINA, null));
        esperarError(ErrorApp.TRANSICION_INVALIDA,
                () -> ReglasOrden.validarCambio(EstadoOrden.CANCELADA, EstadoOrden.COCINANDO, Rol.COCINA, 10));
    }

    @Test
    public void cadaModuloSoloHaceSusCambios() {
        esperarError(ErrorApp.SIN_PERMISO,
                () -> ReglasOrden.validarCambio(EstadoOrden.LISTA, EstadoOrden.ENTREGADA, Rol.COCINA, null));
        esperarError(ErrorApp.SIN_PERMISO,
                () -> ReglasOrden.validarCambio(EstadoOrden.RECIBIDA, EstadoOrden.COCINANDO, Rol.MESERO, 10));
        // El personal no cancela órdenes: solo el cliente al terminar su visita
        esperarError(ErrorApp.SIN_PERMISO,
                () -> ReglasOrden.validarCambio(EstadoOrden.RECIBIDA, EstadoOrden.CANCELADA, Rol.COCINA, null));
    }

    @Test
    public void iniciarPreparacionExigeMinutosValidos() {
        esperarError(ErrorApp.MINUTOS_INVALIDOS,
                () -> ReglasOrden.validarCambio(EstadoOrden.RECIBIDA, EstadoOrden.COCINANDO, Rol.COCINA, null));
        esperarError(ErrorApp.MINUTOS_INVALIDOS,
                () -> ReglasOrden.validarCambio(EstadoOrden.RECIBIDA, EstadoOrden.COCINANDO, Rol.COCINA, 0));
        esperarError(ErrorApp.MINUTOS_INVALIDOS,
                () -> ReglasOrden.validarCambio(EstadoOrden.RECIBIDA, EstadoOrden.COCINANDO, Rol.COCINA, 181));
    }

    @Test
    public void corregirMinutosSoloMientrasCocina() {
        ReglasOrden.validarActualizacionMinutos(EstadoOrden.COCINANDO, Rol.COCINA, 20);
        esperarError(ErrorApp.TRANSICION_INVALIDA,
                () -> ReglasOrden.validarActualizacionMinutos(EstadoOrden.LISTA, Rol.COCINA, 20));
        esperarError(ErrorApp.SIN_PERMISO,
                () -> ReglasOrden.validarActualizacionMinutos(EstadoOrden.COCINANDO, Rol.MESERO, 20));
        esperarError(ErrorApp.MINUTOS_INVALIDOS,
                () -> ReglasOrden.validarActualizacionMinutos(EstadoOrden.COCINANDO, Rol.COCINA, -5));
    }
}
