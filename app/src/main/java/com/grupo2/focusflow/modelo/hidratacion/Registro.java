package com.grupo2.focusflow.modelo.hidratacion;

import androidx.annotation.NonNull;

import java.io.Serializable;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/**
 * Modelo: 1 registro de hidratación del día.
 * - total: cantidad en ml
 * - hora: hora del registro (LocalTime)
 *
 * Formato visual requerido:
 *   "{total} ml - {hh:mm AM/PM}"
 * Ejemplo:
 *   "250 ml - 10:30 AM"
 */
public class Registro implements Serializable {

    // Formateador 12h con AM/PM (lo reutilizamos para no crearlo cada vez)
    private static final DateTimeFormatter FORMATO_12H =
            DateTimeFormatter.ofPattern("hh:mm a");

    private final LocalTime hora;
    private final int total; // ml

    public Registro(@NonNull LocalTime hora, int total) {
        this.hora = hora;
        this.total = total;
    }

    /** Cantidad en ml */
    public int getTotal() {
        return total;
    }

    /** Hora como LocalTime (para lógica interna) */
    @NonNull
    public LocalTime getHora() {
        return hora;
    }

    /** Hora formateada como "hh:mm AM/PM" */
    @NonNull
    public String getHoraString() {
        return hora.format(FORMATO_12H);
    }

    /**
     * Texto listo para mostrar en el RecyclerView:
     * "250 ml - 10:30 AM"
     */
    @NonNull
    public String getTextoParaLista() {
        return total + " ml - " + getHoraString();
    }

    @NonNull
    @Override
    public String toString() {
        // Dejar el toString con el mismo formato visual para depurar / logs
        return getTextoParaLista();
    }
}
