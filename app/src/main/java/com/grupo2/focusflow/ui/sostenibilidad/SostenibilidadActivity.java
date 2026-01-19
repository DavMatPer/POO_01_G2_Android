package com.grupo2.focusflow.ui.sostenibilidad;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.grupo2.focusflow.R;
import com.grupo2.focusflow.modelo.sostenibilidad.GestorSostenibilidad;
import com.grupo2.focusflow.modelo.sostenibilidad.NivelKarma;
import com.grupo2.focusflow.modelo.sostenibilidad.RegistroDiario;
import com.grupo2.focusflow.modelo.sostenibilidad.enums.Acciones;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Locale;

public class SostenibilidadActivity extends AppCompatActivity {

    // --- Componentes de la UI ---
    private TextView tvRangoFechas;
    private TextView tvVecesTransporte, tvVecesEnvases, tvVecesImpresiones, tvVecesMateriales;
    private TextView tvLogroTransporte, tvLogroImpresiones, tvLogroEnvases, tvLogroMateriales;
    private TextView tvDiasAlMenosUna, tvDiasCompletos;
    private Button btnRegistrar, btnBack;

    // --- Lógica y Datos ---
    private NivelKarma karma;
    private ArrayList<RegistroDiario> registros;
    private LocalDate lunes, domingo; // Fechas para filtrar la semana actual

    // --- Launcher para recibir el resultado de la actividad de registro ---
    private ActivityResultLauncher<Intent> registroSostenibilidadLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sostenibilidad);

        inicializarComponentes();

        // --- Configuración del ActivityResultLauncher ---
        registroSostenibilidadLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    ArrayList<Integer> acciones = result.getData().getIntegerArrayListExtra("acciones");
                    if (acciones != null) {
                        // --- LÓGICA DE REINICIO SEMANAL ---
                        // Si ya tenemos 7 o más registros, es hora de reiniciar.
                        if (registros.size() >= 7) {
                            registros.clear(); // Limpia la lista de la semana anterior.
                            Toast.makeText(this, "¡Ha pasado una semana! Resumen reiniciado.", Toast.LENGTH_LONG).show();
                        }
                        int diaActual = registros.size() + 1;
                        Toast.makeText(this, "Día " + diaActual + " registrado.", Toast.LENGTH_SHORT).show();

                        // Crea el nuevo registro para el día actual.
                        RegistroDiario nuevo = new RegistroDiario(LocalDate.now(), karma);
                        nuevo.seleccionarAcciones(acciones);
                        nuevo.calcularPuntos();
                        registros.add(nuevo); // Añade el nuevo registro a la lista (limpia o no).

                        // Guarda la lista actualizada y refresca la pantalla.
                        GestorSostenibilidad.guardarRegistros(this, registros);
                        generarResumenSemanal();
                    }
                }
            });

        // Carga los registros guardados.
        registros = GestorSostenibilidad.cargarRegistros(this);
        if (registros.isEmpty()) {
            karma = new NivelKarma();

            registros = new ArrayList<>();
            inicializarDatosPrueba();
        } else {
            // Recupera el karma del último registro para mantener el nivel.
            karma = registros.get(registros.size() - 1).getKarma();
        }

        // Genera el resumen con los datos cargados.
        generarResumenSemanal();

        // Configura el botón para lanzar la actividad de registro.
        btnRegistrar.setOnClickListener(v -> {
            Intent intent = new Intent(this, RegistroSostenibilidadActivity.class);
            registroSostenibilidadLauncher.launch(intent);
        });

        btnBack.setOnClickListener(v -> finish());
    }

    public void inicializarDatosPrueba() {
        RegistroDiario r1 = new RegistroDiario(LocalDate.of(2025, 1, 17), karma);
        r1.seleccionarAcciones(new ArrayList<>(Arrays.asList(1,2)));
        r1.calcularPuntos();
        registros.add(r1);

        RegistroDiario r2 = new RegistroDiario(LocalDate.of(2025, 1, 18), karma);
        r2.seleccionarAcciones(new ArrayList<>(Arrays.asList(1,3)));
        r2.calcularPuntos();
        registros.add(r2);


    }

    /**
     * Vincula las vistas del XML con las variables de la clase.
     */
    private void inicializarComponentes() {
        tvRangoFechas = findViewById(R.id.tvRangoFechas);
        tvDiasAlMenosUna = findViewById(R.id.tvDiasAlMenosUna);
        tvDiasCompletos = findViewById(R.id.tvDiasCompletos);
        tvVecesTransporte = findViewById(R.id.tvVecesTransporte);
        tvLogroTransporte = findViewById(R.id.tvLogroTransporte);
        tvVecesImpresiones = findViewById(R.id.tvVecesImpresiones);
        tvLogroImpresiones = findViewById(R.id.tvLogroImpresiones);
        tvVecesEnvases = findViewById(R.id.tvVecesEnvases);
        tvLogroEnvases = findViewById(R.id.tvLogroEnvases);
        tvVecesMateriales = findViewById(R.id.tvVecesMateriales);
        tvLogroMateriales = findViewById(R.id.tvLogroMateriales);
        btnRegistrar = findViewById(R.id.btnRegistrarAcciones);
        btnBack = findViewById(R.id.btnBack);
    }

    /**
     * Orquesta el cálculo y la actualización de toda la pantalla de resumen.
     */
    public void generarResumenSemanal() {
        editarFecha(); // Establece el rango de la semana actual.

        // Variables para almacenar los conteos de la semana.
        int[] conteoAcciones = new int[4]; // Un contador para cada tipo de acción.
        int diasConAlMenosUnaAccion = 0;
        int diasConTodasLasAcciones = 0;

        // Filtra los registros para obtener solo los de la semana actual.
        for (RegistroDiario r : registros) {
            if (!r.getFecha().isBefore(lunes) && !r.getFecha().isAfter(domingo)) {
                if (!r.getAcciones().isEmpty()) {
                    diasConAlMenosUnaAccion++;
                }
                if (r.getAcciones().size() == 4) {
                    diasConTodasLasAcciones++;
                }
                for (Acciones a : r.getAcciones()) {
                    conteoAcciones[a.ordinal()]++;
                }
            }
        }


        llenarTabla(conteoAcciones);
        llenarAnalisis(diasConAlMenosUnaAccion, diasConTodasLasAcciones);
    }

    /**
     * Calcula y muestra el rango de fechas para la semana actual.
     */
    private void editarFecha() {
        LocalDate hoy = LocalDate.now();
        this.lunes = hoy.minusDays(hoy.getDayOfWeek().getValue() - 1);
        this.domingo = lunes.plusDays(6);
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        tvRangoFechas.setText(String.format("(%s - %s)", lunes.format(formatter), domingo.format(formatter)));
    }

    /**
     * Actualiza la sección "Análisis Ecológico" con los datos calculados.
     */
    private void llenarAnalisis(int diasConAcciones, int diasCompletos) {
        double porcentajeConAcciones = (diasConAcciones / 7.0) * 100;
        double porcentajeCompletos = (diasCompletos / 7.0) * 100;

        tvDiasAlMenosUna.setText(String.format(Locale.getDefault(), "Días con al menos 1 acción sostenible: %d de 7 (%.0f%%)", diasConAcciones, porcentajeConAcciones));
        tvDiasCompletos.setText(String.format(Locale.getDefault(), "Días con las 4 acciones completas: %d de 7 (%.0f%%)", diasCompletos, porcentajeCompletos));
    }

    /**
     * Actualiza la tabla "Frecuencia de Acciones" con los datos calculados.
     */
    private void llenarTabla(int[] conteoAcciones) {
        setVeces(tvVecesTransporte, tvLogroTransporte, conteoAcciones[Acciones.TRANSPORTE_SOSTENIBLE.ordinal()]);
        setVeces(tvVecesImpresiones, tvLogroImpresiones, conteoAcciones[Acciones.NO_IMPRESIONES.ordinal()]);
        setVeces(tvVecesEnvases, tvLogroEnvases, conteoAcciones[Acciones.NO_ENVASES_DESCARTABLES.ordinal()]);
        setVeces(tvVecesMateriales, tvLogroMateriales, conteoAcciones[Acciones.RECICLAJE.ordinal()]);
    }

    /**
     * Asigna el texto y el estilo de "Logro" basado en la cantidad de veces que se realizó una acción.
     */
    private void setVeces(TextView tvVeces, TextView tvLogro, int veces) {
        tvVeces.setText(String.format(Locale.getDefault(), "%d / 7", veces));

        if (veces == 7) {
            logroExcelente(tvLogro);
        } else if (veces >= 5) {
            logroMuyBien(tvLogro);
        } else if (veces >= 1) {
            logroNecesitaMejorar(tvLogro);
        } else {
            logroPendiente(tvLogro);
        }
    }

    // --- Métodos de ayuda para cambiar el estilo de los logros ---

    private void logroPendiente(TextView tvLogro) {
        tvLogro.setText("Pendiente");
        tvLogro.setBackgroundResource(R.drawable.badge_background_pending);
    }

    private void logroExcelente(TextView tvLogro) {
        tvLogro.setText("Excelente");
        tvLogro.setBackgroundResource(R.drawable.badge_background_green);
    }

    private void logroMuyBien(TextView tvLogro) {
        tvLogro.setText("Muy Bien");
        tvLogro.setBackgroundResource(R.drawable.badge_background_green);
    }

    private void logroNecesitaMejorar(TextView tvLogro) {
        tvLogro.setText("Necesita Mejorar");
        tvLogro.setBackgroundResource(R.drawable.badge_background_orange);
    }
}
