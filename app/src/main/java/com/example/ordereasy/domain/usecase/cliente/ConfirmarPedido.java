package com.example.ordereasy.domain.usecase.cliente;

import com.example.ordereasy.data.local.CarritoItemEntity;
import com.example.ordereasy.data.repository.AuthRepository;
import com.example.ordereasy.data.repository.CarritoRepository;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.domain.reglas.LineaPedido;
import com.example.ordereasy.session.SesionCliente;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

import java.util.ArrayList;
import java.util.List;

/**
 * Carrito y Confirmación → "Confirmar pedido".
 * Toma el carrito guardado en el teléfono, crea las órdenes con una transacción (que revalida la
 * visita, la disponibilidad y los precios, y divide el pedido por tiempos de servicio) y, si sale
 * bien, vacía el carrito.
 */
public class ConfirmarPedido {

    private final AuthRepository auth;
    private final OrdenRepository ordenes;
    private final CarritoRepository carrito;
    private final SesionCliente sesion;

    public ConfirmarPedido(AuthRepository auth, OrdenRepository ordenes, CarritoRepository carrito,
                           SesionCliente sesion) {
        this.auth = auth;
        this.ordenes = ordenes;
        this.carrito = carrito;
        this.sesion = sesion;
    }

    /**
     * @param bebidasConLaComida si las bebidas salen con la comida; por defecto (false) salen antes,
     *                           con las entradas. Si el pedido solo trae bebidas, salen de inmediato.
     */
    public void ejecutar(boolean bebidasConLaComida, ResultadoCallback<PedidoConfirmado> callback) {
        String uid = auth.uidActual();
        if (!sesion.hayVisita() || uid == null || !auth.esClienteAnonimo()) {
            callback.alCompletar(Resultado.error(ErrorApp.VISITA_NO_ACTIVA));
            return;
        }
        String visitaId = sesion.getVisitaId();

        carrito.obtenerItems(r -> {
            List<CarritoItemEntity> items = r.esExito() ? r.getDato() : null;
            if (items == null || items.isEmpty()) {
                callback.alCompletar(Resultado.error(ErrorApp.CARRITO_VACIO));
                return;
            }
            long totalEnPantalla = CarritoRepository.calcularTotal(items);
            List<LineaPedido> lineas = new ArrayList<>();
            for (CarritoItemEntity item : items) {
                lineas.add(new LineaPedido(item.productoId, item.cantidad, item.nombre));
            }

            ordenes.crearOrden(visitaId, uid, lineas, bebidasConLaComida, creadas -> {
                if (!creadas.esExito()) {
                    callback.alCompletar(Resultado.error(creadas.getError(), creadas.getDetalle()));
                    return;
                }
                carrito.vaciar(null);
                PedidoConfirmado pedido = new PedidoConfirmado(creadas.getDato(), false);
                boolean cambiaronPrecios = pedido.getTotalCentavos() != totalEnPantalla;
                callback.alCompletar(Resultado.exito(new PedidoConfirmado(creadas.getDato(), cambiaronPrecios)));
            });
        });
    }
}
