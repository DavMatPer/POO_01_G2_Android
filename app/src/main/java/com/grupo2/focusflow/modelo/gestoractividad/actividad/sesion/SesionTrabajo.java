package com.grupo2.focusflow.modelo.gestoractividad.actividad.sesion;

import com.grupo2.focusflow.utils.Utils;

import java.io.Serializable;
import java.time.LocalDate;

public class SesionTrabajo implements Serializable {
    private LocalDate fecha;
    private String tecnica;
    private int minutosTrabajados;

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

    @Override
    public String toString() {
        return String.format("|%s|%s|%s|%n",
                Utils.centerString(fecha),
                Utils.centerString(tecnica),
                Utils.centerString(minutosTrabajados));
    }
}
