package com.example.ordereasy.data.repository;

import static org.junit.Assert.assertEquals;

import com.example.ordereasy.data.local.CarritoItemEntity;
import com.example.ordereasy.util.Constantes;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class CarritoCalculosTest {

    @Test
    public void sumaCantidadesSinPasarDelMaximo() {
        assertEquals(3, CarritoRepository.calcularNuevaCantidad(1, 2));
        assertEquals(Constantes.MAX_CANTIDAD_POR_PRODUCTO,
                CarritoRepository.calcularNuevaCantidad(Constantes.MAX_CANTIDAD_POR_PRODUCTO - 1, 5));
    }

    @Test
    public void totalYUnidadesDelCarrito() {
        List<CarritoItemEntity> carrito = Arrays.asList(
                new CarritoItemEntity("p1", "Casamiento con carne asada", 625, 1, null, 1, null, null),
                new CarritoItemEntity("p2", "Pupusas revueltas (3)", 700, 2, null, 2, null, null),
                new CarritoItemEntity("p3", "Horchata", 300, 2, null, 3, null, null));
        assertEquals(2625, CarritoRepository.calcularTotal(carrito));
        assertEquals(5, CarritoRepository.contarUnidades(carrito));
    }

    @Test
    public void carritoVacio() {
        assertEquals(0, CarritoRepository.calcularTotal(Collections.emptyList()));
        assertEquals(0, CarritoRepository.contarUnidades(null));
    }
}
