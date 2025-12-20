package com.grupo2.focusflow.modelo.gestoractividad.enfoque;

public class Pomodoro extends TecnicaEnfoque{
    private int ciclos = 4;
    private int duracionDescanso = 5;

    public Pomodoro() {
        super("Pomodoro", 25, "Técnica basada en ciclos de 25 min de trabajo y 5 min de descanso.");
    }

    /*
    public SesionTrabajo aplicarTecnica(Actividad actividad, VistaEnfoque vista) {
        vista.mostrarMensaje("\n>>> INICIANDO TRABAJO EN '" + actividad.getNombre() + "' <<<");

        for (int i = 1; i <= ciclos; i++) {
            vista.mostrarMensaje("Técnica: Pomodoro | Ciclo: " + i + "/" + ciclos);
            vista.mostrarMensaje("Tiempo de Trabajo: " + duracionMinutos + ":00 minutos restantes");
            vista.esperarEnter("[Simulación: el sistema esperaría 25 minutos o la pulsación de ENTER]");

            vista.mostrarMensaje("\n--- ¡TIEMPO DE TRABAJO TERMINADO! ---");
            vista.mostrarMensaje("Sesión registrada (avance de la actividad ID " + actividad.getId() + " actualizado en base al tiempo).");

            if (i < ciclos) {
                vista.esperarEnter("Ahora toma un DESCANSO: " + duracionDescanso + ":00 minutos restantes\nPresione [ENTER] para iniciar el descanso...");
            }
        }

        vista.mostrarMensaje("Sesión completada con la técnica Pomodoro.");
        SesionTrabajo sesion = new SesionTrabajo(LocalDate.now(), "Pomodoro", ciclos * duracionMinutos);
        actividad.registrarSesion(sesion);
        return sesion;
    }

     */
}
