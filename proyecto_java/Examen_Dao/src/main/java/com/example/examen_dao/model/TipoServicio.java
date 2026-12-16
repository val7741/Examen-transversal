package com.example.examen_dao.model;

public class TipoServicio {

    private int idServicio;
    private String nombreServicio;
    private double precioBase;
    private int duracionMin;

    public TipoServicio() {
    }

    public TipoServicio(int idServicio, String nombreServicio, double precioBase, int duracionMin) {
        this.idServicio = idServicio;
        this.nombreServicio = nombreServicio;
        this.precioBase = precioBase;
        this.duracionMin = duracionMin;
    }

    public TipoServicio(String nombreServicio, double precioBase, int duracionMin) {
        this.nombreServicio = nombreServicio;
        this.precioBase = precioBase;
        this.duracionMin = duracionMin;
    }

    public int getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(int idServicio) {
        this.idServicio = idServicio;
    }

    public String getNombreServicio() {
        return nombreServicio;
    }

    public void setNombreServicio(String nombreServicio) {
        this.nombreServicio = nombreServicio;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setPrecioBase(double precioBase) {
        this.precioBase = precioBase;
    }

    public int getDuracionMin() {
        return duracionMin;
    }

    public void setDuracionMin(int duracionMin) {
        this.duracionMin = duracionMin;
    }

    @Override
    public String toString() {
        return nombreServicio + " - $" + (int) precioBase + " (" + duracionMin + " min)";
    }
}

