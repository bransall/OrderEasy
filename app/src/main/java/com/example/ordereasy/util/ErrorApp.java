package com.example.ordereasy.util;

/** Errores de negocio que la interfaz sabe mostrar. Cada uno trae un mensaje listo para el usuario. */
public enum ErrorApp {
    // Mesas y visitas
    MESA_INEXISTENTE("Esa mesa no existe"),
    MESA_OCUPADA("Esta mesa ya tiene una visita activa"),
    CODIGO_INVALIDO("El código de la mesa no es correcto"),
    VISITA_NO_ACTIVA("Tu visita ya no está activa"),
    VISITA_NO_TERMINABLE("Espera a que te entreguen tu pedido antes de terminar la visita"),
    MESA_CON_VISITA_ACTIVA("No se puede eliminar una mesa ocupada"),
    YA_TIENE_VISITA("Ya tienes una visita activa"),
    QR_INVALIDO("Este código QR no pertenece a una mesa de OrderEasy"),

    // Pedidos
    CARRITO_VACIO("Tu pedido está vacío"),
    PRODUCTO_AGOTADO("Este producto ya no está disponible"),
    PRODUCTO_CON_ORDENES_ACTIVAS("Este producto tiene órdenes en curso. Márcalo como no disponible"),
    TRANSICION_INVALIDA("La orden no puede pasar a ese estado"),
    MINUTOS_INVALIDOS("Indica un tiempo estimado válido"),

    // Sesión y usuarios
    CREDENCIALES_INVALIDAS("Usuario o contraseña incorrectos"),
    ROL_INCORRECTO("Tu usuario no tiene acceso a este módulo"),
    USUARIO_INACTIVO("Tu usuario está desactivado. Contacta al administrador"),
    USUARIO_DUPLICADO("Ese nombre de usuario ya existe"),
    SIN_PERMISO("No tienes permiso para esta acción"),

    // Generales
    DATOS_INVALIDOS("Revisa los datos ingresados"),
    DATOS_DESACTUALIZADOS("La información acaba de cambiar. Intenta de nuevo"),
    SIN_CONEXION("Sin conexión. Revisa tu internet e intenta de nuevo"),
    DESCONOCIDO("Ocurrió un error inesperado. Intenta de nuevo");

    private final String mensaje;

    ErrorApp(String mensaje) {
        this.mensaje = mensaje;
    }

    public String getMensaje() {
        return mensaje;
    }
}
