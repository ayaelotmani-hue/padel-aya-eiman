package model;

public class Pista {
    private int idPista;
    private String nombre;
    private String estado; // "DISPONIBLE" o "MANTENIMIENTO"
    private String tipo;
    private double precio;

    public Pista() {
    }

    public Pista(int idPista, String nombre, String estado, String tipo, double precio) {
        this.idPista = idPista;
        this.nombre = nombre;
        this.estado = estado;
        this.tipo = tipo;
        this.precio = precio;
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
}
