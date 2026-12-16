package com.example.examen_dao.model;

import java.time.LocalDateTime;

public class Cita {

    private int idCita;
    private String codigoCita;
    private int idClienta;
    private int idServicio;
    private int idEstado;
    private LocalDateTime fechaHora;
    private double valorDecoracion;
    private double descuentoAplicado;
    private double valorTotal;
    private double abono;
    private double saldoPendiente;
    private String pagadoTotal;
    private String observaciones;

    // Campos opcionales útiles para mostrar nombres en tablas o vistas sin extra SQL
    private String nombreClienta;
    private String nombreServicio;
    private String nombreEstado;

    public Cita() {
    }

    public Cita(int idCita, String codigoCita, int idClienta, int idServicio, int idEstado,
                LocalDateTime fechaHora, double valorDecoracion, double descuentoAplicado,
                double valorTotal, double abono, double saldoPendiente, String pagadoTotal,
                String observaciones) {
        this.idCita = idCita;
        this.codigoCita = codigoCita;
        this.idClienta = idClienta;
        this.idServicio = idServicio;
        this.idEstado = idEstado;
        this.fechaHora = fechaHora;
        this.valorDecoracion = valorDecoracion;
        this.descuentoAplicado = descuentoAplicado;
        this.valorTotal = valorTotal;
        this.abono = abono;
        this.saldoPendiente = saldoPendiente;
        this.pagadoTotal = pagadoTotal;
        this.observaciones = observaciones;
    }

    public void calcularMontos(double precioBaseServicio) {
        double decoracionSegura = Math.max(0.0, this.valorDecoracion);
        double descuentoSeguro = Math.max(0.0, this.descuentoAplicado);
        double subtotal = precioBaseServicio + decoracionSegura;

        if (descuentoSeguro > subtotal) {
            descuentoSeguro = subtotal;
        }

        this.valorDecoracion = decoracionSegura;
        this.descuentoAplicado = descuentoSeguro;
        this.valorTotal = subtotal - descuentoSeguro;

        double abonoSeguro = Math.max(0.0, this.abono);
        if (abonoSeguro > this.valorTotal) {
            abonoSeguro = this.valorTotal;
        }

        this.abono = abonoSeguro;
        this.saldoPendiente = this.valorTotal - this.abono;
        this.pagadoTotal = (this.saldoPendiente <= 0.0) ? "SI" : "NO";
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

    public int getIdServicio() {
        return idServicio;
    }

    public void setIdServicio(int idServicio) {
        this.idServicio = idServicio;
    }

    public int getIdEstado() {
        return idEstado;
    }

    public void setIdEstado(int idEstado) {
        this.idEstado = idEstado;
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

    public String getPagadoTotal() {
        return pagadoTotal;
    }

    public void setPagadoTotal(String pagadoTotal) {
        this.pagadoTotal = pagadoTotal;
    }

    public String getObservaciones() {
        return observaciones;
    }

    public void setObservaciones(String observaciones) {
        this.observaciones = observaciones;
    }

    public String getNombreClienta() {
        return nombreClienta;
    }

    public void setNombreClienta(String nombreClienta) {
        this.nombreClienta = nombreClienta;
    }

    public String getNombreServicio() {
        return nombreServicio;
    }

    public void setNombreServicio(String nombreServicio) {
        this.nombreServicio = nombreServicio;
    }

    public String getNombreEstado() {
        return nombreEstado;
    }

    public void setNombreEstado(String nombreEstado) {
        this.nombreEstado = nombreEstado;
    }
}
