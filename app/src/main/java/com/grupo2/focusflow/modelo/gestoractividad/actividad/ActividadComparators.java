package com.grupo2.focusflow.modelo.gestoractividad.actividad;

import java.util.Comparator;

public class ActividadComparators {

    public static Comparator<Actividad> getComparator(String criterio) {
        switch (criterio) {
            case "Fecha":
                return Comparator.comparing(Actividad::getFechaLimite);
            case "Avance":
                return Comparator.comparingInt(Actividad::getAvance).reversed();
            case "ID":
            default:
                return Comparator.comparingInt(Actividad::getId);
        }
    }
}
