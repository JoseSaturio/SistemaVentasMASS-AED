package modelo;

/**
 * Registro de movimiento para la Pila Dinamica (LIFO) de control y deshacer.
 */
public class MovimientoPila {
    private String tipo;
    private String detalle;
    private String codigoProducto;
    private int cantidad;
    private Producto respaldo; // copia del producto para poder deshacer (puede ser null)

    public MovimientoPila(String tipo, String detalle, String codigoProducto, int cantidad) {
        this.tipo = tipo;
        this.detalle = detalle;
        this.codigoProducto = codigoProducto;
        this.cantidad = cantidad;
    }

    public MovimientoPila(String tipo, String detalle, String codigoProducto, int cantidad, Producto respaldo) {
        this(tipo, detalle, codigoProducto, cantidad);
        this.respaldo = respaldo;
    }

    public Producto getRespaldo() { return respaldo; }
    public String getTipo() { return tipo; }
    public String getDetalle() { return detalle; }
    public String getCodigoProducto() { return codigoProducto; }
    public int getCantidad() { return cantidad; }

    @Override
    public String toString() {
        return "[" + tipo + "] " + detalle;
    }
}
