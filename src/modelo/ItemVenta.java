package modelo;

import java.io.Serializable;

/**
 * Detalle de cada producto agregado a una venta en la tienda MASS.
 */
public class ItemVenta implements Serializable {
    private Producto producto;
    private int cantidad;
    private double subtotal;

    public ItemVenta(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
        this.subtotal = producto.getPrecio() * cantidad;
    }

    public Producto getProducto() { return producto; }
    public int getCantidad() { return cantidad; }
    public double getSubtotal() { return subtotal; }

    @Override
    public String toString() {
        return String.format("%s x%d -> S/ %.2f", producto.getNombre(), cantidad, subtotal);
    }
}
