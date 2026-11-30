package modelo;

import java.io.Serializable;

/**
 * Representa un cliente frecuente de la tienda MASS.
 */
public class Cliente implements Serializable {
    private String dni;
    private String nombres;
    private String telefono;
    private double montoAcumulado;
    private int comprasRealizadas;

    public Cliente(String dni, String nombres, String telefono) {
        this.dni = dni.trim();
        this.nombres = nombres.trim();
        this.telefono = telefono.trim();
        this.montoAcumulado = 0.0;
        this.comprasRealizadas = 0;
    }

    public String getDni() { return dni; }
    public void setDni(String dni) { this.dni = dni; }

    public String getNombres() { return nombres; }
    public void setNombres(String nombres) { this.nombres = nombres; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public double getMontoAcumulado() { return montoAcumulado; }
    public void setMontoAcumulado(double montoAcumulado) { this.montoAcumulado = montoAcumulado; }

    public int getComprasRealizadas() { return comprasRealizadas; }
    public void setComprasRealizadas(int comprasRealizadas) { this.comprasRealizadas = comprasRealizadas; }

    public void acumularCompra(double monto) {
        this.montoAcumulado += monto;
        this.comprasRealizadas++;
    }

    public String toCSV() {
        return dni + ";" + nombres + ";" + telefono + ";" + montoAcumulado + ";" + comprasRealizadas;
    }

    @Override
    public String toString() {
        return String.format("DNI: %s | %s | Tel: %s | Acumulado: S/ %.2f (%d compras)",
                dni, nombres, telefono, montoAcumulado, comprasRealizadas);
    }
}
