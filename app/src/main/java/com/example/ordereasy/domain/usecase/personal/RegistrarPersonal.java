package com.example.ordereasy.domain.usecase.personal;

import com.example.ordereasy.data.enums.Rol;
import com.example.ordereasy.data.model.Usuario;
import com.example.ordereasy.data.repository.UsuarioRepository;
import com.example.ordereasy.domain.reglas.ValidacionAdmin;
import com.example.ordereasy.util.Credenciales;
import com.example.ordereasy.util.ErrorApp;
import com.example.ordereasy.util.ErrorNegocioException;
import com.example.ordereasy.util.Resultado;
import com.example.ordereasy.util.ResultadoCallback;

/**
 * "Crear cuenta" del personal: un cocinero o mesero se registra con su nombre, usuario y contraseña.
 * La API crea la cuenta, pero queda pendiente (inactiva) hasta que el administrador la apruebe;
 * nadie puede registrarse como administrador.
 */
public class RegistrarPersonal {

    private final UsuarioRepository usuarios;

    public RegistrarPersonal(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    public void ejecutar(String nombre, String usuario, String password, String confirmacion, Rol rol,
                         ResultadoCallback<Usuario> callback) {
        try {
            ValidacionAdmin.validarUsuario(nombre, usuario, password, rol);
        } catch (ErrorNegocioException e) {
            callback.alCompletar(Resultado.error(e.getError(), e.getDetalle()));
            return;
        }
        if (rol == Rol.ADMIN) {
            callback.alCompletar(Resultado.error(ErrorApp.DATOS_INVALIDOS, "Rol (Cocina o Mesero)"));
            return;
        }
        if (!password.equals(confirmacion)) {
            callback.alCompletar(Resultado.error(ErrorApp.DATOS_INVALIDOS, "Las contraseñas no coinciden"));
            return;
        }
        usuarios.registrar(nombre.trim(), Credenciales.normalizarUsuario(usuario), password, rol, callback);
    }
}
