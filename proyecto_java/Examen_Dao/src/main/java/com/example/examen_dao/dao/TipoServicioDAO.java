package com.example.examen_dao.dao;

import com.example.examen_dao.model.TipoServicio;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TipoServicioDAO {

    public List<TipoServicio> listarTodos() throws SQLException {
        List<TipoServicio> lista = new ArrayList<>();
        String sql = "SELECT ID_SERVICIO, NOMBRE_SERVICIO, PRECIO_BASE FROM TIPO_SERVICIO ORDER BY NOMBRE_SERVICIO";
        try (Connection conn = ConexionBD.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                TipoServicio ts = new TipoServicio();
                ts.setIdServicio(rs.getInt("ID_SERVICIO"));
                ts.setNombreServicio(rs.getString("NOMBRE_SERVICIO"));
                ts.setPrecioBase(rs.getDouble("PRECIO_BASE"));
                lista.add(ts);
            }
        }
        return lista;
    }
}
