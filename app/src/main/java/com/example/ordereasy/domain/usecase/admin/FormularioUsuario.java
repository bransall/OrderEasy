package com.example.ordereasy.domain.usecase.admin;

import com.example.ordereasy.data.enums.Rol;

/** Lo que el admin escribió en "Nuevo usuario". */
public class FormularioUsuario {

    public String nombreCompleto;
    /** Nombre de usuario con el que entrará ("ltorres"). */
    public String usuario;
    public String password;
    public Rol rol;
}
