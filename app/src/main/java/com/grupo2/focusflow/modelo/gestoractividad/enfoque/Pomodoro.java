package com.grupo2.focusflow.modelo.gestoractividad.enfoque;

import java.util.concurrent.TimeUnit;

/**
 * Implementación concreta de la Técnica Pomodoro.
 * Define las duraciones estándar para los ciclos de trabajo y descanso.
 */
public class Pomodoro extends TecnicaEnfoque {

    private static final long WORK_MINUTES = 1;
    private static final long SHORT_BREAK_MINUTES = 1;
    private static final long LONG_BREAK_MINUTES = 1;
    private static final int CYCLES = 4;

    public Pomodoro() {
        super("Pomodoro");
    }

    @Override
    public long getWorkDuration() {
        return TimeUnit.MINUTES.toMillis(WORK_MINUTES);
    }

    /**
     * Devuelve la duración del período de descanso corto en milisegundos.
     */
    public long getShortBreakDuration() {
        return TimeUnit.MINUTES.toMillis(SHORT_BREAK_MINUTES);
    }

    /**
     * Devuelve la duración del período de descanso largo en milisegundos.
     */
    public long getLongBreakDuration() {
        return TimeUnit.MINUTES.toMillis(LONG_BREAK_MINUTES);
    }

    /**
     * Devuelve el número de ciclos de trabajo antes de un descanso largo.
     */
    public int getCyclesBeforeLongBreak() {
        return CYCLES;
    }
}
