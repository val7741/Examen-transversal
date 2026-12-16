package com.example.examen_dao.model;

public class EstadoCita {

    private int idEstado;
    private String nombreEstado;
    private int ordenFlujo;

    public EstadoCita() {
    }

    public EstadoCita(int idEstado, String nombreEstado, int ordenFlujo) {
        this.idEstado = idEstado;
        this.nombreEstado = nombreEstado;
        this.ordenFlujo = ordenFlujo;
    }

    public EstadoCita(String nombreEstado, int ordenFlujo) {
        this.nombreEstado = nombreEstado;
        this.ordenFlujo = ordenFlujo;
    }

    public int getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(int idEstado) {
        this.idEstado = idEstado;
    }

    public String getNombreEstado() {
        return nombreEstado;
    }

    public void setNombreEstado(String nombreEstado) {
        this.nombreEstado = nombreEstado;
    }

    public int getOrdenFlujo() {
        return ordenFlujo;
    }

    public void setOrdenFlujo(int ordenFlujo) {
        this.ordenFlujo = ordenFlujo;
    }

    @Override
    public String toString() {
        return nombreEstado;
    }
}

