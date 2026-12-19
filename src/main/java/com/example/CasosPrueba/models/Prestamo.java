package com.example.CasosPrueba.models;

import java.time.LocalDate;
import java.util.List;

public class Prestamo {

    private String codigoLibro;
    private String rutUsuario;
    private String tipoUsuario;
    private LocalDate fechaPrestamo;
    private LocalDate fechaDevolucion;
    private boolean estructuraInvalida;
    private boolean valido;
    private String mensaje;
    private List<ErrorValidacion> errores;

    public Prestamo() {
    }

    public Prestamo(
            String codigoLibro,
            String rutUsuario,
            String tipoUsuario,
            LocalDate fechaPrestamo,
            LocalDate fechaDevolucion
    ) {
        this.codigoLibro = codigoLibro;
        this.rutUsuario = rutUsuario;
        this.tipoUsuario = tipoUsuario;
        this.fechaPrestamo = fechaPrestamo;
        this.fechaDevolucion = fechaDevolucion;
    }

    public String getCodigoLibro() {
        return codigoLibro;
    }

    public void setCodigoLibro(String codigoLibro) {
        this.codigoLibro = codigoLibro;
    }

    public String getRutUsuario() {
        return rutUsuario;
    }

    public void setRutUsuario(String rutUsuario) {
        this.rutUsuario = rutUsuario;
    }

    public String getTipoUsuario() {
        return tipoUsuario;
    }

    public void setTipoUsuario(String tipoUsuario) {
        this.tipoUsuario = tipoUsuario;
    }

    public LocalDate getFechaPrestamo() {
        return fechaPrestamo;
    }

    public void setFechaPrestamo(LocalDate fechaPrestamo) {
        this.fechaPrestamo = fechaPrestamo;
    }

    public LocalDate getFechaDevolucion() {
        return fechaDevolucion;
    }

    public void setFechaDevolucion(LocalDate fechaDevolucion) {
        this.fechaDevolucion = fechaDevolucion;
    }

    public boolean isEstructuraInvalida() {
        return estructuraInvalida;
    }

    public void setEstructuraInvalida(boolean estructuraInvalida) {
        this.estructuraInvalida = estructuraInvalida;
    }

    public boolean isValido() {
        return valido;
    }

    public void setValido(boolean valido) {
        this.valido = valido;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }

    public List<ErrorValidacion> getErrores() {
        return errores;
    }

    public void setErrores(List<ErrorValidacion> errores) {
        this.errores = errores;
    }

    public record ErrorValidacion(String campo, String mensaje) {
    }
}