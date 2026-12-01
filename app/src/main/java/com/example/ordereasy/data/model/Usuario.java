package com.example.ordereasy.data.model;

import com.example.ordereasy.data.enums.Rol;
import com.google.firebase.firestore.DocumentId;

/** Personal del restaurante. Documento: usuarios/{uid}, donde uid es el de Firebase Auth. */
public class Usuario {

    @DocumentId
    private String id;
    private String nombre;
    /** Nombre de usuario con el que inicia sesión (ej. "cocina01"). Único. */
    private String usuario;
    private Rol rol;
    private boolean activo = true;
    /** Se registró desde "Crear cuenta" y espera que el admin la apruebe (activo = false). */
    private boolean pendiente;

    /** Requerido por Firestore. */
    public Usuario() {
    }

    public Usuario(String nombre, String usuario, Rol rol) {
        this.nombre = nombre;
        this.usuario = usuario;
        this.rol = rol;
        this.activo = true;
    }

    /** Iniciales para el avatar (ej. "María López" → "ML"). */
    public String obtenerIniciales() {
        if (nombre == null || nombre.trim().isEmpty()) {
            return "?";
        }
        String[] partes = nombre.trim().split("\\s+");
        StringBuilder sb = new StringBuilder();
        sb.append(Character.toUpperCase(partes[0].charAt(0)));
        if (partes.length > 1) {
            sb.append(Character.toUpperCase(partes[partes.length - 1].charAt(0)));
        }
        return sb.toString();
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getUsuario() { return usuario; }
    public void setUsuario(String usuario) { this.usuario = usuario; }

    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }

    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
    public boolean isPendiente() { return pendiente; }
    public void setPendiente(boolean pendiente) { this.pendiente = pendiente; }
}
