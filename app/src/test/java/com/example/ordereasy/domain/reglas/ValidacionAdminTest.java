package com.example.ordereasy.domain.reglas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.fail;

import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;

import org.junit.Test;

public class ValidacionAdminTest {

    private static void esperarCampo(String campoEsperado, Runnable accion) {
        try {
            accion.run();
            fail("Se esperaba un error en " + campoEsperado);
        } catch (ErrorNegocioException e) {
            assertEquals(ErrorApp.DATOS_INVALIDOS, e.getError());
            assertEquals(true, e.getDetalle().startsWith(campoEsperado));
        }
    }

    @Test
    public void productoValidoDevuelveElPrecioEnCentavos() {
        assertEquals(625, ValidacionAdmin.validarProducto("Casamiento con carne asada", "Arroz con frijol...",
                "$6.25", "platos-fuertes"));
        assertEquals(150, ValidacionAdmin.validarProducto("Horchata", null, "1,50", "bebidas"));
    }

    @Test
    public void productoConCamposInvalidos() {
        esperarCampo("Nombre", () -> ValidacionAdmin.validarProducto("  ", "", "6.25", "c1"));
        esperarCampo("Precio", () -> ValidacionAdmin.validarProducto("Horchata", "", "gratis", "c1"));
        esperarCampo("Precio", () -> ValidacionAdmin.validarProducto("Horchata", "", "0", "c1"));
        esperarCampo("Categoría", () -> ValidacionAdmin.validarProducto("Horchata", "", "1.50", null));
        StringBuilder larga = new StringBuilder();
        for (int i = 0; i < 301; i++) {
            larga.append('a');
        }
        esperarCampo("Descripción", () -> ValidacionAdmin.validarProducto("Horchata", larga.toString(), "1.50", "c1"));
    }

    @Test
    public void numeroDeMesa() {
        ValidacionAdmin.validarNumeroMesa(1);
        ValidacionAdmin.validarNumeroMesa(999);
        esperarCampo("Número de mesa", () -> ValidacionAdmin.validarNumeroMesa(0));
        esperarCampo("Número de mesa", () -> ValidacionAdmin.validarNumeroMesa(1000));
    }

    @Test
    public void formularioDeUsuario() {
        ValidacionAdmin.validarUsuario("Luis Torres", "ltorres", "secreto1", Rol.MESERO);
        ValidacionAdmin.validarUsuario("Luis Torres", null, null, Rol.MESERO); // al editar
        esperarCampo("Nombre", () -> ValidacionAdmin.validarUsuario("", "ltorres", "secreto1", Rol.MESERO));
        esperarCampo("Usuario", () -> ValidacionAdmin.validarUsuario("Luis", "l torres", "secreto1", Rol.MESERO));
        esperarCampo("Contraseña", () -> ValidacionAdmin.validarUsuario("Luis", "ltorres", "123", Rol.MESERO));
        esperarCampo("Rol", () -> ValidacionAdmin.validarUsuario("Luis", "ltorres", "secreto1", null));
    }

    @Test
    public void elAdminNoPuedeQuitarseElRolNiDesactivarse() {
        ValidacionAdmin.validarCambioSobreSiMismo("a1", "a1", Rol.ADMIN, true);
        ValidacionAdmin.validarCambioSobreSiMismo("a1", "otro", Rol.MESERO, false);
        for (Runnable cambio : new Runnable[]{
                () -> ValidacionAdmin.validarCambioSobreSiMismo("a1", "a1", Rol.COCINA, null),
                () -> ValidacionAdmin.validarCambioSobreSiMismo("a1", "a1", null, false)}) {
            try {
                cambio.run();
                fail();
            } catch (ErrorNegocioException e) {
                assertEquals(ErrorApp.NO_PUEDE_MODIFICARSE, e.getError());
            }
        }
    }

    @Test
    public void nombreDelRestaurante() {
        ValidacionAdmin.validarNombreRestaurante("Pupusería La Ceiba");
        ValidacionAdmin.validarNombreRestaurante("  La Ceiba  ");
        String campo = "Nombre del restaurante (2 a 60 caracteres)";
        esperarCampo(campo, () -> ValidacionAdmin.validarNombreRestaurante(null));
        esperarCampo(campo, () -> ValidacionAdmin.validarNombreRestaurante("   "));
        esperarCampo(campo, () -> ValidacionAdmin.validarNombreRestaurante("A"));
        esperarCampo(campo, () -> ValidacionAdmin.validarNombreRestaurante(new String(new char[61]).replace('\0', 'x')));
    }

    @Test
    public void nombreDelRestauranteSeLimpia() {
        assertEquals("Pupusería La Ceiba",
                com.example.ordereasy.domain.usecase.cliente.ObtenerNombreRestaurante.limpiar("  Pupusería   La Ceiba "));
        assertEquals(null, com.example.ordereasy.domain.usecase.cliente.ObtenerNombreRestaurante.limpiar("   "));
        assertEquals(null, com.example.ordereasy.domain.usecase.cliente.ObtenerNombreRestaurante.limpiar(null));
    }
}
