package com.grupo2.focusflow.modelo.gestoractividad.actividad;

import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.Estado;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.Prioridad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.TipoActividad;

import java.io.Serializable;
import java.time.LocalDate;

public abstract class Actividad implements Serializable {
    protected TipoActividad tipo;  //atributo abastracto
    protected String nombre;
    protected Prioridad prioridad;  // Prioridad de la tarea
    protected Estado estado; // Estado de la tarea
    protected LocalDate fechaLimite;  // Fecha maxima de tarea
    protected int tiempoEstimado;  // tiempo que debe de tardarse
    protected int avance;  // cuanto se ha avanzado
    protected String descripcion; // Descripcion
    protected String lugar;  // lugar donde sucedera la tarea (opcional)
    protected int id;  // identificador de la axtividad

    protected static int ultimo_id = 0; // guarda el ultimo identificador dado

    private static final long serialVersionUID = 1L;

    public Actividad() {
    }

    public Actividad(String nombre) {
        this.nombre = nombre;
    }

    public Actividad(String nombre, Prioridad prioridad,
                     Estado estado, LocalDate fechaLimite, int tiempoEstimado,
                     int avance, String descripcion) { // sin lugar
        this.nombre = nombre;
        this.prioridad = prioridad;
        this.estado = estado;
        this.fechaLimite = fechaLimite;
        this.tiempoEstimado = tiempoEstimado;
        this.avance = avance;
        this.descripcion = descripcion;
        this.lugar = "";
        this.id = ++ultimo_id;
    }

    public Actividad( String nombre, Prioridad prioridad,
                      Estado estado, LocalDate fechaLimite, int tiempoEstimado,
                      int avance, String descripcion, String lugar) { // con lugar
        this.nombre = nombre;
        this.prioridad = prioridad;
        this.estado = estado;
        this.fechaLimite = fechaLimite;
        this.tiempoEstimado = tiempoEstimado;
        this.avance = avance;
        this.descripcion = descripcion;
        this.lugar = lugar;
        this.id = ++ultimo_id;
    }

    /**
     * Constructor con id, para la carga de datos en el gestionador
     *
     */
    public Actividad( String nombre, Prioridad prioridad,
                      Estado estado, LocalDate fechaLimite, int tiempoEstimado,
                      int avance, String descripcion, String lugar, int id) { // con lugar
        this.nombre = nombre;
        this.prioridad = prioridad;
        this.estado = estado;
        this.fechaLimite = fechaLimite;
        this.tiempoEstimado = tiempoEstimado;
        this.avance = avance;
        this.descripcion = descripcion;
        this.lugar = lugar;
        this.id = id;
    }

    // Getters
    public abstract TipoActividad getTipo();

    public int getId () {
        return id;
    }

    public static int getUltimoId() {
        return ultimo_id;
    }

    public String getNombre() {
        return nombre;
    }

    public Prioridad getPrioridad() {
        return prioridad;
    }

    public Estado getEstado() {
        return estado;
    }

    public LocalDate getFechaLimite() {
        return fechaLimite;
    }

    public int getTiempoEstimado() {
        return tiempoEstimado;
    }

    public int getAvance() {
        return avance;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getLugar() {
        return lugar;
    }

    // Setters
    public abstract void setTipo(TipoActividad tipo);

    public static void setUltimoId( int idUltimo) {
        ultimo_id = idUltimo;
    }
    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public void setPrioridad(Prioridad prioridad) {
        this.prioridad = prioridad;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public void setFechaLimite(LocalDate fechaLimite) {
        this.fechaLimite = fechaLimite;
    }

    public void setTiempoEstimado(int tiempoEstimado) {
        this.tiempoEstimado = tiempoEstimado;
    }

    public void setAvance(int avance) {
        if (avance > this.avance) {
            this.avance = avance;
        }

        if (avance < 100  && estado != Estado.EN_PROGRESO) {
            estado = Estado.EN_PROGRESO;
        } else if ( avance  == 100 && estado != Estado.TERMINADO) {
            estado = Estado.TERMINADO;
        }
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public void setLugar(String lugar) {
        this.lugar = lugar;
    }

    // Métodos
    public abstract String toString();  // instruccion de que las hijas tengan toString



}
