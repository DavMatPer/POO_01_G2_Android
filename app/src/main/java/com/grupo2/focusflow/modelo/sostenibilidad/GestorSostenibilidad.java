package com.grupo2.focusflow.modelo.sostenibilidad;

import android.content.Context;

import java.io.File;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.ArrayList;

/**
 * Clase de utilidad para manejar la persistencia (guardado y carga)
 * de la lista de registros de sostenibilidad. Es ESTATICA y no guarda estado.
 */
public class GestorSostenibilidad {

    private static final String ARCHIVO_SER = "sostenibilidad.dat";
    private static ArrayList<RegistroDiario> registros;
    private Context context;

    // Guardamos la lista completa de registros

    public static void addRegistro(Context context, RegistroDiario registro) {
        registros.add(registro);
        guardarRegistros(context, registros);
    }

    public static ArrayList<RegistroDiario> getRegistros() {
        return registros;
    }

    public static RegistroDiario getUltimoRegistro() {
        return registros.get(registros.size() - 1);
    }

    public static void limpiarRegistros(Context context) {
        registros.clear();
        guardarRegistros(context, registros);
    }



    /**
     * Guarda la lista de registros en el almacenamiento interno del dispositivo.
     * @param context El contexto de la aplicación.
     * @param lista La lista de registros a guardar.
     */
    public static void guardarRegistros(Context context, ArrayList<RegistroDiario> lista) {
        try (ObjectOutputStream oos = new ObjectOutputStream(context.openFileOutput(ARCHIVO_SER, Context.MODE_PRIVATE))) {
            oos.writeObject(lista);
        } catch (IOException e) {
            e.printStackTrace();
            e.printStackTrace(); // Manejar el error apropiadamente en una app real
        }
    }

    // Cargamos la lista completa
    /**
     * Carga la lista de registros desde el almacenamiento interno.
     * @param context El contexto de la aplicación.
     * @return Una lista de registros. Si el archivo no existe, devuelve una lista vacía.
     */
    @SuppressWarnings("unchecked")
    public static ArrayList<RegistroDiario> cargarRegistros(Context context) {
        ArrayList<RegistroDiario> lista = new ArrayList<>();
        File file = new File(context.getFilesDir(), ARCHIVO_SER);

        if (file.exists()) {
            try (ObjectInputStream ois = new ObjectInputStream(context.openFileInput(ARCHIVO_SER))) {
                lista = (ArrayList<RegistroDiario>) ois.readObject();
                Object obj = ois.readObject();
                if (obj instanceof ArrayList) {
                    lista = (ArrayList<RegistroDiario>) obj;
                }
            } catch (IOException | ClassNotFoundException e) {
                e.printStackTrace();
                e.printStackTrace(); // Manejar el error apropiadamente
            }
        }
        return lista;
    }
}
