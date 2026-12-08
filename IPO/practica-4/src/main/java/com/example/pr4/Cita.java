package com.example.pr4;

public class Cita {
    private String fecha;
    private String hora;
    private String nombre;
    private String servicio;
    public Cita(String fecha, String hora, String nombreCliente, String servicio) {
        this.fecha = fecha;
        this.hora = hora;
        this.nombre = nombreCliente;
        this.servicio = servicio;
    }

    // Getters y setters
    public String getFecha() {
        return fecha;
    }

    public void setFecha(String fecha) {
        this.fecha = fecha;
    }

    public String getHora() {
        return hora;
    }

    public void setHora(String hora) {
        this.hora = hora;
    }

    public String getNombreCliente() {
        return nombre;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombre = nombreCliente;
    }

    public String getServicio() {
        return servicio;
    }

    public void setServicio(String servicio) {
        this.servicio = servicio;
    }

    @Override
    public String toString() {
        return fecha + " " + hora + " - " + nombre + " (" + servicio + ")";
    }
}
