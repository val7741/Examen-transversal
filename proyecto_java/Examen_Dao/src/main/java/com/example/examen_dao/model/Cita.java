package com.example.examen_dao.model;

import java.time.LocalDateTime;

public class Cita {
    private int idCita;
    private String codigoCita;
    private int idClienta;
    private String nombreClienta;
    private int idServicio;
    private String nombreServicio;
    private int idEstado;
    private String nombreEstado;
    private LocalDateTime fechaHora;
    private double valorDecoracion;
    private double descuentoAplicado;
    private double valorTotal;
    private double abono;
    private double saldoPendiente;
    private String observaciones;

    public Cita() {
    }

    public int getIdCita() {
        return idCita;
    }

    public void setIdCita(int idCita) {
        this.idCita = idCita;
    }

    public String getCodigoCita() {
        return codigoCita;
    }

    public void setCodigoCita(String codigoCita) {
        this.codigoCita = codigoCita;
    }

    public int getIdClienta() {
        return idClienta;
    }

    public void setIdClienta(int idClienta) {
        this.idClienta = idClienta;
    }

    public String getNombreClienta() {
        return nombreClienta;
    }

    public void setNombreClienta(String nombreClienta) {
        this.nombreClienta = nombreClienta;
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

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public void setFechaHora(LocalDateTime fechaHora) {
        this.fechaHora = fechaHora;
    }

    public double getValorDecoracion() {
        return valorDecoracion;
    }

    public void setValorDecoracion(double valorDecoracion) {
        this.valorDecoracion = valorDecoracion;
    }

    public double getDescuentoAplicado() {
        return descuentoAplicado;
    }

    public void setDescuentoAplicado(double descuentoAplicado) {
        this.descuentoAplicado = descuentoAplicado;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public void setValorTotal(double valorTotal) {
        this.valorTotal = valorTotal;
    }

    public double getAbono() {
        return abono;
    }

    public void setAbono(double abono) {
        this.abono = abono;
    }

    public double getSaldoPendiente() {
        return saldoPendiente;
    }

    public void setSaldoPendiente(double saldoPendiente) {
        this.saldoPendiente = saldoPendiente;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }
}

