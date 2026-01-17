package com.grupo2.focusflow.modelo.gestoractividad.enfoque;

import java.io.Serializable;

/**
 * Clase base abstracta para cualquier técnica de enfoque. Define la estructura
 * que las técnicas específicas como Pomodoro deben seguir.
 */
public abstract class TecnicaEnfoque implements Serializable {

    protected String nombre;

    public TecnicaEnfoque(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    // Métodos abstractos que cada técnica deberá implementar

    /**
     * Devuelve la duración del período de trabajo en milisegundos.
     */
    public abstract long getWorkDuration();





}
