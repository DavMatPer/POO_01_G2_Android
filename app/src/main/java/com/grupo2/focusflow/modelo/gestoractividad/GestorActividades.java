package com.grupo2.focusflow.modelo.gestoractividad;



import android.content.Context;

import com.grupo2.focusflow.modelo.gestoractividad.actividad.Academico;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Actividad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Personal;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.Prioridad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.TipoActividad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.sesion.SesionTrabajo;

import java.io.*;
import java.time.LocalDate;
import java.util.ArrayList;

/**
 * Modelo encargado de la persistencia y gestión de la lista de actividades.
 */
public class GestorActividades {
    private static GestorActividades instancia; // instancia en cada pantalla
    private ArrayList<Actividad> listaActividades;
    private static final String FILE_NAME = "actividades_pendientes.dat";

    public GestorActividades(Context context) {
        this.listaActividades = new ArrayList<>();
        // El proceso de carga es parte de la inicialización
        this.inicializarApp(context);
    }

    public  static synchronized GestorActividades getInstance(Context context) {
        if (instancia == null) {
            instancia = new GestorActividades(context);
        }
        return instancia;
    }

    /**
     * Guarda la lista completa de actividades usando Serialización.
     * Solo se centra en los datos de la actividad.
     */
    public void guardarEnArchivo(Context context) {
        try (ObjectOutputStream oos = new ObjectOutputStream(context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE))) {
            oos.writeObject(listaActividades);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Carga los objetos desde el almacenamiento interno.
     */
    @SuppressWarnings("unchecked")
    private boolean cargarDesdeArchivo(Context context) {
        File file = new File(context.getFilesDir(), FILE_NAME);
        if (!file.exists()) return false;

        try (ObjectInputStream ois = new ObjectInputStream(context.openFileInput(FILE_NAME))) {
            this.listaActividades = (ArrayList<Actividad>) ois.readObject();

            // IMPORTANTE: Actualizar el contador estático de IDs para evitar duplicados
            int maxId = 0;
            for (Actividad a : listaActividades) {
                if (a.getId() > maxId) maxId = a.getId();
            }
            Actividad.setUltimoId(maxId);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void registrarActividad(Actividad act, Context context) {
        listaActividades.add(act);
        guardarEnArchivo(context); // Persistencia inmediata
    }

    public ArrayList<Actividad> getListaActividades() {
        return listaActividades;
    }

    /**
     * Crea e inserta en la lista los objetos requeridos por la rúbrica del Parcial 2.
     * @param context El contexto de la aplicación necesario para la persistencia.
     */
    public void cargarDatosRequeridos(Context context) {
        // 1. Actividad Personal: Cita médica para el 20 de enero
        Personal citaMedica = new Personal(
                "Cita Médica",
                Prioridad.ALTA,
                LocalDate.of(2025, 1, 20),
                60,
                "Consulta general de salud",
                "Clínica Kennedy"
        );
        registrarActividad(citaMedica, context);

        // 2. Actividad Académica: Proyecto (70% avance, 30 Nov)
        Academico proyecto = new Academico(
                "Programación Orientada a Objetos",
                TipoActividad.PROYECTO,
                "Desarrollo App FocusFlow",
                Prioridad.ALTA,
                LocalDate.of(2024, 11, 30),
                120,
                "Siuuu", // Avance requerido del 70%
                "Fase final del proyecto grupal"
        );
        proyecto.setAvance(70);

        // Requisito: Uso de Pomodoro en dos días distintos
        proyecto.registrarSesion(new SesionTrabajo(LocalDate.of(2024, 11, 28), "Pomodoro", 25));
        proyecto.registrarSesion(new SesionTrabajo(LocalDate.of(2024, 11, 29), "Pomodoro", 25));

        registrarActividad(proyecto, context);

        // 3. Actividad Académica: Tarea para el 19 de enero
        Academico tarea = new Academico(
                "Base de Datos",
                TipoActividad.TAREA,
                "Diagrama Entidad-Relación",
                Prioridad.MEDIA,
                LocalDate.of(2025, 1, 19),
                90,
                "",
                "Realizar el diagrama para el caso de estudio"
        );
        registrarActividad(tarea, context);

        // 4. Actividad Académica: Examen para el 23 de enero
        Academico examen = new Academico(
                "Estructuras de Datos",
                TipoActividad.EXAMEN,
                "Segundo Parcial",
                Prioridad.ALTA,
                LocalDate.of(2025, 1, 23),
                120,
                "",
                "Estudiar grafos y árboles"
        );
        registrarActividad(examen, context);
    }

    /**
     * Proceso inicial de carga de datos requerido por el proyecto[cite: 9, 10].
     */
    public void inicializarApp(Context context) {
        // Intenta cargar del archivo; si no existe, carga los datos por defecto [cite: 10, 11]
        if (!cargarDesdeArchivo(context)) {
            cargarDatosRequeridos(context);
        }
    }
}