package com.example.examen_dao.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Entrega la conexion a Oracle para que las clases DAO puedan consultar o guardar datos del proyecto
public class ConexionBD {

    // Usa localhost, puerto 1522 y SID xe tal como aparece en la configuracion de la base de datos
    private static final String URL = "jdbc:oracle:thin:@localhost:1522:xe";
    // Esquema de usuario de Oracle donde estan creadas las tablas de la agenda
    private static final String USUARIO = "Vale_DB";
    // Contraseña del usuario Vale_DB en Oracle
    private static final String CLAVE = "123456";

    // Abre y devuelve una conexion activa cada vez que un DAO necesite hablar con la base de datos
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }
    public static Connection getConnection() throws SQLException {
        return obtenerConexion();
    }

}
