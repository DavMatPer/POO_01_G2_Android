package com.grupo2.focusflow.utils;

import android.content.Context;


import com.grupo2.focusflow.modelo.hidratacion.Registro;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Repositorio para manejar REGISTROS de hidratación por FECHA.
 *
 * Guarda en almacenamiento interno del teléfono:
 * /data/data/<tu.paquete>/files/registros_hidratacion.csv
 *
 * Formato:
 * fecha,hora,total
 * 2025-11-07,23:47:06.773731100,200
 */
public class RegistroRepository {

    private static final String FILE_NAME = "registros_hidratacion.csv";
    private final Context appContext;

    public RegistroRepository(Context context) {
        // Usamos applicationContext para evitar fugas de memoria
        this.appContext = context.getApplicationContext();
    }

    /**
     * Agrega un registro para HOY con la hora actual.
     */
    public void addRegistroHoy(int ml) {
        addRegistro(LocalDate.now(), LocalTime.now(), ml);
    }

    /**
     * Agrega un registro para una fecha, hora y ml.
     * Esto APPENDEA al archivo (no reescribe todo).
     *
     * Nota:
     * - Se escribe cabecera si el archivo no existe.
     * - Se guarda fecha y hora en formato ISO (LocalDate / LocalTime.toString()).
     */
    public void addRegistro(LocalDate fecha, LocalTime hora, int ml) {
        File f = getFile();
        boolean exists = f.exists();

        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f, true))) {
            // Si el archivo no existía, escribimos cabecera primero
            if (!exists) {
                bw.write("fecha,hora,total");
                bw.newLine();
            }

            // Guardamos ISO para hora (incluye nanos si aplica)
            bw.write(fecha.toString() + "," + hora.toString() + "," + ml);
            bw.newLine();
        } catch (IOException e) {
            // Manejo silencioso para no crashear (si quieres, luego loggeamos)
        }
    }

    /**
     * Devuelve los registros de HOY.
     * Si hoy no hay registros, devuelve lista vacía (lo que tú necesitas visualmente).
     */
    public List<Registro> getRegistrosHoy() {
        return getRegistros(LocalDate.now());
    }

    /**
     * Devuelve los registros de una fecha específica.
     *
     * Importante:
     * - Solo filtra los registros de la fechaObjetivo.
     * - Si el CSV está corrupto o no existe, devuelve lo que pueda (o lista vacía).
     */
    public List<Registro> getRegistros(LocalDate fechaObjetivo) {
        List<Registro> lista = new ArrayList<>();
        File f = getFile();
        if (!f.exists()) return lista;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            boolean first = true;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // Saltar cabecera
                if (first) {
                    first = false;
                    if (line.toLowerCase().startsWith("fecha")) continue;
                }

                String[] parts = line.split(",");
                if (parts.length != 3) continue;

                LocalDate fecha = LocalDate.parse(parts[0].trim());
                if (!fecha.equals(fechaObjetivo)) continue;

                LocalTime hora = LocalTime.parse(parts[1].trim());
                int total = Integer.parseInt(parts[2].trim());

                lista.add(new Registro(hora, total));
            }
        } catch (Exception e) {
            // Si el archivo se corrompe, devolvemos lo que se pudo leer
        }

        return lista;
    }

    /**
     * NUEVO:
     * Elimina UN registro (solo la primera coincidencia) de una fecha.
     *
     * ¿Por qué así?
     * - Como el CSV es texto plano, no se puede “borrar una línea” en medio.
     * - Entonces leemos todo, omitimos la primera línea que coincida exactamente,
     *   y reescribimos el archivo completo.
     *
     * ¿Qué coincidencia usamos?
     * - fecha, hora y total (ml) exactamente.
     *
     * @return true si se borró un registro, false si no se encontró o falló.
     */
    public boolean deleteRegistro(LocalDate fechaObjetivo, LocalTime horaObjetivo, int mlObjetivo) {
        File f = getFile();
        if (!f.exists()) return false;

        List<String> keepLines = new ArrayList<>();
        keepLines.add("fecha,hora,total"); // siempre mantenemos cabecera

        boolean deleted = false;

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            boolean first = true;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                // saltar cabecera si existe
                if (first) {
                    first = false;
                    if (line.toLowerCase().startsWith("fecha")) continue;
                }

                String[] parts = line.split(",");
                if (parts.length != 3) continue;

                LocalDate fecha = LocalDate.parse(parts[0].trim());
                LocalTime hora = LocalTime.parse(parts[1].trim());
                int total = Integer.parseInt(parts[2].trim());

                // Si coincide y todavía no hemos borrado, saltamos esta línea (la eliminamos)
                if (!deleted && fecha.equals(fechaObjetivo) && hora.equals(horaObjetivo) && total == mlObjetivo) {
                    deleted = true;
                    continue;
                }

                // Si no coincide, se conserva
                keepLines.add(line);
            }
        } catch (Exception e) {
            return false;
        }

        // Reescribir archivo filtrado
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f, false))) {
            for (String l : keepLines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (IOException e) {
            return false;
        }

        return deleted;
    }

    /**
     * Limpia registros antiguos y mantiene solo los últimos N días.
     * Ej: mantener 7 días => daysToKeep = 7.
     *
     * Nota: aquí sí reescribimos el archivo completo filtrado.
     *
     * Recomendación práctica:
     * - daysToKeep = 7 está bien (una semana).
     * - Puedes llamarlo al abrir la app (MainActivity.onCreate) 1 vez al día,
     *   o cada vez que refrescas pantalla (no pasa nada, pero es más I/O).
     */
    public void purgeOlderThanDays(int daysToKeep) {
        LocalDate cutoff = LocalDate.now().minusDays(daysToKeep - 1);

        File f = getFile();
        if (!f.exists()) return;

        List<String> keepLines = new ArrayList<>();
        keepLines.add("fecha,hora,total");

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            boolean first = true;

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;

                if (first) {
                    first = false;
                    // saltar cabecera si existe
                    if (line.toLowerCase().startsWith("fecha")) continue;
                }

                String[] parts = line.split(",");
                if (parts.length != 3) continue;

                LocalDate fecha = LocalDate.parse(parts[0].trim());

                // Mantener solo desde cutoff hasta hoy
                if (!fecha.isBefore(cutoff)) {
                    keepLines.add(line);
                }
            }
        } catch (Exception e) {
            return;
        }

        // Reescribir archivo filtrado
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(f, false))) {
            for (String l : keepLines) {
                bw.write(l);
                bw.newLine();
            }
        } catch (IOException e) {
            // silencioso
        }
    }

    // -------------------- Util --------------------

    /**
     * Devuelve el archivo real dentro del almacenamiento interno:
     * appContext.getFilesDir()/registros_hidratacion.csv
     */
    private File getFile() {
        return new File(appContext.getFilesDir(), FILE_NAME);
    }

    /**
     * Suma total (ml) de una lista de registros.
     * (Útil para recalcular "Total consumido" y porcentaje).
     */
    public int sum(List<Registro> registros) {
        int total = 0;
        for (Registro r : registros) {
            total += r.getTotal();
        }
        return total;
    }
}
