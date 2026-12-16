package com.example.examen_dao.dao;

import com.example.examen_dao.model.Cita;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class CitaDAO {

    public List<Cita> listarTodas() throws SQLException {
        List<Cita> lista = new ArrayList<>();
        String sql = """
            SELECT c.ID_CITA, c.CODIGO_CITA, c.ID_CLIENTA, cl.NOMBRE_COMPLETO AS NOMBRE_CLIENTA,
                   c.ID_SERVICIO, ts.NOMBRE_SERVICIO, c.ID_ESTADO, ec.NOMBRE_ESTADO,
                   c.FECHA_HORA, c.VALOR_DECORACION, c.DESCUENTO_APLICADO,
                   c.VALOR_TOTAL, c.ABONO, c.SALDO_PENDIENTE, c.OBSERVACIONES
            FROM CITA c
            JOIN CLIENTA cl ON c.ID_CLIENTA = cl.ID_CLIENTA
            JOIN TIPO_SERVICIO ts ON c.ID_SERVICIO = ts.ID_SERVICIO
            JOIN ESTADO_CITA ec ON c.ID_ESTADO = ec.ID_ESTADO
            ORDER BY c.FECHA_HORA DESC
            """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cita cita = new Cita();
                cita.setIdCita(rs.getInt("ID_CITA"));
                cita.setCodigoCita(rs.getString("CODIGO_CITA"));
                cita.setIdClienta(rs.getInt("ID_CLIENTA"));
                cita.setNombreClienta(rs.getString("NOMBRE_CLIENTA"));
                cita.setIdServicio(rs.getInt("ID_SERVICIO"));
                cita.setNombreServicio(rs.getString("NOMBRE_SERVICIO"));
                cita.setIdEstado(rs.getInt("ID_ESTADO"));
                cita.setNombreEstado(rs.getString("NOMBRE_ESTADO"));
                Timestamp ts = rs.getTimestamp("FECHA_HORA");
                if (ts != null) {
                    cita.setFechaHora(ts.toLocalDateTime());
                }
                cita.setValorDecoracion(rs.getDouble("VALOR_DECORACION"));
                cita.setDescuentoAplicado(rs.getDouble("DESCUENTO_APLICADO"));
                cita.setValorTotal(rs.getDouble("VALOR_TOTAL"));
                cita.setAbono(rs.getDouble("ABONO"));
                cita.setSaldoPendiente(rs.getDouble("SALDO_PENDIENTE"));
                cita.setObservaciones(rs.getString("OBSERVACIONES"));
                lista.add(cita);
            }
        }
        return lista;
    }

    public List<String> obtenerHorasOcupadasPorFecha(LocalDate fecha) throws SQLException {
        List<String> horas = new ArrayList<>();
        String sql = "SELECT TO_CHAR(FECHA_HORA, 'HH24:MI') AS HORA FROM CITA WHERE TRUNC(FECHA_HORA) = ? AND ID_ESTADO <> 3";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    horas.add(rs.getString("HORA"));
                }
            }
        }
        return horas;
    }

    public boolean insertar(Cita c) throws SQLException {
        String sql = """
            INSERT INTO CITA (CODIGO_CITA, ID_CLIENTA, ID_SERVICIO, ID_ESTADO, FECHA_HORA,
                              VALOR_DECORACION, DESCUENTO_APLICADO, VALOR_TOTAL, ABONO, SALDO_PENDIENTE, OBSERVACIONES)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getCodigoCita());
            ps.setInt(2, c.getIdClienta());
            ps.setInt(3, c.getIdServicio());
            ps.setInt(4, c.getIdEstado());
            ps.setTimestamp(5, Timestamp.valueOf(c.getFechaHora()));
            ps.setDouble(6, c.getValorDecoracion());
            ps.setDouble(7, c.getDescuentoAplicado());
            ps.setDouble(8, c.getValorTotal());
            ps.setDouble(9, c.getAbono());
            ps.setDouble(10, c.getSaldoPendiente());
            ps.setString(11, c.getObservaciones());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizar(Cita c) throws SQLException {
        String sql = """
            UPDATE CITA SET ID_CLIENTA = ?, ID_SERVICIO = ?, ID_ESTADO = ?, FECHA_HORA = ?,
                            VALOR_DECORACION = ?, DESCUENTO_APLICADO = ?, VALOR_TOTAL = ?,
                            ABONO = ?, SALDO_PENDIENTE = ?, OBSERVACIONES = ?
            WHERE ID_CITA = ?
            """;
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, c.getIdClienta());
            ps.setInt(2, c.getIdServicio());
            ps.setInt(3, c.getIdEstado());
            ps.setTimestamp(4, Timestamp.valueOf(c.getFechaHora()));
            ps.setDouble(5, c.getValorDecoracion());
            ps.setDouble(6, c.getDescuentoAplicado());
            ps.setDouble(7, c.getValorTotal());
            ps.setDouble(8, c.getAbono());
            ps.setDouble(9, c.getSaldoPendiente());
            ps.setString(10, c.getObservaciones());
            ps.setInt(11, c.getIdCita());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int idCita) throws SQLException {
        String sql = "DELETE FROM CITA WHERE ID_CITA = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            return ps.executeUpdate() > 0;
        }
    }
}
