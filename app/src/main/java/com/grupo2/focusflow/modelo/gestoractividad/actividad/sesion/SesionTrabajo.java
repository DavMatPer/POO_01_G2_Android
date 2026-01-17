package com.grupo2.focusflow.modelo.gestoractividad.actividad.sesion;

import com.grupo2.focusflow.utils.Utils;

import java.io.Serializable;
import java.time.LocalDate;

public class SesionTrabajo implements Serializable {
    private LocalDate fecha;
    private String tecnica;
    private int minutosTrabajados;
    private static final long serialVersionUID = 4L;

    public SesionTrabajo(LocalDate fecha, String tecnica, int minutosTrabajados) {
        this.fecha = fecha;
        this.tecnica = tecnica;
        this.minutosTrabajados = minutosTrabajados;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public String getTecnica() {
        return tecnica;
    }

    public int getMinutosTrabajados() {
        return minutosTrabajados;
    }

}
