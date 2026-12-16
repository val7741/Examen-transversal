package com.example.examen_dao.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionBD {
    private static final String URL = "jdbc:oracle:thin:@localhost:1521/XE";
    private static final String USER = "TU_USUARIO_ORACLE";
    private static final String PASS = "TU_PASSWORD_ORACLE";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
