package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Mantenimiento {
    private int idMantenimiento;
    private String tipo;          // qué se hace: "Cambio de césped", "Luces"...
    private LocalDate fechaInicio;
    private LocalDate fechaFin;   // null mientras el mantenimiento no ha terminado
    private int idPista;

    // No es una columna: el nombre de la pista (lo sacamos con un JOIN)
    private String nombrePista;

    public Mantenimiento(int idMantenimiento, String tipo, LocalDate fechaInicio,
                         LocalDate fechaFin, int idPista) {
        this.idMantenimiento = idMantenimiento;
        this.tipo = tipo;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.idPista = idPista;
    }

    public int getIdMantenimiento() {
        return idMantenimiento;
    }

    public String getTipo() {
        return tipo;
    }

    public LocalDate getFechaInicio() {
        return fechaInicio;
    }

    public LocalDate getFechaFin() {
        return fechaFin;
    }

    public int getIdPista() {
        return idPista;
    }

    public String getNombrePista() {
        return nombrePista;
    }

    public void setNombrePista(String nombrePista) {
        this.nombrePista = nombrePista;
    }

    // Para la tabla: "15/12/2026"
    public String getInicioTexto() {
        return fechaInicio.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
    }

    // Para la tabla: la fecha de fin, o "En curso" si aún no ha terminado
    public String getFinTexto() {
        String texto = "En curso";
        if (fechaFin != null) {
            texto = fechaFin.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        }
        return texto;
    }
}
