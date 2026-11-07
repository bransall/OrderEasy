package com.example.ordereasy.domain.reglas;

/** Lo que el cliente quiere pedir de un producto: el ID y la cantidad que tiene en su carrito. */
public class LineaPedido {

    private final String productoId;
    private final int cantidad;
    /** Nombre que se mostraba en el carrito, por si el producto ya no existe. */
    private final String nombreEnCarrito;

    public LineaPedido(String productoId, int cantidad, String nombreEnCarrito) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.nombreEnCarrito = nombreEnCarrito;
    }

    public String getProductoId() {
        return productoId;
    }

    public int getCantidad() {
        return cantidad;
    }

    public String getNombreEnCarrito() {
        return nombreEnCarrito;
    }
}
