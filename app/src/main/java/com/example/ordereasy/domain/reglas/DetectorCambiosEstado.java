package com.example.ordereasy.domain.reglas;

import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.util.Formato;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Compara cada lista de órdenes que llega en tiempo real con la anterior y detecta cuándo una
 * orden pasó a COCINANDO o a LISTA, para avisar al cliente dentro de la app.
 * La primera lista solo se memoriza: al abrir la pantalla no se repiten avisos viejos.
 * Cada pantalla de seguimiento usa su propio detector.
 */
public class DetectorCambiosEstado {

    private final Map<String, EstadoOrden> anteriores = new HashMap<>();
    private boolean primeraCarga = true;

    public List<Aviso> procesar(List<Orden> ordenes) {
        List<Aviso> avisos = new ArrayList<>();
        Map<String, EstadoOrden> actuales = new HashMap<>();
        for (Orden orden : ordenes) {
            if (orden.getId() == null || orden.getEstado() == null) {
                continue;
            }
            actuales.put(orden.getId(), orden.getEstado());
            EstadoOrden antes = anteriores.get(orden.getId());
            if (!primeraCarga && antes != null && antes != orden.getEstado()) {
                Aviso aviso = crearAviso(orden);
                if (aviso != null) {
                    avisos.add(aviso);
                }
            }
        }
        anteriores.clear();
        anteriores.putAll(actuales);
        primeraCarga = false;
        return avisos;
    }

    private static Aviso crearAviso(Orden orden) {
        // "#128" o "#128 (primer tiempo)" cuando el pedido se dividió por tiempos.
        String contenido = ReglasTiempos.etiquetaDe(orden);
        String numero = Formato.numeroOrden(orden.getNumero())
                + (contenido == null ? "" : " (" + contenido.toLowerCase(java.util.Locale.ROOT) + ")");
        switch (orden.getEstado()) {
            case COCINANDO:
                String tiempo = orden.getMinutosEstimados() == null ? ""
                        : " (unos " + orden.getMinutosEstimados() + " min)";
                return new Aviso(orden.getId(), EstadoOrden.COCINANDO,
                        "Tu orden " + numero + " se está preparando" + tiempo);
            case LISTA:
                return new Aviso(orden.getId(), EstadoOrden.LISTA,
                        "¡Tu orden " + numero + " está lista! El mesero la llevará pronto");
            default:
                return null;
        }
    }

    /** Aviso para mostrar en pantalla (banner, Snackbar o diálogo). */
    public static class Aviso {
        private final String ordenId;
        private final EstadoOrden estado;
        private final String mensaje;

        public Aviso(String ordenId, EstadoOrden estado, String mensaje) {
            this.ordenId = ordenId;
            this.estado = estado;
            this.mensaje = mensaje;
        }

        public String getOrdenId() {
            return ordenId;
        }

        public EstadoOrden getEstado() {
            return estado;
        }

        public String getMensaje() {
            return mensaje;
        }
    }
}
