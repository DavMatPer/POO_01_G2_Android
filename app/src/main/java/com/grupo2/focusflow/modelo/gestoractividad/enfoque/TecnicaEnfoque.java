package com.grupo2.focusflow.modelo.gestoractividad.enfoque;

import com.grupo2.focusflow.modelo.gestoractividad.actividad.Actividad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.sesion.SesionTrabajo;

public abstract class TecnicaEnfoque {
    protected String nombre;
    protected int duracionMinutos;
    protected String descripcion;

    public TecnicaEnfoque(String nombre, int duracionMinutos, String descripcion) {
        this.nombre = nombre;
        this.duracionMinutos = duracionMinutos;
        this.descripcion = descripcion;
    }

    // public abstract SesionTrabajo aplicarTecnica(Actividad actividad, VistaEnfoque vista);

}
