package com.grupo2.focusflow.ui.actividades;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.grupo2.focusflow.R;
import com.grupo2.focusflow.modelo.gestoractividad.GestorActividades;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Academico;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Actividad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.sesion.SesionTrabajo;
import com.grupo2.focusflow.modelo.gestoractividad.enfoque.Deepwork;

import java.time.LocalDate;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Actividad para gestionar una sesión de Deep Work.
 * Permite al usuario seleccionar una duración, iniciar un temporizador, pausar,
 * reanudar y finalizar la sesión de trabajo de forma controlada.
 */
public class DeepworkActivity extends AppCompatActivity {

    // --- Componentes de la UI ---
    private Button btnIniciar, btnPausar, btnFinalizar, btn45, btn60, btn90, btnAdd1, btnAdd5, btnAdd10;
    private TextView tvTimer, tvEnfoqueTecnica, tvEnfoqueActividad;
    private MaterialButtonToggleGroup toggleButtonGroupInitial, toggleButtonGroupAdd;

    // --- Lógica y Datos ---
    private Deepwork deepwork;
    private Actividad act;
    private GestorActividades gestor;
    private CountDownTimer countDownTimer;

    // --- Variables de Estado ---
    private long timeLeftInMillis;      // Tiempo restante en el temporizador
    private long totalDurationInMillis; // Duración total seleccionada para la sesión
    private boolean isTimerRunning = false; // ¿Está el temporizador corriendo?


    /**
     * Se ejecuta al crear la actividad. Configura la vista inicial y los componentes.
     * @param savedInstanceState Estado previamente guardado.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_deepwork2);

        // Inicialización de componentes lógicos y de UI
        inicializarComponentes();
        act = (Actividad) getIntent().getSerializableExtra("ACTIVIDAD");
        gestor = GestorActividades.getInstance(this);
        deepwork = new Deepwork(1); // Inicializa con un valor por defecto

        // Configuración inicial de la UI
        setupInitialUI();
        setupListeners();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Si el temporizador está corriendo, muestra un mensaje y no hagas nada.
                if (isTimerRunning ) {
                    Toast.makeText(DeepworkActivity.this, "El temporizador está activo. Usa 'Finalizar' para salir.", Toast.LENGTH_SHORT).show();
                    // No se llama a super.onBackPressed() para bloquear la salida.
                } else {
                    // Permite salir si el temporizador está pausado o no ha comenzado.
                    finish();
                }
            }
        });
    }

    /**
     * Vincula las vistas del XML con las variables de la clase.
     */
    private void inicializarComponentes() {
        btnIniciar = findViewById(R.id.btn_iniciar);
        btnPausar = findViewById(R.id.btn_pausar);
        btnFinalizar = findViewById(R.id.btn_finalizar);
        btn45 = findViewById(R.id.btn45);
        btn60 = findViewById(R.id.btn60);
        btn90 = findViewById(R.id.btn90);
        btnAdd1 = findViewById(R.id.btnAdd1);
        btnAdd5 = findViewById(R.id.btnAdd5);
        btnAdd10 = findViewById(R.id.btnAdd10);

        tvTimer = findViewById(R.id.tv_timer);
        tvEnfoqueTecnica = findViewById(R.id.tv_enfoque_tecnica);
        tvEnfoqueActividad = findViewById(R.id.tv_enfoque_actividad);

        toggleButtonGroupInitial = findViewById(R.id.toggle_button_group_initial);
        toggleButtonGroupAdd = findViewById(R.id.toggle_button_group_add);
    }

    /**
     * Configura el estado inicial de la interfaz de usuario.
     */
    private void setupInitialUI() {
        if (act != null) {
            tvEnfoqueActividad.setText(act.getNombre());
        }
        tvEnfoqueTecnica.setText("Técnica Deep Work");
        // Selecciona 45 minutos por defecto y actualiza la UI
        selectTime(45);
        updateButtons();
    }

    /**
     * Asigna los listeners (eventos de clic) a todos los botones.
     */
    private void setupListeners() {
        btnIniciar.setOnClickListener(v -> startInitialTimer());

        btnPausar.setOnClickListener(v -> {
            if (isTimerRunning) {
                pauseTimer();
            } else {
                resumeTimer();
            }
        });

        // Al finalizar, muestra un diálogo de confirmación
        btnFinalizar.setOnClickListener(v -> showConfirmationDialog());

        // Listeners para seleccionar el tiempo inicial
        btn45.setOnClickListener(v -> {
            selectTime(1);
            cambiarColoresSeleccionTiempo(btn45);
        });
        btn60.setOnClickListener(v -> {
            selectTime(2);
            cambiarColoresSeleccionTiempo(btn60);
        });
        btn90.setOnClickListener(v -> {
            selectTime(3);
            cambiarColoresSeleccionTiempo(btn90);
        });
        // Listeners para añadir tiempo mientras el temporizador corre
        btnAdd1.setOnClickListener(v -> {
            addTime(TimeUnit.MINUTES.toMillis(1));
        });
        btnAdd5.setOnClickListener(v -> {
            addTime(TimeUnit.MINUTES.toMillis(5));
        });
        btnAdd10.setOnClickListener(v -> {
            addTime(TimeUnit.MINUTES.toMillis(10));
        });
    }

    /**
     * Inicia el temporizador (CountDownTimer) con una duración específica.
     * @param duration La duración en milisegundos para el temporizador.
     */
    private void startTimer(long duration) {
        timeLeftInMillis = duration;
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                timeLeftInMillis = millisUntilFinished;
                updateTimerText();
            }

            @Override
            public void onFinish() {
                isTimerRunning = false;
                timerFinished();
            }
        }.start();

        isTimerRunning = true;
        updateButtons();
    }

    /**
     * Inicia el primer ciclo de trabajo del Deep Work.
     */
    private void startInitialTimer() {
        // Usa la duración total que fue seleccionada por el usuario
        startTimer(totalDurationInMillis);
    }

    /**
     * Pausa el temporizador si está en ejecución.
     */
    private void pauseTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isTimerRunning = false;
        updateButtons();
    }

    /**
     * Reanuda el temporizador desde donde fue pausado.
     */
    private void resumeTimer() {
        startTimer(timeLeftInMillis);
    }

    /**
     * Añade tiempo extra al temporizador.
     * @param millisToAdd Milisegundos a añadir.
     */
    private void addTime(long millisToAdd) {
        boolean wasRunning = isTimerRunning;
        if (wasRunning) {
            pauseTimer();
        }
        timeLeftInMillis += millisToAdd;
        totalDurationInMillis += millisToAdd; // También actualiza la duración total
        updateTimerText();
        if (wasRunning) {
            resumeTimer();
        }
    }

    /**
     * Lógica que se ejecuta cuando el temporizador finaliza de forma natural.
     * Guarda una sesión con la duración completa.
     */
    private void timerFinished() {
        // Guarda la sesión con la duración total planificada
        registrarSesionTrabajo(totalDurationInMillis);
        showCompletionDialog(true); // Muestra diálogo de finalización completa
    }

    /**
     * Lógica que se ejecuta cuando el usuario fuerza la finalización.
     * Guarda una sesión con el tiempo efectivamente trabajado.
     */
    private void forceEndTimer() {
        pauseTimer();
        // Calcula el tiempo trabajado restando el tiempo que quedaba a la duración total
        long workedMillis = totalDurationInMillis - timeLeftInMillis;
        registrarSesionTrabajo(workedMillis);
        showCompletionDialog(false); // Muestra diálogo de finalización forzada
    }

    /**
     * Actualiza la visibilidad y el texto de los botones según el estado del temporizador.
     */
    private void updateButtons() {
        boolean timerHasStarted = totalDurationInMillis != timeLeftInMillis;

        if (!timerHasStarted && !isTimerRunning) {
            // Estado inicial: solo se ven los botones de selección de tiempo y "Iniciar"
            toggleButtonGroupInitial.setVisibility(View.VISIBLE);
            toggleButtonGroupAdd.setVisibility(View.GONE);
            btnIniciar.setVisibility(View.VISIBLE);
            btnPausar.setVisibility(View.GONE);
            btnFinalizar.setVisibility(View.GONE);
        } else {
            // Estado en ejecución o pausado: se ven los botones de añadir tiempo y los de control
            toggleButtonGroupInitial.setVisibility(View.GONE);
            toggleButtonGroupAdd.setVisibility(View.VISIBLE);
            btnIniciar.setVisibility(View.GONE);
            btnPausar.setVisibility(View.VISIBLE);
            btnFinalizar.setVisibility(View.VISIBLE);
        }

        // Cambia el texto del botón "Pausar" a "Reanudar" si el timer no está corriendo
        if (isTimerRunning) {
            btnPausar.setText("Pausar");
        } else {
            btnPausar.setText("Reanudar");
        }
    }

    /**
     * Muestra el diálogo de felicitación personalizado.
     * @param completed Si el ciclo se completó naturalmente o fue forzado.
     */
    private void showCompletionDialog(boolean completed) {
        // Infla la vista personalizada
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_completion, null);

        // Crea el AlertDialog con la vista personalizada
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();

        // Asigna el fondo con bordes redondeados
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_bg);
        }

        // Obtiene las referencias a los componentes del diálogo
        TextView dialogMessage = dialogView.findViewById(R.id.dialog_message_completion);
        Button btnContinue = dialogView.findViewById(R.id.btn_dialog_continue);

        // Personaliza el mensaje
        if (completed) {
            dialogMessage.setText("Has completado todo el Deep Work. ¡Es hora de un descanso!");
        } else {
            long minutesWorked = TimeUnit.MILLISECONDS.toMinutes(totalDurationInMillis - timeLeftInMillis);
            dialogMessage.setText("¡Buen trabajo! Has completado " + minutesWorked + " minutos de trabajo enfocado.");
        }

        // Configura el botón para volver al gestor
        btnContinue.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(DeepworkActivity.this, GestionActividadesActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish(); // Cierra la actividad actual
        });

        dialog.setCancelable(false);
        dialog.show();
    }

    /**
     * Muestra un diálogo de confirmación antes de finalizar la sesión.
     */
    private void showConfirmationDialog() {
        pauseTimer(); // Pausa el tiempo mientras el diálogo está visible

        // Infla la vista personalizada
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_confirm, null);

        // Crea el AlertDialog con la vista personalizada
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();

        // Asigna el fondo con bordes redondeados
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_bg);
        }

        // Obtiene las referencias a los componentes del diálogo
        TextView dialogMessage = dialogView.findViewById(R.id.dialog_message);
        Button btnYes = dialogView.findViewById(R.id.btn_dialog_yes);
        Button btnNo = dialogView.findViewById(R.id.btn_dialog_no);

        // Personaliza el mensaje
        dialogMessage.setText("¿Estás seguro de que deseas finalizar la sesión de Deep Work?");

        // Configura los botones
        btnYes.setOnClickListener(v -> {
            dialog.dismiss();
            forceEndTimer(); // Si confirma, finaliza y guarda el progreso
        });

        btnNo.setOnClickListener(v -> {
            dialog.dismiss();
            resumeTimer(); // Si cancela, reanuda el temporizador
        });

        dialog.setOnCancelListener(d -> resumeTimer()); // Si cierra el diálogo, también reanuda

        dialog.show();
    }

    /**
     * Selecciona la duración del temporizador y actualiza la UI.
     * @param minutes Duración en minutos.
     */
    private void selectTime(int minutes) {
        // Solo permite cambiar el tiempo si el temporizador no ha comenzado
        if (!isTimerRunning && (totalDurationInMillis == timeLeftInMillis || totalDurationInMillis == 0)) {
            deepwork.setWork_minutes(minutes);
            totalDurationInMillis = deepwork.getWorkDuration();
            timeLeftInMillis = totalDurationInMillis;
            updateTimerText();
        }
    }

    /**
     * Actualiza el texto del temporizador en la pantalla en formato MM:SS.
     */
    private void updateTimerText() {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(timeLeftInMillis);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(timeLeftInMillis) - TimeUnit.MINUTES.toSeconds(minutes);
        String timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        tvTimer.setText(timeFormatted);
    }

    /**
     * Guarda la sesión de trabajo en el gestor de actividades.
     * @param durationInMillis Duración de la sesión en milisegundos.
     */
    private void registrarSesionTrabajo(long durationInMillis) {
        if (act instanceof Academico) {
            long minutesWorked = TimeUnit.MILLISECONDS.toMinutes(durationInMillis);
            if (minutesWorked > 0) {
                SesionTrabajo sesion = new SesionTrabajo(LocalDate.now(), deepwork.getNombre(), (int) minutesWorked);
                // Busca la actividad correcta en el gestor y le añade la sesión
                for (Actividad actividad : gestor.getListaActividades(this)) {
                    if (act.getId() == actividad.getId()) {
                        ((Academico) actividad).registrarSesion(sesion);
                        break; // Sale del bucle una vez encontrada
                    }
                }
                gestor.guardarCambios(this);
                Toast.makeText(this, "Sesión de " + minutesWorked + " min guardada", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void cambiarColoresSeleccionTiempo(Button btnNo) {
        int indice;
        Button[] buttonsSeleccion = {btn45,btn60,btn90};
        // buscar el indice del boton
        for (Button button : buttonsSeleccion) {
            if (btnNo.equals(button)) {
                cambiarColorBotonCelesteOscuro(button);
                button.setTextColor(getColor(R.color.white));
            } else {
                cambiarColorBotonCeleste(button);
                button.setTextColor(getColor(R.color.azulAñadirActividad));
            }
        }
    }


    private void cambiarColorBotonCeleste(Button button) {
        button.setBackgroundColor(getColor(R.color.celeste));
    }


    private void cambiarColorBotonCelesteOscuro(Button button) {
        button.setBackgroundColor(getColor(R.color.celeste_oscuro));
    }
    /**
     * Se llama cuando la actividad está a punto de ser detenida.
     * Es crucial para pausar el temporizador y evitar fugas de memoria.
     */
    @Override
    protected void onStop() {
        super.onStop();
        // Pausa el temporizador si la app va a segundo plano
        // para evitar comportamiento inesperado.
        if (isTimerRunning) {
            pauseTimer();
        }
    }
}
