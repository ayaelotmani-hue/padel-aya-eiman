package dao;

import database.Conexion;
import model.Reserva;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Consultas a la tabla "reservas".
 */
public class ReservaDAO {

    // Busca una pista LIBRE de un tipo, un día y una hora.
    // Devuelve su idPista, o 0 si no queda ninguna libre.
    public int buscarPistaLibre(String tipo, LocalDate fecha, LocalTime hora) throws SQLException {
        String sql = "SELECT idPista FROM pistas "
                + "WHERE tipo = ? AND estado = 'DISPONIBLE' "
                + "AND idPista NOT IN ("
                + "    SELECT idPista FROM reservas WHERE fecha = ? AND horaInicio = ?"
                + ") "
                + "LIMIT 1";
        int idPista = 0;

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, tipo);
            ps.setDate(2, Date.valueOf(fecha));
            ps.setTime(3, Time.valueOf(hora));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    idPista = rs.getInt("idPista");
                }
            }
        }
        return idPista;
    }

    // CREATE
    public void insertar(Reserva r) throws SQLException {
        String sql = "INSERT INTO reservas (fecha, horaInicio, horaFin, idUsuario, idPista) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setDate(1, Date.valueOf(r.getFecha()));
            ps.setTime(2, Time.valueOf(r.getHoraInicio()));
            ps.setTime(3, Time.valueOf(r.getHoraFin()));
            ps.setInt(4, r.getIdUsuario());
            ps.setInt(5, r.getIdPista());
            ps.executeUpdate();
        }
    }

    // READ: las reservas de un usuario, con el nombre de la pista (JOIN)
    public List<Reserva> listarPorUsuario(int idUsuario) throws SQLException {
        String sql = "SELECT r.*, p.nombre AS nombrePista "
                + "FROM reservas r JOIN pistas p ON r.idPista = p.idPista "
                + "WHERE r.idUsuario = ? "
                + "ORDER BY r.fecha, r.horaInicio";
        List<Reserva> lista = new ArrayList<>();

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(crearReserva(rs));
                }
            }
        }
        return lista;
    }

    // READ: todas las reservas (para el administrador)
    public List<Reserva> listarTodas() throws SQLException {
        String sql = "SELECT r.*, p.nombre AS nombrePista "
                + "FROM reservas r JOIN pistas p ON r.idPista = p.idPista "
                + "ORDER BY r.fecha, r.horaInicio";
        List<Reserva> lista = new ArrayList<>();

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(crearReserva(rs));
            }
        }
        return lista;
    }

    // DELETE
    public void eliminar(int idReserva) throws SQLException {
        String sql = "DELETE FROM reservas WHERE idReserva = ?";

        try (Connection con = Conexion.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idReserva);
            ps.executeUpdate();
        }
    }

    // Convierte una fila del ResultSet en un objeto Reserva
    private Reserva crearReserva(ResultSet rs) throws SQLException {
        Reserva r = new Reserva(
                rs.getInt("idReserva"),
                rs.getDate("fecha").toLocalDate(),
                rs.getTime("horaInicio").toLocalTime(),
                rs.getTime("horaFin").toLocalTime(),
                rs.getInt("idUsuario"),
                rs.getInt("idPista")
        );
        r.setNombrePista(rs.getString("nombrePista"));
        return r;
    }
}
