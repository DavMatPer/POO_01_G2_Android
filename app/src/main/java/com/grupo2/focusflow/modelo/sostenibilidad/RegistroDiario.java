package com.grupo2.focusflow.modelo.sostenibilidad;

import com.grupo2.focusflow.modelo.sostenibilidad.enums.Acciones;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;

public class RegistroDiario implements Serializable {

    private static final long serialVersionUID = 1L;

    private LocalDate fecha;
    private ArrayList<Acciones> accionesSeleccionadas;
    private NivelKarma karma;

    public RegistroDiario(LocalDate fecha, NivelKarma karma) {
        this.fecha = fecha;
        this.karma = karma;
        this.accionesSeleccionadas = new ArrayList<>();
    }

    /**
     * Convierte una lista de índices (ordinales) a una lista de enums de Acciones.
     * @param indicesUsuario La lista de enteros proveniente de la selección del usuario.
     */
    public void seleccionarAcciones(ArrayList<Integer> indicesUsuario) {
        // Limpia la lista por si se reutiliza el objeto
        this.accionesSeleccionadas.clear();
        Acciones[] todasLasAcciones = Acciones.values();

        for (int indice : indicesUsuario) {
            // Comprueba que el índice esté dentro de los límites del enum para evitar crashes
            if (indice >= 0 && indice < todasLasAcciones.length) {
                // Añade la acción correspondiente al índice
                this.accionesSeleccionadas.add(todasLasAcciones[indice]);
            }
        }
    }

    /**
     * Calcula los puntos de karma basados en el número de acciones realizadas.
     */
    public void calcularPuntos() {
        if (karma != null) {
            karma.subirPuntos(accionesSeleccionadas.size());
        }
    }

    // --- Getters y Setters ---

    public LocalDate getFecha() {
        return fecha;
    }

    public ArrayList<Acciones> getAcciones() {
        return accionesSeleccionadas;
    }

    public NivelKarma getKarma() {
        return karma;
    }

    public void setAccionesSeleccionadas(ArrayList<Acciones> acciones) {
        this.accionesSeleccionadas = acciones;
    }
}
