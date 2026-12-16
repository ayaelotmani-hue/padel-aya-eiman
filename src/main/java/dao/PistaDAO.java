package dao;

import database.Conexion;
import model.Pista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Clase que hace las consultas a la tabla "pistas" (CRUD).
 */
public class PistaDAO {

    // READ: lista todas las pistas con el nombre y el precio de su tipo (JOIN)
    public List<Pista> listar() throws SQLException {
        List<Pista> lista = new ArrayList<>();
        String sql = "SELECT p.*, t.nombre AS tipo, t.precio "
                + "FROM pistas p JOIN tipos_pista t ON p.idTipo = t.idTipo "
                + "ORDER BY t.precio, p.nombre";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Pista p = new Pista(
                        rs.getInt("idPista"),
                        rs.getString("nombre"),
                        rs.getString("estado"),
                        rs.getInt("idTipo")
                );
                p.setTipo(rs.getString("tipo"));
                p.setPrecio(rs.getDouble("precio"));
                lista.add(p);
            }
        }
        return lista;
    }

    // CREATE: la pista solo guarda el idTipo, el precio está en tipos_pista
    public void insertar(Pista p) throws SQLException {
        String sql = "INSERT INTO pistas (nombre, estado, idTipo) VALUES (?, ?, ?)";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getEstado());
            ps.setInt(3, p.getIdTipo());
            ps.executeUpdate();
        }
    }

    // UPDATE
    public void actualizar(Pista p) throws SQLException {
        String sql = "UPDATE pistas SET nombre = ?, estado = ?, idTipo = ? WHERE idPista = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getEstado());
            ps.setInt(3, p.getIdTipo());
            ps.setInt(4, p.getIdPista());
            ps.executeUpdate();
        }
    }

    // Cambia solo el estado de una pista (DISPONIBLE o MANTENIMIENTO)
    public void cambiarEstado(int idPista, String estado) throws SQLException {
        String sql = "UPDATE pistas SET estado = ? WHERE idPista = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, estado);
            ps.setInt(2, idPista);
            ps.executeUpdate();
        }
    }

    // DELETE
    public void eliminar(int idPista) throws SQLException {
        String sql = "DELETE FROM pistas WHERE idPista = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPista);
            ps.executeUpdate();
        }
    }
}
