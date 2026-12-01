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
    MESA_DUPLICADA("Ya existe una mesa con ese número"),
    MESA_CON_PEDIDOS_EN_CURSO("Esta mesa tiene pedidos en preparación o listos. Entrégalos antes de liberarla"),
    VISITA_CON_CONSUMO("Ya recibiste pedidos. Pide la cuenta para pagar antes de irte"),
    MESA_CON_CONSUMO("Esta mesa tiene consumo sin pagar. Usa \"Cobrar cuenta\""),
    YA_TIENE_VISITA("Ya tienes una visita activa"),
    QR_INVALIDO("Este código QR no pertenece a una mesa de EasyOrder"),

    // Cuenta y cobro
    CUENTA_CON_PEDIDOS_EN_CURSO("Espera a que te entreguen todos tus pedidos antes de pedir la cuenta"),
    CUENTA_SIN_CONSUMO("Aún no tienes consumo que pagar. Puedes terminar la visita"),
    CUENTA_YA_PEDIDA("Ya pediste la cuenta. Un mesero pasará a cobrarte"),
    CUENTA_NO_PEDIDA("Esta mesa todavía no ha pedido la cuenta"),
    CUENTA_YA_COBRADA("Esta cuenta ya fue cobrada"),
    COBRO_CON_PEDIDOS_EN_CURSO("Esta mesa tiene pedidos en preparación o listos. Entrégalos antes de cobrar"),
    COBRO_SIN_CONSUMO("Esta mesa no tiene consumo que cobrar. Usa \"Liberar mesa\""),
    FORMA_PAGO_REQUERIDA("Elige cómo pagó el cliente: efectivo o tarjeta"),

    // Pedidos
    CARRITO_VACIO("Tu pedido está vacío"),
    PRODUCTO_AGOTADO("Este producto ya no está disponible"),
    PRODUCTO_CON_ORDENES_ACTIVAS("Este producto tiene órdenes en curso. Márcalo como no disponible"),
    TRANSICION_INVALIDA("La orden no puede pasar a ese estado"),
    ORDEN_INEXISTENTE("Esta orden ya no existe"),
    MINUTOS_INVALIDOS("Indica un tiempo estimado válido"),

    // Sesión y usuarios
    CREDENCIALES_INVALIDAS("Usuario o contraseña incorrectos"),
    ROL_INCORRECTO("Tu usuario no tiene acceso a este módulo"),
    USUARIO_INACTIVO("Tu usuario está desactivado. Contacta al administrador"),
    PERFIL_NO_ENCONTRADO("Tu usuario no tiene un perfil asignado. Contacta al administrador"),
    SESION_EXPIRADA("Tu sesión terminó. Inicia sesión de nuevo"),
    USUARIO_DUPLICADO("Ese nombre de usuario ya existe"),
    SIN_PERMISO("No tienes permiso para esta acción"),
    CUENTA_PENDIENTE("Tu cuenta está pendiente de aprobación. El administrador debe activarla"),
    DEMASIADOS_INTENTOS("Demasiados intentos. Espera unos minutos e intenta de nuevo"),
    NO_PUEDE_MODIFICARSE("No puedes quitarte el rol de administrador ni desactivar tu propio usuario"),

    // Administración
    FOTO_NO_SUBIDA("No se pudo subir la foto. Revisa tu conexión o prueba con otra imagen"),
    DATOS_YA_CARGADOS("La base ya tiene datos. La carga inicial solo se hace con la base vacía"),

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
