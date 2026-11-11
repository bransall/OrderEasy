package com.example.ordereasy.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

/**
 * Producto dentro del carrito, guardado en el teléfono con Room.
 * Si la app se cierra antes de confirmar, el carrito no se pierde.
 * El precio guardado aquí es solo para mostrar: al confirmar se usa el precio actual de Firestore.
 */
@Entity(tableName = "carrito_item")
public class CarritoItemEntity {

    @PrimaryKey
    @NonNull
    public String productoId = "";
    public String nombre;
    public long precioCentavos;
    public int cantidad;
    public String fotoUrl;
    /** Momento en que se agregó, para mostrar el carrito en ese orden. */
    public long agregadoEn;
    /** Categoría del producto: decide si hay que preguntar cuándo se quieren las bebidas. */
    public String categoriaId;
    public String categoriaNombre;

    public CarritoItemEntity() {
    }

    @Ignore
    public CarritoItemEntity(@NonNull String productoId, String nombre, long precioCentavos,
                             int cantidad, String fotoUrl, long agregadoEn, String categoriaId,
                             String categoriaNombre) {
        this.productoId = productoId;
        this.nombre = nombre;
        this.precioCentavos = precioCentavos;
        this.cantidad = cantidad;
        this.fotoUrl = fotoUrl;
        this.agregadoEn = agregadoEn;
        this.categoriaId = categoriaId;
        this.categoriaNombre = categoriaNombre;
    }

    public long subtotalCentavos() {
        return precioCentavos * cantidad;
    }
}
