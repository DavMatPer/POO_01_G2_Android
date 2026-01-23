package com.grupo2.focusflow.modelo.gestoractividad;



import android.content.Context;

import com.grupo2.focusflow.modelo.gestoractividad.actividad.Academico;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Actividad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Personal;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.Estado;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.Prioridad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.TipoActividad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.sesion.SesionTrabajo;

import java.io.*;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;

/**
 * Modelo encargado de la persistencia y gestión de la lista de actividades.
 */
public class GestorActividades {
    private static GestorActividades instancia; // instancia en cada pantalla
    private ArrayList<Actividad> listaActividades;
    private static final String FILE_NAME = "actividades_pendientes_v2.dat";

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
     * Sobre escribe el archivo donde se guardará los array de actividades cada vez que alguna
     * Actividad sufra un cambio
     * @param context
     */
    public void guardarCambios (Context context) {
        try (ObjectOutputStream oos = new ObjectOutputStream(context.openFileOutput(FILE_NAME, Context.MODE_PRIVATE))) {
            oos.writeObject(listaActividades);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Carga la lista de actividades desde el almacenamiento interno.
     * @param context Contexto de la aplicación para acceder a los archivos.
     * @return true si la carga fue exitosa, false si el archivo no existe o hubo un error.
     */
    @SuppressWarnings("unchecked")
    private boolean cargarDesdeArchivo(Context context) {
        // Definimos la ruta del archivo interno
        File file = new File(context.getFilesDir(), FILE_NAME);

        // Si el archivo no existe (primera vez que se abre la app), retornamos false
        if (!file.exists()) return false;

        try (ObjectInputStream ois = new ObjectInputStream(context.openFileInput(FILE_NAME))) {
            // Leemos el objeto y lo casteamos al tipo de lista esperado
            Object objetoLeido = ois.readObject();

            if (objetoLeido instanceof ArrayList) {
                this.listaActividades = (ArrayList<Actividad>) objetoLeido;

                // --- Lógica de Sincronización de IDs ---
                // Buscamos el ID más alto en la lista cargada para actualizar el contador estático
                int maxId = 0;
                for (Actividad a : listaActividades) {
                    if (a.getId() > maxId) {
                        maxId = a.getId();
                    }
                }
                // Seteamos el contador global para que la siguiente actividad nueva no choque
                Actividad.setUltimoId(maxId);
                return true;
            }
        } catch (IOException | ClassNotFoundException e) {
            // Si hay un error (archivo corrupto o cambio de versión serial), lo reportamos
            e.printStackTrace();
        }
        return false;
    }

    public void registrarActividad(Actividad act, Context context) {
        listaActividades.add(act);
        guardarCambios(context); // Persistencia inmediata
    }


    public void eliminarActividad(Actividad act, Context context) {
        if (listaActividades.remove(act)) {
            // Al eliminar, reescribimos el archivo completo para persistir el cambio
            guardarCambios(context);

            // Sincronizamos el último ID si la lista queda vacía o cambia drásticamente
            int maxId = 0;
            for (Actividad a : listaActividades) {
                if (a.getId() > maxId) maxId = a.getId();
            }
            Actividad.setUltimoId(maxId);
        }
    }

    public void eliminarActividadesCaducadas(Context context) {
        LocalDate hoy = LocalDate.now();
        boolean cambiosRealizados = listaActividades.removeIf(actividad ->
                actividad.getFechaLimite() != null && actividad.getFechaLimite().isBefore(hoy)
        );
        if (cambiosRealizados) {
            guardarCambios(context);
        }
    }

    public void actualizarEstadoActividad(Actividad act, Estado nuevoEstado, Context context) {
        act.setEstado(nuevoEstado);
        guardarCambios(context);
    }


    public void actualizarProgresoActividad(Actividad act, int nuevoAvance, Context context) {
        // Buscamos la actividad en la lista para asegurarnos que modificamos la actividad original
        for (Actividad actividadEnLista : listaActividades) {
            if (actividadEnLista.getId() == act.getId()) {
                actividadEnLista.setAvance(nuevoAvance);
                guardarCambios(context); // Guardamos la lista actualizada
                return;
            }
        }
    }
    public ArrayList<Actividad> getListaActividades(Context context) {
        eliminarActividadesCaducadas(context);
        return listaActividades;
    }

    /**
     * Crea e inserta en la lista los objetos requeridos por la rúbrica del Parcial 2.
     * @param context El contexto de la aplicación necesario para la persistencia.
     */
    public void cargarDatosRequeridos(Context context) {
        LocalDate proximoDomingo = LocalDate.now().with(TemporalAdjusters.next(DayOfWeek.SUNDAY));

        // 1. Proyecto de Investigación
        Academico proyecto = new Academico(
                "Metodología de la Investigación",
                TipoActividad.PROYECTO,
                "Proyecto de Investigación",
                Prioridad.ALTA,
                proximoDomingo,
                200,
                "Fase final del proyecto grupal"
        );
        proyecto.registrarSesion(new SesionTrabajo(LocalDate.now().minusDays(1), "Pomodoro", 40));
        proyecto.registrarSesion(new SesionTrabajo(LocalDate.now(), "Deep Work", 40));
        registrarActividad(proyecto, context);

        // 2. Estudiar para Examen Parcial
        Academico examen = new Academico(
                "Todas",
                TipoActividad.EXAMEN,
                "Estudiar para Examen Parcial",
                Prioridad.MEDIA,
                proximoDomingo,
                180,
                "Estudiar para el segundo parcial"
        );
        registrarActividad(examen, context);

        // 3. Leer capítulo 5
        Academico tarea = new Academico(
                "Lectura Comprensiva",
                TipoActividad.TAREA,
                "Leer capítulo 5",
                Prioridad.BAJA,
                proximoDomingo,
                100,
                "Leer el capítulo 5 del libro de texto"
        );
        tarea.registrarSesion(new SesionTrabajo(LocalDate.now(), "Pomodoro", 70));
        registrarActividad(tarea, context);

        // 4. Cita odontológica
        Personal cita = new Personal(
                "Cita odontológica",
                Prioridad.BAJA,
                proximoDomingo,
                60,
                "Revisión dental anual",
                "Edificio Solaris"
        );
        registrarActividad(cita, context);
    }

    /**
     * Inicializa la app leyendo el archivo si existe, sino coloca los datos por defecto
     * @param context
     */
    public void inicializarApp(Context context) {
        if (!cargarDesdeArchivo(context)) {
            // Solo si no hay datos guardados, creamos los de prueba
            cargarDatosRequeridos(context);
            // Opcional: Guardamos inmediatamente estos datos iniciales
            guardarCambios(context);
        }
    }
}