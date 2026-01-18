package com.grupo2.focusflow.utils;

import android.content.Context;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Repositorio para manejar la META DIARIA por FECHA.
 *
 * Reglas del proyecto:
 * - Primera vez (sin archivo o sin metas): mostrar 2000 ml.
 * - Luego, la meta se mantiene para días siguientes hasta que el usuario la cambie.
 *   (Si un día no tiene meta explícita, se usa la última meta guardada anterior).
 * - Si el usuario cambia la meta el mismo día, se reescribe la meta de ese día.
 *
 * Guarda en almacenamiento interno del teléfono (sin permisos):
 * /data/data/<tu.paquete>/files/meta_hidratacion.csv
 *
 * Formato del archivo:
 * fecha,meta
 * 2026-01-03,2000
 * 2026-01-04,1500
 */
public class MetaRepository {

    private static final String FILE_NAME = "meta_hidratacion.csv";
    private static final int FIRST_TIME_META = 2000; // <- SOLO cuando no existe ninguna meta guardada aún

    private final Context appContext;

    public MetaRepository(Context context) {
        // Usamos applicationContext para evitar fugas de memoria
        this.appContext = context.getApplicationContext();
    }

    /**
     * Devuelve la meta de una fecha.
     *
     * - Si existe meta exacta para esa fecha: la devuelve.
     * - Si NO existe, devuelve la última meta guardada anterior (persistencia entre días).
     * - Si no hay NINGUNA meta guardada todavía: devuelve 0 (primer inicio).
     */
    public int getMeta(LocalDate fecha) {
        // Usamos TreeMap para poder buscar "la última fecha <= fecha solicitada"
        TreeMap<LocalDate, Integer> mapaOrdenado = new TreeMap<>(leerTodo());

        // 1) Meta exacta del día
        Integer exacta = mapaOrdenado.get(fecha);
        if (exacta != null) return exacta;

        // 2) Si no existe, usar la última meta anterior (persistencia)
        Map.Entry<LocalDate, Integer> anterior = mapaOrdenado.floorEntry(fecha);
        if (anterior != null) return anterior.getValue();

        // 3) Primer inicio (no existe ninguna meta guardada)
        return FIRST_TIME_META;
    }

    /**
     * Devuelve la meta de HOY.
     */
    public int getMetaHoy() {
        return getMeta(LocalDate.now());
    }

    /**
     * Guarda/Actualiza meta para una fecha.
     * Si ya existía meta para ese día, se REEMPLAZA (caso: cambia meta a las 6pm).
     */
    public void setMeta(LocalDate fecha, int nuevaMeta) {
        Map<LocalDate, Integer> mapa = leerTodo();
        mapa.put(fecha, nuevaMeta);
        escribirTodo(mapa);
    }

    /**
     * Limpia metas antiguas. (opcional)
     * Recomendación: NO purgar metas muy agresivamente.
     * Si quieres, mantén por ejemplo 365 días.
     */
    public void purgeOlderThanDays(int daysToKeep) {
        LocalDate cutoff = LocalDate.now().minusDays(daysToKeep - 1);

        Map<LocalDate, Integer> mapa = leerTodo();
        Map<LocalDate, Integer> filtrado = new LinkedHashMap<>();

        for (Map.Entry<LocalDate, Integer> e : mapa.entrySet()) {
            if (!e.getKey().isBefore(cutoff)) {
                filtrado.put(e.getKey(), e.getValue());
            }
        }

        escribirTodo(filtrado);
    }

    // -------------------- Internos (lectura/escritura) --------------------

    private File getFile() {
        return new File(appContext.getFilesDir(), FILE_NAME);
    }

    /**
     * Lee TODO el archivo y devuelve un mapa fecha -> meta.
     */
    private Map<LocalDate, Integer> leerTodo() {
        Map<LocalDate, Integer> mapa = new LinkedHashMap<>();
        File f = getFile();

        if (!f.exists()) return mapa;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            boolean first = true;
            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // Saltar cabecera "fecha,meta"
                if (first) {
                    first = false;
                    if (line.toLowerCase().startsWith("fecha")) continue;
                }

                String[] parts = line.split(",");
                if (parts.length != 2) continue;

                LocalDate fecha = LocalDate.parse(parts[0].trim());
                int meta = Integer.parseInt(parts[1].trim());
                mapa.put(fecha, meta);
            }
        } catch (Exception e) {
            // Si el archivo se corrompe, no crasheamos; empezamos “vacío”
        }

        return mapa;
    }

    /**
     * Reescribe el archivo completo (simple y seguro para "update" por fecha).
     */
    private void escribirTodo(Map<LocalDate, Integer> mapa) {
        File f = getFile();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f, false))) {
            bw.write("fecha,meta");
            bw.newLine();

            for (Map.Entry<LocalDate, Integer> e : mapa.entrySet()) {
                bw.write(e.getKey().toString() + "," + e.getValue());
                bw.newLine();
            }
        } catch (IOException e) {
            // Manejo silencioso para no tumbar la app (puedes loggear)
        }
    }
}
