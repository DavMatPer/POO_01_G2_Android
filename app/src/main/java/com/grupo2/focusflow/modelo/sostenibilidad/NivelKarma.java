package com.grupo2.focusflow.modelo.sostenibilidad;

import com.grupo2.focusflow.modelo.sostenibilidad.enums.Rango;

import java.io.Serializable;

public class NivelKarma implements Serializable {

    private static final long serialVersionUID = 1L;
    private Rango estado;
    private int puntos;

    public NivelKarma() {
        this.estado = Rango.PRINCIPIANTE;
        this.puntos = 0;
    }

    public void subirPuntos(int puntos) {
        this.puntos += puntos;
        cambiarEstado();
    }

    private void cambiarEstado() {
        if (puntos >= 5) estado = Rango.MAESTRO_ECOLOGICO;
        else if (puntos >= 3) estado = Rango.AVANZADO;
        else estado = Rango.PRINCIPIANTE;
    }

    public String mostrarEstado() {
        return "Nivel actual: " + estado + " (" + puntos + " pts)";
    }

    public int getPuntos() {
        return puntos;
    }

    public void setPuntos(int puntos) {
        this.puntos = puntos;
    }

    public Rango getEstado() {
        return estado;
    }
}
