package com.example.examen_dao.model;


public class Clienta {

    // informacion de clienta

    private int idClienta;

    // esto es el codigo que identifica a la clienta, es como la que lo muestra en pantalla
    private String codigoClienta;

    private String nombreCompleto;

    private String telefono;

    private String correo;

    // es un costructor vacio, se va a llenar con la base de datos
    public Clienta() {
    }

    // basicamente es rellenar los datos, con la informacion que deberia ir alli de forma temporal,
    // proximamente ahi va a ir la informacion real de la clienta que se guardara en la base de datos
    public Clienta(int idClienta, String codigoClienta, String nombreCompleto, String telefono, String correo) {
        this.idClienta = idClienta;
        this.codigoClienta = codigoClienta;
        this.nombreCompleto = nombreCompleto;
        this.telefono = telefono;
        this.correo = correo;
    }

    //  es cuando tú pides dato que ya está guardado, sirve para mostrarlo en pantalla
    public int getIdClienta() {
        return idClienta;
    }

    // es para guardas un dato dentro del objeto, lo que se escribe en el fomulario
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

    // hace que en la agenda vea el nombre de la clienta en vez de el "codigo"
    @Override
    public String toString() {
        return nombreCompleto;
    }
}
