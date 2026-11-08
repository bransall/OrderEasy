package com.example.ordereasy.domain.usecase.personal;

import com.example.ordereasy.data.repository.AuthRepository;
import com.example.ordereasy.session.SesionPersonal;

/** Botón "⏻ Salir" de cocina, mesero y administración. */
public class CerrarSesion {

    private final AuthRepository auth;
    private final SesionPersonal sesion;

    public CerrarSesion(AuthRepository auth, SesionPersonal sesion) {
        this.auth = auth;
        this.sesion = sesion;
    }

    public void ejecutar() {
        auth.cerrarSesion();
        sesion.limpiar();
    }
}
