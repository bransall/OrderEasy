package com.example.ordereasy.data.semilla;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.ordereasy.util.Constantes;

import org.junit.Test;

import java.util.HashSet;
import java.util.Set;

public class DatosInicialesTest {

    @Test
    public void cadaProductoPerteneceAUnaCategoriaExistente() {
        Set<String> ids = new HashSet<>();
        for (DatosIniciales.CategoriaSemilla c : DatosIniciales.CATEGORIAS) {
            ids.add(c.id);
        }
        int total = 0;
        for (DatosIniciales.ProductoSemilla p : DatosIniciales.PRODUCTOS) {
            assertTrue(p.nombre, ids.contains(p.categoriaId));
            assertTrue(p.nombre, p.precioCentavos > 0);
            assertTrue(p.nombre, p.nombre.length() <= Constantes.MAX_LONGITUD_NOMBRE);
            assertTrue(p.nombre, p.descripcion.length() <= Constantes.MAX_LONGITUD_DESCRIPCION);
        }
        for (String id : ids) {
            total += DatosIniciales.productosEn(id);
        }
        assertEquals(DatosIniciales.PRODUCTOS.size(), total);
    }

    @Test
    public void nombresEIdsDeProductosSinRepetir() {
        Set<String> nombres = new HashSet<>();
        Set<String> ids = new HashSet<>();
        for (DatosIniciales.ProductoSemilla p : DatosIniciales.PRODUCTOS) {
            assertTrue("Nombre repetido: " + p.nombre, nombres.add(p.nombre));
            assertTrue("ID repetido: " + p.id, ids.add(p.id));
            assertTrue("ID inválido: " + p.id, p.id.matches("^[a-z0-9-]+$"));
        }
    }
}
