package com.example.ordereasy.data.model;

import com.google.firebase.firestore.DocumentId;

/**
 * Código secreto de una mesa. Documento: codigosMesa/{numero}.
 * Solo el admin puede leerlo. Las reglas de Firestore lo comparan con el código
 * que envía el cliente al registrar su llegada.
 */
public class CodigoMesa {

    @DocumentId
    private String id;
    private String codigo;

    public CodigoMesa() {
    }

    public CodigoMesa(String codigo) {
        this.codigo = codigo;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
}
