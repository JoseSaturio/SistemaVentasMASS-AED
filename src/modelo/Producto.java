package modelo;

import java.io.Serializable;

/**
 * Representa un producto de abarrotes o tienda en el sistema de ventas MASS.
 */
public class Producto implements Comparable<Producto>, Serializable {
    private String codigo;
    private String nombre;
    private String categoria;
    private double precio;
    private int stock;
    private int unidadesVendidas;

    public Producto(String codigo, String nombre, String categoria, double precio, int stock) {
        this.codigo = codigo.trim().toUpperCase();
        this.nombre = nombre.trim();
        this.categoria = categoria.trim();
        this.precio = precio;
        this.stock = stock;
        this.unidadesVendidas = 0;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public double getPrecio() { return precio; }
    public void setPrecio(double precio) { this.precio = precio; }

    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }

    public int getUnidadesVendidas() { return unidadesVendidas; }
    public void setUnidadesVendidas(int unidadesVendidas) { this.unidadesVendidas = unidadesVendidas; }

    public void registrarVentaUnidad(int cantidad) {
        if (cantidad <= this.stock) {
            this.stock -= cantidad;
            this.unidadesVendidas += cantidad;
        }
    }

    /** Clonacion del objeto (copia independiente) usada para respaldos de la pila. */
    public Producto copiar() {
        Producto c = new Producto(codigo, nombre, categoria, precio, stock);
        c.setUnidadesVendidas(unidadesVendidas);
        return c;
    }

    /** Actualiza nombre, categoria, precio y stock tomando los valores de otro producto. */
    public void copiarDatosDe(Producto otro) {
        this.nombre = otro.nombre;
        this.categoria = otro.categoria;
        this.precio = otro.precio;
        this.stock = otro.stock;
    }

    public String toCSV() {
        return codigo + ";" + nombre + ";" + categoria + ";" + precio + ";" + stock + ";" + unidadesVendidas;
    }

    @Override
    public int compareTo(Producto otro) {
        return this.codigo.compareToIgnoreCase(otro.codigo);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s) - S/ %.2f | Stock: %d", codigo, nombre, categoria, precio, stock);
    }
}
