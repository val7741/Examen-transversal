package com.example.examen_dao.model;

public class Clienta {
    private int idClienta;
    private String codigoClienta;
    private String nombreCompleto;
    private String telefono;
    private String correo;

    public Clienta() {
    }

    public int getIdClienta() {
        return idClienta;
    }

    public void setIdClienta(int idClienta) {
        this.idClienta = idClienta;
    }

    public String getCodigoClienta() {
        return codigoClienta;
    }

    public void setCodigoClienta(String codigoClienta) {
        this.codigoClienta = codigoClienta;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getCorreo() {
        return correo;
    }

    public void setCorreo(String correo) {
        this.correo = correo;
    }
}
