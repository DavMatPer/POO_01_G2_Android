package com.grupo2.focusflow.modelo.gestoractividad.enfoque;

public class Deepwork extends TecnicaEnfoque {
    public Deepwork() {
        super("Deep Work", 90, "Sesión de concentración prolongada sin interrupciones.");
    }

    /*
    public SesionTrabajo aplicarTecnica(Actividad actividad, VistaEnfoque vista) {
        vista.mostrarMensaje("\n>>> INICIANDO SESION DE DEEP WORK EN '" + actividad.getNombre() + "' <<<");
        vista.mostrarMensaje("Duración: 90 minutos (simulado)");
        vista.esperarEnter("[Simulación: presione ENTER para finalizar la sesión]");
        vista.mostrarMensaje("--- TIEMPO DE TRABAJO TERMINADO! ---");

        SesionTrabajo sesion = new SesionTrabajo(LocalDate.now(), "Deep Work", 90);
        actividad.registrarSesion(sesion);
        vista.mostrarMensaje("Sesión completada y registrada. (Avance de la actividad actualizado en base al tiempo).");
        vista.esperarEnter("Ahora toma un descanso de 5:00 minutos.\n Presione [ENTER] para inicar el descanso...");
        return sesion;
    }
     */
}
