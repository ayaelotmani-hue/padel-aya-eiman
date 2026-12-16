package model;

/**
 * Un tipo de pista (Individual, Exterior, Panorámica, Premium).
 * El precio está AQUÍ y no en cada pista: si cambia, se cambia en un solo sitio.
 */
public class TipoPista {
    private int idTipo;
    private String nombre;
    private String descripcion;
    private int capacidad;
    private double precio;

    public TipoPista(int idTipo, String nombre, String descripcion, int capacidad, double precio) {
        this.idTipo = idTipo;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.capacidad = capacidad;
        this.precio = precio;
    }

    public int getIdTipo() {
        return idTipo;
    }

    public String getNombre() {
        return nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    // Lo que se ve en los desplegables (ComboBox)
    @Override
    public String toString() {
        return nombre;
    }
}
