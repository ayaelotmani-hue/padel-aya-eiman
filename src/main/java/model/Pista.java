package model;

public class Pista {
    private int idPista;
    private String nombre;
    private String estado; // "DISPONIBLE" o "MANTENIMIENTO"
    private int idTipo;    // clave foránea a la tabla tipos_pista

    // No son columnas de "pistas": las rellenamos con un JOIN a tipos_pista
    // para poder enseñarlas en la tabla del administrador
    private String tipo;
    private double precio;

    public Pista(int idPista, String nombre, String estado, int idTipo) {
        this.idPista = idPista;
        this.nombre = nombre;
        this.estado = estado;
        this.idTipo = idTipo;
    }

    public int getIdPista() {
        return idPista;
    }

    public void setIdPista(int idPista) {
        this.idPista = idPista;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public int getIdTipo() {
        return idTipo;
    }

    public void setIdTipo(int idTipo) {
        this.idTipo = idTipo;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public double getPrecio() {
        return precio;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }

    // Lo que se ve en los desplegables (ComboBox) de pistas
    @Override
    public String toString() {
        return nombre + " (" + tipo + ")";
    }
}
