package com.example.ordereasy.util;

/** Valores fijos de la aplicación: nombres de colecciones y límites de las reglas de negocio. */
public final class Constantes {

    private Constantes() {
    }

    /**
     * Hora en que empieza el día de operación del restaurante (jornada). Lo vendido después de
     * medianoche y antes de esta hora cuenta en la jornada anterior: así "Ingresos hoy" no se
     * reinicia a mitad del servicio de la noche.
     */
    public static final int HORA_INICIO_JORNADA = 5;

    /**
     * Zona horaria del restaurante (El Salvador, UTC−6 todo el año). Las horas y los periodos se
     * calculan con ella aunque el teléfono tenga otra zona. Ver {@link Zona}.
     */
    public static final String ZONA_HORARIA = "America/El_Salvador";

    // Colecciones de Firestore
    public static final String COL_USUARIOS = "usuarios";
    public static final String COL_MESAS = "mesas";
    public static final String COL_CODIGOS_MESA = "codigosMesa";
    public static final String COL_CATEGORIAS = "categorias";
    public static final String COL_PRODUCTOS = "productos";
    public static final String COL_VISITAS = "visitas";
    public static final String COL_ORDENES = "ordenes";
    public static final String COL_CONTADORES = "contadores";
    /** configuracion/restaurante: datos del restaurante que ve el cliente (por ahora, su nombre). */
    public static final String COL_CONFIGURACION = "configuracion";
    public static final String DOC_RESTAURANTE = "restaurante";
    public static final int MIN_LONGITUD_NOMBRE_RESTAURANTE = 2;
    public static final int MAX_LONGITUD_NOMBRE_RESTAURANTE = 60;

    /** Documento contadores/ordenes, con el último número de orden asignado. */
    public static final String DOC_CONTADOR_ORDENES = "ordenes";
    public static final String CAMPO_ULTIMO_NUMERO = "ultimoNumero";

    /** Dominio interno para convertir "cocina01" en "cocina01@ordereasy.app" en Firebase Auth. */
    public static final String DOMINIO_CORREO_INTERNO = "ordereasy.app";

    /** Una visita sin pedidos se considera abandonada después de estos minutos. */
    public static final int MINUTOS_VISITA_ABANDONADA = 15;

    /**
     * API REST propia de EasyOrder (Node/Express) desplegada en AWS EC2, con HTTPS de Let's Encrypt.
     * La administración (productos, mesas, usuarios) y el registro del personal pasan por aquí.
     */
    public static final String API_URL_BASE = "https://54-80-75-251.sslip.io/api/v1/";

    /** Cloudinary: cuenta y "upload preset" sin firma para subir las fotos de los productos. */
    public static final String CLOUDINARY_CUENTA = "itr47zfh";
    public static final String CLOUDINARY_PRESET = "ordereasy";
    /** Lado mayor de la foto antes de subirla (px) y calidad JPEG: fotos livianas para el menú. */
    public static final int FOTO_LADO_MAXIMO = 1024;
    public static final int FOTO_CALIDAD_JPEG = 80;

    /** Longitud del código secreto de cada mesa. */
    public static final int LONGITUD_CODIGO_MESA = 5;

    /** Límites de validación. */
    public static final int MAX_CANTIDAD_POR_PRODUCTO = 20;
    public static final int MIN_MINUTOS_ESTIMADOS = 1;
    public static final int MAX_MINUTOS_ESTIMADOS = 180;
    public static final int MIN_LONGITUD_PASSWORD = 6;
    public static final int MAX_NUMERO_MESA = 999;
    public static final int MAX_LONGITUD_NOMBRE = 60;
    public static final int MAX_LONGITUD_DESCRIPCION = 300;
}
