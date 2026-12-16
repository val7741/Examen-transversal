package com.example.examen_dao.dao;

import com.example.examen_dao.model.TipoServicio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TipoServicioDAO {

    public List<TipoServicio> listarTodos() throws SQLException {
        String sql = "SELECT id_servicio, nombre_servicio, precio_base, duracion_min FROM TIPO_SERVICIO ORDER BY id_servicio";
        List<TipoServicio> lista = new ArrayList<>();
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TipoServicio ts = new TipoServicio();
                ts.setIdServicio(rs.getInt("id_servicio"));
                ts.setNombreServicio(rs.getString("nombre_servicio"));
                ts.setPrecioBase(rs.getDouble("precio_base"));
                ts.setDuracionMin(rs.getInt("duracion_min"));
                lista.add(ts);
            }
        }
        return lista;
    }

    public TipoServicio buscarPorId(int idServicio) throws SQLException {
        String sql = "SELECT id_servicio, nombre_servicio, precio_base, duracion_min FROM TIPO_SERVICIO WHERE id_servicio = ?";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idServicio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TipoServicio ts = new TipoServicio();
                    ts.setIdServicio(rs.getInt("id_servicio"));
                    ts.setNombreServicio(rs.getString("nombre_servicio"));
                    ts.setPrecioBase(rs.getDouble("precio_base"));
                    ts.setDuracionMin(rs.getInt("duracion_min"));
                    return ts;
                }
            }
        }
        return null;
    }

    public TipoServicio buscarPorNombre(String nombreServicio) throws SQLException {
        String sql = "SELECT id_servicio, nombre_servicio, precio_base, duracion_min FROM TIPO_SERVICIO WHERE UPPER(nombre_servicio) = UPPER(?)";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombreServicio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    TipoServicio ts = new TipoServicio();
                    ts.setIdServicio(rs.getInt("id_servicio"));
                    ts.setNombreServicio(rs.getString("nombre_servicio"));
                    ts.setPrecioBase(rs.getDouble("precio_base"));
                    ts.setDuracionMin(rs.getInt("duracion_min"));
                    return ts;
                }
            }
        }
        return null;
    }
}
