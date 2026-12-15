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

    // READ: lista todas las pistas
    public List<Pista> listar() throws SQLException {
        List<Pista> lista = new ArrayList<>();
        String sql = "SELECT * FROM pistas ORDER BY idPista";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new Pista(
                        rs.getInt("idPista"),
                        rs.getString("nombre"),
                        rs.getString("estado"),
                        rs.getString("tipo"),
                        rs.getDouble("precio")
                ));
            }
        }
        return lista;
    }

    // CREATE
    public void insertar(Pista p) throws SQLException {
        String sql = "INSERT INTO pistas (nombre, estado, tipo, precio) VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getEstado());
            ps.setString(3, p.getTipo());
            ps.setDouble(4, p.getPrecio());
            ps.executeUpdate();
        }
    }

    // UPDATE
    public void actualizar(Pista p) throws SQLException {
        String sql = "UPDATE pistas SET nombre = ?, estado = ?, tipo = ?, precio = ? WHERE idPista = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, p.getNombre());
            ps.setString(2, p.getEstado());
            ps.setString(3, p.getTipo());
            ps.setDouble(4, p.getPrecio());
            ps.setInt(5, p.getIdPista());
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
