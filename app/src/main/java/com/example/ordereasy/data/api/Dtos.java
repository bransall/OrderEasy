package com.example.ordereasy.data.api;

/** Cuerpos JSON que se envían y reciben de la API (Gson los convierte por nombre de campo). */
public final class Dtos {

    private Dtos() {
    }

    public static class ProductoSolicitud {
        /** Id generado en el teléfono (opcional): evita duplicados si la app reintenta. */
        public String id;
        public String nombre;
        public String descripcion;
        public long precioCentavos;
        public String categoriaId;
        public String fotoUrl;
        public boolean disponible;
    }

    public static class Disponibilidad {
        public final boolean disponible;

        public Disponibilidad(boolean disponible) {
            this.disponible = disponible;
        }
    }

    public static class NuevaMesa {
        public final int numero;

        public NuevaMesa(int numero) {
            this.numero = numero;
        }
    }

    /** Respuesta al crear una mesa o regenerar su código. */
    public static class MesaCreada {
        public int numero;
        public String codigo;
    }

    public static class UsuarioSolicitud {
        public final String nombre;
        public final String usuario;
        public final String password;
        public final String rol;

        public UsuarioSolicitud(String nombre, String usuario, String password, String rol) {
            this.nombre = nombre;
            this.usuario = usuario;
            this.password = password;
            this.rol = rol;
        }
    }

    public static class DatosUsuario {
        public final String nombre;
        public final String rol;

        public DatosUsuario(String nombre, String rol) {
            this.nombre = nombre;
            this.rol = rol;
        }
    }

    public static class Activo {
        public final boolean activo;

        public Activo(boolean activo) {
            this.activo = activo;
        }
    }

    public static class UsuarioRespuesta {
        public String id;
        public String nombre;
        public String usuario;
        public String rol;
        public boolean activo;
        public boolean pendiente;
    }

    /** {"error": {"codigo": "...", "mensaje": "...", "campo": "..."}} */
    public static class ErrorRespuesta {
        public Detalle error;

        public static class Detalle {
            public String codigo;
            public String mensaje;
            public String campo;
        }
    }
}
