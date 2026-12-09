package es.escuelaarte.poblado.componente;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Taller {
    private final int id;
    private final String nombre;
    private final String descripcion;
    private final int monitorId;
    private final LocalDate fecha;
    private final String ubicacion;
    private final BigDecimal precio;
    private final int capacidad;
    private final int plazasDisponibles;

    public Taller(int id, String nombre, String descripcion, int monitorId, LocalDate fecha, String ubicacion, BigDecimal precio, int capacidad, int plazasDisponibles) {
        this.id = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.monitorId = monitorId;
        this.fecha = fecha;
        this.ubicacion = ubicacion;
        this.precio = precio;
        this.capacidad = capacidad;
        this.plazasDisponibles = plazasDisponibles;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public String getDescripcion() { return descripcion; }
    public int getMonitorId() { return monitorId; }
    public LocalDate getFecha() { return fecha; }
    public String getUbicacion() { return ubicacion; }
    public BigDecimal getPrecio() { return precio; }
    public int getCapacidad() { return capacidad; }
    public int getPlazasDisponibles() { return plazasDisponibles; }
    @Override public String toString() { return "id=" + id + ", " + "nombre=" + nombre + ", " + "descripcion=" + descripcion + ", " + "monitorId=" + monitorId + ", " + "fecha=" + fecha + ", " + "ubicacion=" + ubicacion + ", " + "precio=" + precio + ", " + "capacidad=" + capacidad + ", " + "plazasDisponibles=" + plazasDisponibles; }
}
