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
        recalcularAvance();

        if (avance < 100  && estado != Estado.EN_PROGRESO) {
            estado = Estado.EN_PROGRESO;
        } else if ( avance  == 100 && estado != Estado.TERMINADO) {
            estado = Estado.TERMINADO;
        }
    }

    /**
     * Recalcula el porcentaje de avance basado en el tiempo total de las sesiones
     * y el tiempo estimado de la actividad.
     */
    private void recalcularAvance() {
        if (tiempoEstimado <= 0) return; // Evitar división por cero

        int tiempoTotalTrabajado = 0;
        for (SesionTrabajo sesion : sesiones) {
            tiempoTotalTrabajado += sesion.getMinutosTrabajados();
        }

        // El tiempo estimado está en horas, lo convertimos a minutos
        double tiempoEstimadoMinutos = this.tiempoEstimado * 60.0;

        // Calculamos el avance y lo limitamos a un máximo de 100
        this.avance = (int) Math.min(100, (tiempoTotalTrabajado / tiempoEstimadoMinutos) * 100);
    }


    protected String tablaSesion() {  // para crear el registro de sesione utilizado en toString
        String titulo = String.format("%s%n HISTORIAL DE GESTIÓN DE TIEMPO %n%S%n", "-".repeat(60), "-".repeat(60));
        String cabeza = String.format("|%s|%s|%s|%n", Utils.centerString("Fecha Sesión"), Utils.centerString("Técnica Aplicada"), Utils.centerString("Duración (min)"));
        String separador = String.format("|%s|%s|%s|%n", "-".repeat(30), "-".repeat(30), "-".repeat(30));
        String mensaje = titulo + cabeza + separador;
        for (SesionTrabajo sesion : sesiones) {

            mensaje += sesion.toString();
        }
        return mensaje;
    }

    // Metodo getter para que devuelva las sesiones
    public ArrayList<SesionTrabajo> getSesiones() {
        return sesiones;
    }

    /**
     * Agregr todas las sesiones guardadas previamente
     * @param sesiones sesiones a agregar
     */
    public void agregarSesiones(ArrayList<SesionTrabajo> sesiones) {
        this.sesiones.addAll(sesiones);
        recalcularAvance();
        if (avance < 100 && estado != Estado.EN_PROGRESO) {
            estado = Estado.EN_PROGRESO;
        } else if (avance == 100 && estado != Estado.TERMINADO) {
            estado = Estado.TERMINADO;
        }
    }

    // Métodos
    @Override
    public String toString() {
        /*
         * La funcion devuelve los detalles de la actividad.
         */
        String mensaje = String.format("Nombre: %s\nTipo: %s\nAsignatura: %s\nPrioridad: %s\nEstado: %s\nFecha límite: %s\nTiempo estimado total: %s horas\nAvance actual: %%%s\nDescripción: %s\n",
                nombre, tipo, asignatura, prioridad, estado, fechaLimite, tiempoEstimado, avance, descripcion);
        if (!(lugar.isEmpty())) {
            mensaje += String.format("Lugar: %s\n", lugar);
        }
        if(sesiones.size() > 0){
            mensaje += tablaSesion();
        } else {
            mensaje += "-".repeat(60) + "\n" + "No hay sesiones registradas\n";
        }

        return mensaje;
    }
}
