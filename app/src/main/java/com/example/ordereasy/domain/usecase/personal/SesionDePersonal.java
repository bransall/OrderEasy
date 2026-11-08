package com.example.ordereasy.domain.usecase.personal;

import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.repository.AuthRepository;
import com.example.ordereasy.session.SesionPersonal;

/**
 * Comprueba que haya un empleado con sesión abierta en un módulo concreto.
 * La usan los casos de uso de cocina y mesero antes de escribir en Firestore.
 */
public final class SesionDePersonal {

    private final AuthRepository auth;
    private final SesionPersonal sesion;

    public SesionDePersonal(AuthRepository auth, SesionPersonal sesion) {
        this.auth = auth;
        this.sesion = sesion;
    }

    /**
     * UID del empleado si tiene sesión en Firebase (no anónima) y entró al módulo indicado; si no, null.
     * Que sea el mismo uid que guardó el login evita usar una sesión vieja de otra persona.
     */
    public String uidSiEstaEn(Rol modulo) {
        String uid = auth.uidActual();
        if (uid == null || auth.esClienteAnonimo() || !sesion.haySesion()) {
            return null;
        }
        if (!uid.equals(sesion.getUid()) || sesion.getRol() != modulo) {
            return null;
        }
        return uid;
    }
}
