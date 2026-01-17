package com.grupo2.focusflow.modelo.gestoractividad.actividad;

import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.Estado;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.Prioridad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.TipoActividad;

import java.time.LocalDate;

public class Personal extends Actividad{
    private TipoActividad tipo = TipoActividad.PERSONAL;
    private static final long serialVersionUID = 2L;

    public Personal(){}

    public Personal (String nombre) {
        super(nombre);
    }

    public Personal (String nombre, Prioridad prioridad,
                     LocalDate fechaLimite, int tiempoEstimado,
                     String descripcion) {
        super( nombre,   prioridad, Estado.PENDIENTE,
                fechaLimite,  tiempoEstimado,
                0,  descripcion);
    }
    public Personal ( String nombre,  Prioridad prioridad,
                      LocalDate fechaLimite, int tiempoEstimado,
                      String descripcion, String lugar) {
        super(  nombre,   prioridad, Estado.PENDIENTE,
                fechaLimite,  tiempoEstimado,
                0,  descripcion, lugar);
    }

    /**
     * Constructor con id, estado, avace para la carga de actividades
     * @param nombre : NOmbre de la actividad
     * @param prioridad : prioridad de actividad
     * @param estado : estado de la actividad
     * @param fechaLimite : fecha l'imite
     * @param tiempoEstimado : tiempo estimado
     * @param avance
     * @param descripcion
     * @param lugar
     * @param id
     */
    public Personal ( String nombre,  Prioridad prioridad, Estado estado,
                      LocalDate fechaLimite, int tiempoEstimado, int avance,
                      String descripcion, String lugar, int id) {
        super(  nombre,   prioridad, estado,
                fechaLimite,  tiempoEstimado,
                avance,  descripcion, lugar, id);
    }

    //Getters
    public TipoActividad getTipo() {
        return tipo;
    }
    //Setters
    public void setTipo(TipoActividad tipo) {
        this.tipo = tipo;
    }

    public void setEstado() {
        super.setEstado(Estado.TERMINADO);
    }

    // Métodos
    @Override
    public String toString() {
        /*
         * La funcion devuelve los datos de la actividad
         */
        String mensaje = String.format("Nombre: %s\nTipo: %s\nPrioridad: %s\nEstado: %s\nFecha límite: %s\nTiempo estimado total: %s horas\nAvance actual: %%%s\nDescripción: %s\n",
                nombre, tipo, prioridad, estado, fechaLimite, tiempoEstimado, avance, descripcion);
        if (!(lugar.isEmpty())) {
            mensaje += String.format("Lugar: %s\n", lugar);
        }
        return mensaje;
    }
}
