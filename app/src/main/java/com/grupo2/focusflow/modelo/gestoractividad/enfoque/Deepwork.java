package com.grupo2.focusflow.modelo.gestoractividad.enfoque;

import java.util.concurrent.TimeUnit;

public class Deepwork extends TecnicaEnfoque {

    private  long work_minutes;


    public Deepwork(int work_minutes) {
        super("Deep Work");
        this.work_minutes = work_minutes;
    }

    @Override
    public long getWorkDuration() {
        return TimeUnit.MINUTES.toMillis(work_minutes);
    }

    public void setWork_minutes( long work_minutes) {
        this.work_minutes = work_minutes;
    }


}
