package modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Registro de venta ejecutada en la tienda MASS (soporta atencion prioritaria).
 */
public class RegistroVenta implements Comparable<RegistroVenta>, Serializable {
    private String codigoVenta;
    private Cliente cliente;
    private String resumenProductos;
    private double importeTotal;
    private int prioridad; // 1 = Atencion Preferencial / Mayor Monto, 2 = Regular
    private String estadoAtencion; // PENDIENTE, ATENDIDO
    private String fechaRegistro;
    private String caja; // caja asignada por la Lista Circular de turnos

    public RegistroVenta(String codigoVenta, Cliente cliente, String resumenProductos, double importeTotal, int prioridad) {
        this.codigoVenta = codigoVenta;
        this.cliente = cliente;
        this.resumenProductos = resumenProductos;
        this.importeTotal = importeTotal;
        this.prioridad = prioridad;
        this.estadoAtencion = "PENDIENTE";
        this.fechaRegistro = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    public String getCodigoVenta() { return codigoVenta; }
    public Cliente getCliente() { return cliente; }
    public String getResumenProductos() { return resumenProductos; }
    public double getImporteTotal() { return importeTotal; }
    public int getPrioridad() { return prioridad; }
    public String getEstadoAtencion() { return estadoAtencion; }
    public void setEstadoAtencion(String estadoAtencion) { this.estadoAtencion = estadoAtencion; }
    public String getFechaRegistro() { return fechaRegistro; }
    public String getCaja() { return caja; }
    public void setCaja(String caja) { this.caja = caja; }

    public String getDescripcionPrioridad() {
        return (prioridad == 1) ? "PREFERENCIAL" : "REGULAR";
    }

    @Override
    public int compareTo(RegistroVenta otra) {
        return Integer.compare(this.prioridad, otra.prioridad);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Cliente: %s | Total: S/ %.2f | %s (%s)",
                codigoVenta, getDescripcionPrioridad(), cliente.getNombres(), importeTotal, estadoAtencion, fechaRegistro);
    }
}
