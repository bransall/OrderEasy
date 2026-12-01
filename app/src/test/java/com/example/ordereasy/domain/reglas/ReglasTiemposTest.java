package com.example.ordereasy.domain.reglas;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.ordereasy.data.enums.Tiempo;
import com.example.ordereasy.data.model.ItemOrden;
import com.example.ordereasy.domain.reglas.ReglasTiempos.Grupo;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public class ReglasTiemposTest {

    private static ItemOrden item(String nombre, String categoriaId, String categoriaNombre) {
        ItemOrden i = new ItemOrden(nombre, nombre, 100, 1);
        i.setCategoriaId(categoriaId);
        i.setCategoriaNombre(categoriaNombre);
        return i;
    }

    private static final ItemOrden PUPUSAS = item("Pupusas", "entradas", "Entradas");
    private static final ItemOrden HORCHATA = item("Horchata", "bebidas", "Bebidas");
    private static final ItemOrden CASAMIENTO = item("Casamiento", "platos-fuertes", "Platos fuertes");
    private static final ItemOrden QUESADILLA = item("Quesadilla", "postres", "Postres");

    private static List<String> nombres(List<ItemOrden> items) {
        List<String> n = new ArrayList<>();
        for (ItemOrden i : items) {
            n.add(i.getNombre());
        }
        return n;
    }

    @Test
    public void grupoPorIdONombreDeLaCategoria() {
        assertEquals(Grupo.ENTRADA, ReglasTiempos.grupoDe("entradas", null));
        assertEquals(Grupo.BEBIDA, ReglasTiempos.grupoDe("x1", "Bebidas"));
        assertEquals(Grupo.POSTRE, ReglasTiempos.grupoDe(null, "POSTRES"));
        assertEquals(Grupo.FUERTE, ReglasTiempos.grupoDe("platos-fuertes", "Platos fuertes"));
        assertEquals(Grupo.FUERTE, ReglasTiempos.grupoDe(null, null));
    }

    @Test
    public void pedidoCompletoSaleEnTresTiemposConBebidasAntes() {
        Map<Tiempo, List<ItemOrden>> t = ReglasTiempos.dividir(
                Arrays.asList(CASAMIENTO, HORCHATA, QUESADILLA, PUPUSAS), false);
        assertEquals(Arrays.asList(Tiempo.PRIMERO, Tiempo.FUERTE, Tiempo.POSTRE), new ArrayList<>(t.keySet()));
        // Dentro del primer tiempo: entradas antes que bebidas, aunque se pidieron al revés.
        assertEquals(Arrays.asList("Pupusas", "Horchata"), nombres(t.get(Tiempo.PRIMERO)));
        assertEquals(Collections.singletonList("Casamiento"), nombres(t.get(Tiempo.FUERTE)));
        assertEquals(Collections.singletonList("Quesadilla"), nombres(t.get(Tiempo.POSTRE)));
    }

    @Test
    public void bebidasConLaComidaVanConElPlatoFuerte() {
        Map<Tiempo, List<ItemOrden>> t = ReglasTiempos.dividir(Arrays.asList(PUPUSAS, HORCHATA, CASAMIENTO), true);
        assertEquals(Collections.singletonList("Pupusas"), nombres(t.get(Tiempo.PRIMERO)));
        assertEquals(Arrays.asList("Horchata", "Casamiento"), nombres(t.get(Tiempo.FUERTE)));
    }

    @Test
    public void bebidasConLaComidaSinPlatoFuerteVanConLoQueHaya() {
        assertEquals(Collections.singleton(Tiempo.PRIMERO),
                ReglasTiempos.dividir(Arrays.asList(PUPUSAS, HORCHATA), true).keySet());
        assertEquals(Collections.singleton(Tiempo.POSTRE),
                ReglasTiempos.dividir(Arrays.asList(QUESADILLA, HORCHATA), true).keySet());
    }

    @Test
    public void soloBebidasSalenDeInmediatoEnUnaOrden() {
        Map<Tiempo, List<ItemOrden>> t = ReglasTiempos.dividir(Collections.singletonList(HORCHATA), true);
        assertEquals(Collections.singleton(Tiempo.PRIMERO), t.keySet());
    }

    @Test
    public void soloSePreguntaPorBebidasSiHayBebidasYComida() {
        assertTrue(ReglasTiempos.hayQuePreguntarPorBebidas(Arrays.asList(Grupo.BEBIDA, Grupo.FUERTE)));
        assertFalse(ReglasTiempos.hayQuePreguntarPorBebidas(Arrays.asList(Grupo.BEBIDA, Grupo.BEBIDA)));
        assertFalse(ReglasTiempos.hayQuePreguntarPorBebidas(Arrays.asList(Grupo.ENTRADA, Grupo.FUERTE)));
        assertEquals(2, ReglasTiempos.gruposPorTiempo(Arrays.asList(Grupo.BEBIDA, Grupo.FUERTE), false).size());
        assertEquals(1, ReglasTiempos.gruposPorTiempo(Arrays.asList(Grupo.BEBIDA, Grupo.FUERTE), true).size());
    }

    @Test
    public void laEtiquetaDiceLoQueLlevaCadaOrden() {
        assertEquals("Entradas y bebidas", ReglasTiempos.etiqueta(Arrays.asList(Grupo.BEBIDA, Grupo.ENTRADA)));
        assertEquals("Entradas", ReglasTiempos.etiqueta(Collections.singletonList(Grupo.ENTRADA)));
        assertEquals("Bebidas", ReglasTiempos.etiqueta(Collections.singletonList(Grupo.BEBIDA)));
        assertEquals("Plato fuerte", ReglasTiempos.etiqueta(Collections.singletonList(Grupo.FUERTE)));
        assertEquals("Plato fuerte y bebidas", ReglasTiempos.etiqueta(Arrays.asList(Grupo.FUERTE, Grupo.BEBIDA)));
        assertEquals("Postre", ReglasTiempos.etiqueta(Collections.singletonList(Grupo.POSTRE)));
    }

    @Test
    public void pedidoCompletoSeAnunciaConSuContenido() {
        // Entradas, bebidas (antes), plato fuerte y postre → 3 órdenes con estos nombres.
        List<String> etiquetas = new ArrayList<>();
        for (List<ItemOrden> items : ReglasTiempos.dividir(
                Arrays.asList(PUPUSAS, HORCHATA, CASAMIENTO, QUESADILLA), false).values()) {
            com.example.ordereasy.data.model.Orden orden = new com.example.ordereasy.data.model.Orden();
            orden.setTiempo(Tiempo.PRIMERO);
            orden.setItems(items);
            etiquetas.add(ReglasTiempos.etiquetaDe(orden));
        }
        assertEquals(Arrays.asList("Entradas y bebidas", "Plato fuerte", "Postre"), etiquetas);
        // Una orden de antes de la división por tiempos no lleva etiqueta.
        assertEquals(null, ReglasTiempos.etiquetaDe(new com.example.ordereasy.data.model.Orden()));
    }
}
