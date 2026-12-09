package es.escuelaarte.poblado.jdbc;

import java.math.BigDecimal;

public class DetalleInscripcion {
    private final int id;
    private final String nombre;
    private final String apellidos;
    private final BigDecimal importe;
    private final String referencia;

    public DetalleInscripcion(int id, String nombre, String apellidos, BigDecimal importe, String referencia) {
        this.id = id;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.importe = importe;
        this.referencia = referencia;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getApellidos() { return apellidos; }
    public BigDecimal getImporte() { return importe; }
    public String getReferencia() { return referencia; }
    @Override public String toString() { return "id=" + id + ", nombre=" + nombre + ", apellidos=" + apellidos + ", importe=" + importe + ", referencia=" + referencia; }
}
