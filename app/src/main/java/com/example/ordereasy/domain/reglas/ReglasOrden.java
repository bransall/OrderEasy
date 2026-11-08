package com.example.ordereasy.domain.reglas;

import com.example.ordereasy.data.enums.EstadoOrden;
import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.util.Constantes;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;

import java.util.Locale;

/** Reglas para que el personal cambie el estado de una orden. Se aplican dentro de la transacción. */
public final class ReglasOrden {

    private ReglasOrden() {
    }

    /**
     * Valida un cambio de estado hecho por el personal:
     * - solo al estado siguiente (si otro empleado ya la avanzó, se rechaza y se dice en qué estado está);
     * - solo desde el módulo responsable (cocina: COCINANDO y LISTA; mesero: ENTREGADA);
     * - para pasar a COCINANDO hay que indicar los minutos estimados.
     *
     * @param modulo módulo desde el que se hace el cambio (el que eligió en "Acceso del personal")
     * @throws ErrorNegocioException TRANSICION_INVALIDA, SIN_PERMISO o MINUTOS_INVALIDOS
     */
    public static void validarCambio(EstadoOrden actual, EstadoOrden nuevo, Rol modulo, Integer minutos) {
        if (actual == null || !actual.puedeCambiarA(nuevo)) {
            throw new ErrorNegocioException(ErrorApp.TRANSICION_INVALIDA, detalleEstado(actual));
        }
        Rol responsable = nuevo.rolResponsable();
        // CANCELADA no tiene responsable del personal: solo la cancela el cliente al terminar su visita.
        if (responsable == null || modulo != responsable) {
            throw new ErrorNegocioException(ErrorApp.SIN_PERMISO);
        }
        if (nuevo == EstadoOrden.COCINANDO) {
            validarMinutos(minutos);
        }
    }

    /** La cocina corrige los minutos estimados mientras la orden está COCINANDO. */
    public static void validarActualizacionMinutos(EstadoOrden actual, Rol modulo, Integer minutos) {
        if (actual != EstadoOrden.COCINANDO) {
            throw new ErrorNegocioException(ErrorApp.TRANSICION_INVALIDA, detalleEstado(actual));
        }
        if (modulo != Rol.COCINA) {
            throw new ErrorNegocioException(ErrorApp.SIN_PERMISO);
        }
        validarMinutos(minutos);
    }

    public static void validarMinutos(Integer minutos) {
        if (minutos == null || minutos < Constantes.MIN_MINUTOS_ESTIMADOS
                || minutos > Constantes.MAX_MINUTOS_ESTIMADOS) {
            throw new ErrorNegocioException(ErrorApp.MINUTOS_INVALIDOS);
        }
    }

    private static String detalleEstado(EstadoOrden actual) {
        return actual == null ? null : "ya está " + actual.getEtiqueta().toLowerCase(Locale.ROOT);
    }
}
