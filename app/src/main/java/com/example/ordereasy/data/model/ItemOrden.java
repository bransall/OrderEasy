package com.example.ordereasy.data.model;

/**
 * Línea de una orden. Guarda una copia del nombre y del precio del producto en el momento
 * del pedido: si el admin cambia el precio después, las órdenes ya hechas no se alteran.
 */
public class ItemOrden {

    private String productoId;
    private String nombre;
    private long precioCentavos;
    private int cantidad;
    private long subtotalCentavos;

    public ItemOrden() {
    }

    public ItemOrden(String productoId, String nombre, long precioCentavos, int cantidad) {
        this.productoId = productoId;
        this.nombre = nombre;
        this.precioCentavos = precioCentavos;
        this.cantidad = cantidad;
        this.subtotalCentavos = precioCentavos * cantidad;
    }

    public String getProductoId() { return productoId; }
    public void setProductoId(String productoId) { this.productoId = productoId; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public long getPrecioCentavos() { return precioCentavos; }
    public void setPrecioCentavos(long precioCentavos) { this.precioCentavos = precioCentavos; }

    public int getCantidad() { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    public long getSubtotalCentavos() { return subtotalCentavos; }
    public void setSubtotalCentavos(long subtotalCentavos) { this.subtotalCentavos = subtotalCentavos; }
}
