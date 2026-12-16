package com.example.examen_dao.dao;

import com.example.examen_dao.model.Clienta;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientaDAO {

    public boolean insertar(Clienta clienta) throws SQLException {
        String sql = "INSERT INTO CLIENTA (codigo_clienta, nombre_completo, telefono, correo) VALUES (?, ?, ?, ?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clienta.getCodigoClienta());
            ps.setString(2, clienta.getNombreCompleto());
            ps.setString(3, clienta.getTelefono());
            ps.setString(4, clienta.getCorreo());
            return ps.executeUpdate() > 0;
        }
    }

    public List<Clienta> listarTodas() throws SQLException {
        String sql = "SELECT id_clienta, codigo_clienta, nombre_completo, telefono, correo FROM CLIENTA ORDER BY nombre_completo";
        List<Clienta> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Clienta c = new Clienta();
                c.setIdClienta(rs.getInt("id_clienta"));
                c.setCodigoClienta(rs.getString("codigo_clienta"));
                c.setNombreCompleto(rs.getString("nombre_completo"));
                c.setTelefono(rs.getString("telefono"));
                c.setCorreo(rs.getString("correo"));
                lista.add(c);
            }
        }
        return lista;
    }

    public Clienta buscarPorId(int idClienta) throws SQLException {
        String sql = "SELECT id_clienta, codigo_clienta, nombre_completo, telefono, correo FROM CLIENTA WHERE id_clienta = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idClienta);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Clienta c = new Clienta();
                    c.setIdClienta(rs.getInt("id_clienta"));
                    c.setCodigoClienta(rs.getString("codigo_clienta"));
                    c.setNombreCompleto(rs.getString("nombre_completo"));
                    c.setTelefono(rs.getString("telefono"));
                    c.setCorreo(rs.getString("correo"));
                    return c;
                }
            }
        }
        return null;
    }

    public boolean actualizar(Clienta clienta) throws SQLException {
        String sql = "UPDATE CLIENTA SET codigo_clienta = ?, nombre_completo = ?, telefono = ?, correo = ? WHERE id_clienta = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, clienta.getCodigoClienta());
            ps.setString(2, clienta.getNombreCompleto());
            ps.setString(3, clienta.getTelefono());
            ps.setString(4, clienta.getCorreo());
            ps.setInt(5, clienta.getIdClienta());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(int idClienta) throws SQLException {
        String sql = "DELETE FROM CLIENTA WHERE id_clienta = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idClienta);
            return ps.executeUpdate() > 0;
        }
    }
}

