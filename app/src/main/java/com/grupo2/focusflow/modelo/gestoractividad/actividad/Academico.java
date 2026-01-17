package com.grupo2.focusflow.modelo.gestoractividad.actividad;

import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.Estado;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.Prioridad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.TipoActividad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.sesion.SesionTrabajo;
import com.grupo2.focusflow.utils.Utils;

import java.time.LocalDate;
import java.util.ArrayList;

public class Academico extends Actividad {
    private String asignatura; // asignatura relacionada a la actividad
    private TipoActividad tipo;  // tipo de actividad academica

    protected ArrayList<SesionTrabajo> sesiones;
    private static final long serialVersionUID = 3L;

    public Academico() {}

    public Academico(String nombre, TipoActividad tipo) {
        super(nombre);
        this.tipo = tipo;
        this.sesiones = new ArrayList<SesionTrabajo>();

    }

    public Academico (String asignatura, TipoActividad tipo, String nombre, Prioridad prioridad,
                      LocalDate fechaLimite, int tiempoEstimado,
                      String descripcion ) {
        super( nombre,   prioridad, Estado.PENDIENTE,
                fechaLimite,  tiempoEstimado,
                0,  descripcion);
        this.asignatura = asignatura;
        this.tipo = tipo;
        this.sesiones = new ArrayList<SesionTrabajo>(); // inicializar el contador de acttividades
    }

    public Academico ( String asignatura, TipoActividad tipo,String nombre,  Prioridad prioridad,
                       LocalDate fechaLimite, int tiempoEstimado,
                       String descripcion , String lugar) {
        super(  nombre,   prioridad, Estado.PENDIENTE,
                fechaLimite,  tiempoEstimado,
                0,  descripcion, lugar);
        this.asignatura = asignatura;
        this.tipo = tipo;
        this.sesiones = new ArrayList<SesionTrabajo>(); // inicializar el contador de acttividades
    }

    /**
     * Constructor para la carga de datos
     */
    public Academico ( String asignatura, TipoActividad tipo,String nombre,  Prioridad prioridad,
                       Estado estado, LocalDate fechaLimite, int tiempoEstimado, int avance,
                       String descripcion , String lugar, int id) {
        super(  nombre,   prioridad, estado,
                fechaLimite,  tiempoEstimado,
                avance,  descripcion, lugar, id);
        this.asignatura = asignatura;
        this.tipo = tipo;
    }

    //Getters
    public String getAsignatura() {
        return asignatura;
    }
    public TipoActividad getTipo() {
        return tipo;
    }
    //Setters
    public void setAsignatura(String asignatura) {
        this.asignatura = asignatura;
    }
    public void setTipo(TipoActividad tipo) {
        this.tipo = tipo;
    }

    public void registrarSesion(SesionTrabajo sesion) {
        sesiones.add(sesion);
        recalcularAvance(sesion);

    }

    /**
     * Recalcula el porcentaje de avance basado en el tiempo total de las sesiones
     *      * y el tiempo estimado de la actividad.
     */
    private void recalcularAvance(SesionTrabajo sesion) {
        if (tiempoEstimado <= 0) return; // Evitar división por cero

        // 1. Convertir el avance actual (%) a minutos trabajados antes de esta sesión.
        // Se usa 'double' para evitar la división de enteros (ej: 70 / 100 = 0 en enteros).
        double tiempoTrabajadoAntes = tiempoEstimado * (avance / 100.0);

        // 2. Obtener los minutos de la nueva sesión.
        int tiempoTrabajadoAhora = sesion.getMinutosTrabajados();

        // 3. Sumar para obtener el tiempo total trabajado.
        double tiempoTotalTrabajado = tiempoTrabajadoAntes + tiempoTrabajadoAhora;

        // 4. Recalcular el nuevo porcentaje de avance.
        // Se multiplica por 100.0 para asegurar que la operación se realice con decimales.
        int nuevoAvance = (int) ((tiempoTotalTrabajado / tiempoEstimado) * 100.0);

        // 5. Asignar el nuevo avance, asegurando que no exceda el 100%.
        // El método setAvance se encargará de cambiar el estado a COMPLETADA si llega a 100.
        setAvance(Math.min(100, nuevoAvance));
    }


    // Metodo getter para que devuelva las sesiones
    public ArrayList<SesionTrabajo> getSesiones() {
        return sesiones;
    }


}
