package com.example.examen_dao.dao;

import com.example.examen_dao.model.Cita;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class CitaDAO {

    public boolean existeCitaEnHorario(LocalDateTime fechaHora) throws SQLException {
        String sql = "SELECT COUNT(*) FROM CITA WHERE fecha_hora = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTimestamp(1, Timestamp.valueOf(fechaHora));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean insertar(Cita cita) throws SQLException {
        String sql = "INSERT INTO CITA (" +
                "codigo_cita, id_clienta, id_servicio, id_estado, fecha_hora, " +
                "valor_decoracion, descuento_aplicado, valor_total, abono, observaciones" +
                ") VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cita.getCodigoCita());
            ps.setInt(2, cita.getIdClienta());
            ps.setInt(3, cita.getIdServicio());
            ps.setInt(4, cita.getIdEstado());
            ps.setTimestamp(5, Timestamp.valueOf(cita.getFechaHora()));
            ps.setDouble(6, cita.getValorDecoracion());
            ps.setDouble(7, cita.getDescuentoAplicado());
            ps.setDouble(8, cita.getValorTotal());
            ps.setDouble(9, cita.getAbono());
            ps.setString(10, cita.getObservaciones());

            return ps.executeUpdate() > 0;
        }
    }

    public List<Cita> listarTodas() throws SQLException {
        String sql = "SELECT c.id_cita, c.codigo_cita, c.id_clienta, c.id_servicio, c.id_estado, " +
                "c.fecha_hora, c.valor_decoracion, c.descuento_aplicado, c.valor_total, " +
                "c.abono, c.saldo_pendiente, c.pagado_total, c.observaciones, " +
                "cl.nombre_completo, ts.nombre_servicio, ec.nombre_estado " +
                "FROM CITA c " +
                "JOIN CLIENTA cl ON c.id_clienta = cl.id_clienta " +
                "JOIN TIPO_SERVICIO ts ON c.id_servicio = ts.id_servicio " +
                "JOIN ESTADO_CITA ec ON c.id_estado = ec.id_estado " +
                "ORDER BY c.fecha_hora DESC";

        List<Cita> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Cita c = new Cita();
                c.setIdCita(rs.getInt("id_cita"));
                c.setCodigoCita(rs.getString("codigo_cita"));
                c.setIdClienta(rs.getInt("id_clienta"));
                c.setIdServicio(rs.getInt("id_servicio"));
                c.setIdEstado(rs.getInt("id_estado"));

                Timestamp tsFecha = rs.getTimestamp("fecha_hora");
                if (tsFecha != null) {
                    c.setFechaHora(tsFecha.toLocalDateTime());
                }

                c.setValorDecoracion(rs.getDouble("valor_decoracion"));
                c.setDescuentoAplicado(rs.getDouble("descuento_aplicado"));
                c.setValorTotal(rs.getDouble("valor_total"));
                c.setAbono(rs.getDouble("abono"));
                c.setSaldoPendiente(rs.getDouble("saldo_pendiente"));
                c.setPagadoTotal(rs.getString("pagado_total"));
                c.setObservaciones(rs.getString("observaciones"));

                c.setNombreClienta(rs.getString("nombre_completo"));
                c.setNombreServicio(rs.getString("nombre_servicio"));
                c.setNombreEstado(rs.getString("nombre_estado"));

                lista.add(c);
            }
        }
        return lista;
    }

    public boolean actualizar(Cita cita) throws SQLException {
        String sql = "UPDATE CITA SET " +
                "id_clienta = ?, id_servicio = ?, id_estado = ?, fecha_hora = ?, " +
                "valor_decoracion = ?, descuento_aplicado = ?, valor_total = ?, " +
                "abono = ?, observaciones = ? " +
                "WHERE id_cita = ?";

        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, cita.getIdClienta());
            ps.setInt(2, cita.getIdServicio());
            ps.setInt(3, cita.getIdEstado());
            ps.setTimestamp(4, Timestamp.valueOf(cita.getFechaHora()));
            ps.setDouble(5, cita.getValorDecoracion());
            ps.setDouble(6, cita.getDescuentoAplicado());
            ps.setDouble(7, cita.getValorTotal());
            ps.setDouble(8, cita.getAbono());
            ps.setString(9, cita.getObservaciones());
            ps.setInt(10, cita.getIdCita());

            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int idCita) throws SQLException {
        String sql = "DELETE FROM CITA WHERE id_cita = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            return ps.executeUpdate() > 0;
        }
    }
}
