package dao;

import database.Conexion;
import model.Mantenimiento;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Consultas a la tabla "mantenimientos".
 */
public class MantenimientoDAO {

    // READ: todos los mantenimientos con el nombre de la pista (JOIN)
    public List<Mantenimiento> listar() throws SQLException {
        String sql = "SELECT m.*, p.nombre AS nombrePista "
                + "FROM mantenimientos m JOIN pistas p ON m.idPista = p.idPista "
                + "ORDER BY m.fechaInicio DESC";
        List<Mantenimiento> lista = new ArrayList<>();

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // fechaFin puede ser NULL en la base de datos
                Date fin = rs.getDate("fechaFin");
                LocalDate fechaFin = null;
                if (fin != null) {
                    fechaFin = fin.toLocalDate();
                }

                Mantenimiento m = new Mantenimiento(
                        rs.getInt("idMantenimiento"),
                        rs.getString("tipo"),
                        rs.getDate("fechaInicio").toLocalDate(),
                        fechaFin,
                        rs.getInt("idPista")
                );
                m.setNombrePista(rs.getString("nombrePista"));
                lista.add(m);
            }
        }
        return lista;
    }

    // CREATE: empieza un mantenimiento (sin fecha de fin)
    public void insertar(Mantenimiento m) throws SQLException {
        String sql = "INSERT INTO mantenimientos (tipo, fechaInicio, idPista) VALUES (?, ?, ?)";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, m.getTipo());
            ps.setDate(2, Date.valueOf(m.getFechaInicio()));
            ps.setInt(3, m.getIdPista());
            ps.executeUpdate();
        }
    }

    // UPDATE: termina un mantenimiento (le pone fecha de fin)
    public void finalizar(int idMantenimiento, LocalDate fechaFin) throws SQLException {
        String sql = "UPDATE mantenimientos SET fechaFin = ? WHERE idMantenimiento = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(fechaFin));
            ps.setInt(2, idMantenimiento);
            ps.executeUpdate();
        }
    }
}
