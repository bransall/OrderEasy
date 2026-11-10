package com.example.ordereasy.domain.usecase.cliente;

import com.example.ordereasy.data.enums.EstadoVisita;
import com.example.ordereasy.data.model.Visita;
import com.example.ordereasy.data.repository.AuthRepository;
import com.example.ordereasy.data.repository.CarritoRepository;
import com.example.ordereasy.data.repository.VisitaRepository;
import com.example.ordereasy.session.SesionCliente;
import com.example.ordereasy.util.ContenidoQr;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.GeneradorCodigo;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

/**
 * Bienvenida + Registro de mesa: el cliente ocupa una mesa con el QR o con número + código.
 *
 * Pasos:
 * 1. Valida el número y el formato del código.
 * 2. Abre (o reutiliza) la sesión anónima del cliente.
 * 3. Si este teléfono ya tiene una visita activa: la devuelve si es la misma mesa; si es otra, avisa.
 * 4. Ejecuta la transacción (mesa libre o abandonada → visita nueva + mesa OCUPADA).
 * 5. Guarda la visita en el teléfono y vacía cualquier carrito anterior.
 */
public class RegistrarLlegada {

    private final AuthRepository auth;
    private final VisitaRepository visitas;
    private final SesionCliente sesion;
    private final CarritoRepository carrito;

    public RegistrarLlegada(AuthRepository auth, VisitaRepository visitas, SesionCliente sesion,
                            CarritoRepository carrito) {
        this.auth = auth;
        this.visitas = visitas;
        this.sesion = sesion;
        this.carrito = carrito;
    }

    /** Con el texto leído del QR. */
    public void ejecutarDesdeQr(String contenidoQr, ResultadoCallback<Visita> callback) {
        ContenidoQr.DatosMesa datos = ContenidoQr.parsear(contenidoQr);
        if (datos == null) {
            // Se muestra lo que se leyó, para saber qué trae el QR si no es de una mesa.
            callback.alCompletar(Resultado.error(ErrorApp.QR_INVALIDO, "se leyó \"" + recortar(contenidoQr) + "\""));
            return;
        }
        ejecutar(datos.getNumero(), datos.getCodigo(), callback);
    }

    private static String recortar(String texto) {
        if (texto == null) {
            return "";
        }
        String limpio = texto.trim();
        return limpio.length() <= 60 ? limpio : limpio.substring(0, 60) + "…";
    }

    /** Con el número y el código escritos a mano. */
    public void ejecutar(int numeroMesa, String codigoEscrito, ResultadoCallback<Visita> callback) {
        if (numeroMesa <= 0) {
            callback.alCompletar(Resultado.error(ErrorApp.MESA_INEXISTENTE));
            return;
        }
        String codigo = GeneradorCodigo.normalizar(codigoEscrito);
        if (!GeneradorCodigo.esFormatoValido(codigo)) {
            callback.alCompletar(Resultado.error(ErrorApp.CODIGO_INVALIDO));
            return;
        }

        auth.iniciarComoCliente(sesionAuth -> {
            if (!sesionAuth.esExito()) {
                callback.alCompletar(Resultado.error(sesionAuth.getError()));
                return;
            }
            String uid = sesionAuth.getDato();
            revisarVisitaGuardada(numeroMesa, codigo, uid, callback);
        });
    }

    private void revisarVisitaGuardada(int numeroMesa, String codigo, String uid,
                                       ResultadoCallback<Visita> callback) {
        if (!sesion.hayVisita()) {
            registrar(numeroMesa, codigo, uid, callback);
            return;
        }
        visitas.obtener(sesion.getVisitaId(), r -> {
            if (!r.esExito() && r.getError() == ErrorApp.SIN_CONEXION) {
                callback.alCompletar(Resultado.error(ErrorApp.SIN_CONEXION));
                return;
            }
            Visita guardada = r.esExito() ? r.getDato() : null;
            boolean sigueActiva = guardada != null && guardada.getEstado() == EstadoVisita.ACTIVA
                    && uid.equals(guardada.getClienteUid());
            if (!sigueActiva) {
                // La visita guardada ya terminó o no es de esta sesión: se descarta.
                sesion.limpiar();
                registrar(numeroMesa, codigo, uid, callback);
            } else if (guardada.getMesaNumero() == numeroMesa) {
                callback.alCompletar(Resultado.exito(guardada));
            } else {
                callback.alCompletar(Resultado.error(ErrorApp.YA_TIENE_VISITA,
                        "Mesa " + guardada.getMesaNumero()));
            }
        });
    }

    private void registrar(int numeroMesa, String codigo, String uid, ResultadoCallback<Visita> callback) {
        visitas.registrarLlegada(numeroMesa, codigo, uid, System.currentTimeMillis(), r -> {
            if (!r.esExito()) {
                // Si las reglas de Firestore rechazan la escritura, es porque el código no coincide.
                ErrorApp error = r.getError() == ErrorApp.SIN_PERMISO ? ErrorApp.CODIGO_INVALIDO : r.getError();
                callback.alCompletar(Resultado.error(error, r.getDetalle()));
                return;
            }
            Visita visita = r.getDato();
            sesion.guardarVisita(visita.getId(), visita.getMesaNumero());
            carrito.vaciar(null);
            callback.alCompletar(Resultado.exito(visita));
        });
    }
}
