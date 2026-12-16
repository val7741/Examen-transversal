package com.example.examen_dao.dao;

import com.example.examen_dao.model.EstadoCita;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EstadoCitaDAO {

    public List<EstadoCita> listarTodos() throws SQLException {
        List<EstadoCita> lista = new ArrayList<>();
        String sql = "SELECT ID_ESTADO, NOMBRE_ESTADO FROM ESTADO_CITA ORDER BY ID_ESTADO";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                EstadoCita ec = new EstadoCita();
                ec.setIdEstado(rs.getInt("ID_ESTADO"));
                ec.setNombreEstado(rs.getString("NOMBRE_ESTADO"));
                lista.add(ec);
            }
        }
        return lista;
    }
}