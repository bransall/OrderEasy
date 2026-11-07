package com.example.ordereasy.util;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class CredencialesTest {

    @Test
    public void convierteUsuarioEnCorreoInterno() {
        assertEquals("cocina01@ordereasy.app", Credenciales.usuarioACorreo("cocina01"));
        assertEquals("ltorres@ordereasy.app", Credenciales.usuarioACorreo("  LTorres "));
    }

    @Test
    public void validaUsuarios() {
        assertTrue(Credenciales.esUsuarioValido("mesero01"));
        assertTrue(Credenciales.esUsuarioValido("ana.martinez"));
        assertFalse(Credenciales.esUsuarioValido("ab"));
        assertFalse(Credenciales.esUsuarioValido("con espacio"));
        assertFalse(Credenciales.esUsuarioValido("correo@dominio"));
        assertFalse(Credenciales.esUsuarioValido(null));
    }

    @Test(expected = IllegalArgumentException.class)
    public void usuarioInvalidoLanzaExcepcion() {
        Credenciales.usuarioACorreo("no válido");
    }

    @Test
    public void validaPassword() {
        assertTrue(Credenciales.esPasswordValida("secreto1"));
        assertFalse(Credenciales.esPasswordValida("12345"));
        assertFalse(Credenciales.esPasswordValida(null));
    }
}
