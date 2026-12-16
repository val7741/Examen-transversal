package com.example.examen_dao.dao;

import com.example.examen_dao.model.Clienta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClientaDAO {

    public List<Clienta> listarTodas() throws SQLException {
        List<Clienta> lista = new ArrayList<>();
        String sql = "SELECT ID_CLIENTA, CODIGO_CLIENTA, NOMBRE_COMPLETO, TELEFONO, CORREO FROM CLIENTA ORDER BY NOMBRE_COMPLETO";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Clienta c = new Clienta();
                c.setIdClienta(rs.getInt("ID_CLIENTA"));
                c.setCodigoClienta(rs.getString("CODIGO_CLIENTA"));
                c.setNombreCompleto(rs.getString("NOMBRE_COMPLETO"));
                c.setTelefono(rs.getString("TELEFONO"));
                c.setCorreo(rs.getString("CORREO"));
                lista.add(c);
            }
        }
        return lista;
    }

    public boolean insertar(Clienta c) throws SQLException {
        String sql = "INSERT INTO CLIENTA (CODIGO_CLIENTA, NOMBRE_COMPLETO, TELEFONO, CORREO) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getCodigoClienta());
            ps.setString(2, c.getNombreCompleto());
            ps.setString(3, c.getTelefono());
            ps.setString(4, c.getCorreo());
            return ps.executeUpdate() > 0;
        }
    }
}