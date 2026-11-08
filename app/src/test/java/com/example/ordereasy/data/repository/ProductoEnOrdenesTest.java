package com.example.ordereasy.data.repository;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.ordereasy.data.model.ItemOrden;
import com.example.ordereasy.data.model.Orden;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;

public class ProductoEnOrdenesTest {

    @Test
    public void detectaElProductoDentroDeLasOrdenes() {
        Orden a = new Orden();
        a.setItems(Arrays.asList(new ItemOrden("p1", "Horchata", 150, 1), new ItemOrden("p2", "Café", 100, 2)));
        Orden b = new Orden();
        b.setItems(null);
        assertTrue(OrdenRepository.contieneProducto(Arrays.asList(b, a), "p2"));
        assertFalse(OrdenRepository.contieneProducto(Arrays.asList(b, a), "p9"));
        assertFalse(OrdenRepository.contieneProducto(Collections.emptyList(), "p1"));
    }
}
