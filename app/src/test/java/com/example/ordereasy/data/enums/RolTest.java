package com.example.ordereasy.data.enums;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class RolTest {

    @Test
    public void cadaEmpleadoEntraSoloASuModulo() {
        assertTrue(Rol.COCINA.puedeOperarComo(Rol.COCINA));
        assertFalse(Rol.COCINA.puedeOperarComo(Rol.MESERO));
        assertFalse(Rol.COCINA.puedeOperarComo(Rol.ADMIN));
        assertTrue(Rol.MESERO.puedeOperarComo(Rol.MESERO));
        assertFalse(Rol.MESERO.puedeOperarComo(Rol.ADMIN));
        assertFalse(Rol.MESERO.puedeOperarComo(null));
    }

    @Test
    public void elAdminEntraATodos() {
        for (Rol modulo : Rol.values()) {
            assertTrue(Rol.ADMIN.puedeOperarComo(modulo));
        }
    }
}
