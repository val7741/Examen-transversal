package com.example.examen_dao.dao;

import com.example.examen_dao.model.EstadoCita;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EstadoCitaDAO {

    public List<EstadoCita> listarOrdenados() throws SQLException {
        String sql = "SELECT id_estado, nombre_estado, orden_flujo FROM ESTADO_CITA ORDER BY orden_flujo";
        List<EstadoCita> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                EstadoCita ec = new EstadoCita();
                ec.setIdEstado(rs.getInt("id_estado"));
                ec.setNombreEstado(rs.getString("nombre_estado"));
                ec.setOrdenFlujo(rs.getInt("orden_flujo"));
                lista.add(ec);
            }
        }
        return lista;
    }

    public EstadoCita buscarPorId(int idEstado) throws SQLException {
        String sql = "SELECT id_estado, nombre_estado, orden_flujo FROM ESTADO_CITA WHERE id_estado = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idEstado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    EstadoCita ec = new EstadoCita();
                    ec.setIdEstado(rs.getInt("id_estado"));
                    ec.setNombreEstado(rs.getString("nombre_estado"));
                    ec.setOrdenFlujo(rs.getInt("orden_flujo"));
                    return ec;
                }
            }
        }
        return null;
    }

    public EstadoCita buscarPorNombre(String nombreEstado) throws SQLException {
        String sql = "SELECT id_estado, nombre_estado, orden_flujo FROM ESTADO_CITA WHERE UPPER(nombre_estado) = UPPER(?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombreEstado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    EstadoCita ec = new EstadoCita();
                    ec.setIdEstado(rs.getInt("id_estado"));
                    ec.setNombreEstado(rs.getString("nombre_estado"));
                    ec.setOrdenFlujo(rs.getInt("orden_flujo"));
                    return ec;
                }
            }
        }
        return null;
    }
}
