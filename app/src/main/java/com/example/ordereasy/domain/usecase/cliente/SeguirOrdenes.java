package com.example.ordereasy.domain.usecase.cliente;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.ordereasy.data.model.Orden;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.data.repository.AuthRepository;
import com.example.ordereasy.data.repository.CarritoRepository;
import com.example.ordereasy.data.repository.OrdenRepository;
import com.example.ordereasy.data.repository.VisitaRepository;
import com.example.ordereasy.domain.reglas.DetectorCambiosEstado;
import com.example.ordereasy.session.SesionCliente;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;

import java.util.List;

/**
 * Seguimiento de la orden: escucha en tiempo real las órdenes de la visita y la visita misma.
 *
 * Uso en el ViewModel:
 * - observar {@link #ordenes()} y pasar cada lista por {@link DetectorCambiosEstado#procesar} para
 *   mostrar los avisos "se está preparando" y "está lista";
 * - observar {@link #visita()}: con CUENTA_PEDIDA se muestra la espera del cobro; si termina
 *   (se cobró, el admin liberó la mesa u otro cliente ocupó una mesa abandonada), llamar a
 *   {@link #olvidarVisita()} y volver al inicio.
 */
public class SeguirOrdenes {

    private final AuthRepository auth;
    private final OrdenRepository ordenes;
    private final VisitaRepository visitas;
    private final SesionCliente sesion;
    private final CarritoRepository carrito;

    public SeguirOrdenes(AuthRepository auth, OrdenRepository ordenes, VisitaRepository visitas,
                         SesionCliente sesion, CarritoRepository carrito) {
        this.auth = auth;
        this.ordenes = ordenes;
        this.visitas = visitas;
        this.sesion = sesion;
        this.carrito = carrito;
    }

    /** Si el cliente tiene una visita guardada (para decidir la pantalla inicial). */
    public boolean hayVisitaActiva() {
        return sesion.hayVisita() && auth.esClienteAnonimo();
    }

    /** "Mesa 4" del encabezado. */
    public int mesaNumero() {
        return sesion.getMesaNumero();
    }

    public LiveData<Resultado<List<Orden>>> ordenes() {
        if (!hayVisitaActiva()) {
            return new MutableLiveData<>(Resultado.error(ErrorApp.VISITA_NO_ACTIVA));
        }
        return ordenes.escucharDeVisita(sesion.getVisitaId(), auth.uidActual());
    }

    public LiveData<Resultado<Visita>> visita() {
        if (!hayVisitaActiva()) {
            return new MutableLiveData<>(Resultado.error(ErrorApp.VISITA_NO_ACTIVA));
        }
        return visitas.escuchar(sesion.getVisitaId());
    }

    /** Un detector nuevo para cada pantalla de seguimiento. */
    public DetectorCambiosEstado nuevoDetector() {
        return new DetectorCambiosEstado();
    }

    /** True si la visita terminó (cobrada, cancelada o borrada). Con la cuenta pedida sigue abierta. */
    public static boolean visitaTerminada(Resultado<Visita> resultado) {
        if (resultado == null || !resultado.esExito()) {
            return false;
        }
        Visita visita = resultado.getDato();
        return visita == null || visita.getEstado() == null || visita.getEstado().esFinal();
    }

    /** Borra la visita y el carrito del teléfono cuando la visita terminó por fuera de la app. */
    public void olvidarVisita() {
        sesion.limpiar();
        carrito.vaciar(null);
    }
}
