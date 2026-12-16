package dao;

import database.Conexion;
import model.TipoPista;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Consultas a la tabla "tipos_pista".
 */
public class TipoPistaDAO {

    // READ: los 4 tipos, del más barato al más caro
    public List<TipoPista> listar() throws SQLException {
        String sql = "SELECT * FROM tipos_pista ORDER BY precio";
        List<TipoPista> lista = new ArrayList<>();

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(new TipoPista(
                        rs.getInt("idTipo"),
                        rs.getString("nombre"),
                        rs.getString("descripcion"),
                        rs.getInt("capacidad"),
                        rs.getDouble("precio")
                ));
            }
        }
        return lista;
    }

    // UPDATE: cambia el precio de un tipo (afecta a todas sus pistas)
    public void cambiarPrecio(int idTipo, double precio) throws SQLException {
        String sql = "UPDATE tipos_pista SET precio = ? WHERE idTipo = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDouble(1, precio);
            ps.setInt(2, idTipo);
            ps.executeUpdate();
        }
    }
}
