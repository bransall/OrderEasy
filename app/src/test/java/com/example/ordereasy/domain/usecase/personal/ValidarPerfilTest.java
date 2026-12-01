package com.example.ordereasy.domain.usecase.personal;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.model.Usuario;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.Resultado;

import org.junit.Test;

public class ValidarPerfilTest {

    private static Resultado<Usuario> perfil(Rol rol, boolean activo) {
        Usuario u = new Usuario("María López", "cocina01", rol);
        u.setActivo(activo);
        return Resultado.exito(u);
    }

    @Test
    public void entraConSuRol() {
        assertNull(IniciarSesion.validarPerfil(perfil(Rol.COCINA, true), Rol.COCINA));
        assertNull(IniciarSesion.validarPerfil(perfil(Rol.ADMIN, true), Rol.MESERO));
    }

    @Test
    public void rechazaRolIncorrecto() {
        assertEquals(ErrorApp.ROL_INCORRECTO, IniciarSesion.validarPerfil(perfil(Rol.MESERO, true), Rol.ADMIN));
        assertEquals(ErrorApp.ROL_INCORRECTO, IniciarSesion.validarPerfil(perfil(Rol.COCINA, true), Rol.MESERO));
    }

    @Test
    public void rechazaUsuarioDesactivado() {
        assertEquals(ErrorApp.USUARIO_INACTIVO, IniciarSesion.validarPerfil(perfil(Rol.COCINA, false), Rol.COCINA));
    }

    @Test
    public void cuentaRegistradaSinAprobarAvisaQueEstaPendiente() {
        Resultado<Usuario> pendiente = perfil(Rol.MESERO, false);
        pendiente.getDato().setPendiente(true);
        assertEquals(ErrorApp.CUENTA_PENDIENTE, IniciarSesion.validarPerfil(pendiente, Rol.MESERO));
    }

    @Test
    public void rechazaCuentaSinPerfil() {
        assertEquals(ErrorApp.PERFIL_NO_ENCONTRADO,
                IniciarSesion.validarPerfil(Resultado.exito(null), Rol.COCINA));
        assertEquals(ErrorApp.PERFIL_NO_ENCONTRADO,
                IniciarSesion.validarPerfil(Resultado.error(ErrorApp.SIN_PERMISO), Rol.COCINA));
        assertEquals(ErrorApp.SIN_CONEXION,
                IniciarSesion.validarPerfil(Resultado.error(ErrorApp.SIN_CONEXION), Rol.COCINA));
    }
}
