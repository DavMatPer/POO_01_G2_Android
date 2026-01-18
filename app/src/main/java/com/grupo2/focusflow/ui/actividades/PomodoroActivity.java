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
import androidx.core.content.ContextCompat;

import com.grupo2.focusflow.R;
import com.grupo2.focusflow.modelo.gestoractividad.GestorActividades;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Academico;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Actividad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.sesion.SesionTrabajo;
import com.grupo2.focusflow.modelo.gestoractividad.enfoque.Pomodoro;

import java.time.LocalDate;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

/**
 * Actividad que gestiona la interfaz y la lógica de la técnica Pomodoro.
 * Controla un temporizador para ciclos de trabajo y descanso, y registra las sesiones.
 */
public class PomodoroActivity extends AppCompatActivity {

    // --- Componentes de la UI ---
    private TextView tvTimer, tvTecnica, tvActividad;
    private Button btnIniciar, btnPausar, btnReiniciar;
    private Button btnAdd1, btnAdd5, btnAdd10; // Botones para añadir tiempo

    // --- Lógica y Datos ---
    private Actividad actividad;
    private GestorActividades gestor;
    private Pomodoro pomodoro;
    private CountDownTimer countDownTimer;

    // --- Variables de Estado ---
    private long timeLeftInMillis; // Tiempo restante en milisegundos
    private boolean isTimerRunning = false; // Indica si el temporizador está activo
    private boolean isBreak = false; // Indica si estamos en un período de descanso
    private int cycleCount = 0; // Contador de ciclos de trabajo completados

    /**
     * Método principal que se ejecuta al crear la actividad.
     * @param savedInstanceState Estado guardado de la instancia anterior.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pomodoro); // Usa el layout que creamos

        // Inicializa los componentes de negocio (lógica)
        gestor = GestorActividades.getInstance(this);
        pomodoro = new Pomodoro();
        actividad = (Actividad) getIntent().getSerializableExtra("ACTIVIDAD");

        // Configura la interfaz de usuario y los listeners de los botones
        inicializarComponentes();
        setupInitialUI();
        setupListeners();

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                // Si el temporizador esta corriendo, muestra un mensaje y no sucede nada más
                if (isTimerRunning) {
                    Toast.makeText(PomodoroActivity.this, "El temporizador está activo. Usa los botones para detener la sesión.", Toast.LENGTH_SHORT).show();
                    // Al no llamar a super.onBackPressed(), bloqueamos la acción de retroceder.
                } else {
                    // Si el temporizador no está activo, permite el comportamiento normal.
                    finish();
                }
            }
        });
    }

    /**
     * Vincula las vistas del layout XML con las variables de la clase.
     * Es crucial que los IDs en el XML coincidan con los usados aquí.
     */
    private void inicializarComponentes() {
        tvTimer = findViewById(R.id.tv_timer);
        tvTecnica = findViewById(R.id.tv_enfoque_tecnica);
        tvActividad = findViewById(R.id.tv_enfoque_actividad);
        btnIniciar = findViewById(R.id.btn_iniciar);
        btnPausar = findViewById(R.id.btn_pausar);
        btnReiniciar = findViewById(R.id.btn_reiniciar);

        // IDs corregidos para los botones de añadir tiempo.
        // Asegúrate de que tu XML tiene estos IDs.
        btnAdd1 = findViewById(R.id.btnAdd1);
        btnAdd5 = findViewById(R.id.btnAdd5);
        btnAdd10 = findViewById(R.id.btnAdd10);
    }

    /**
     * Establece el estado visual inicial de la pantalla antes de que el usuario interactúe.
     */
    private void setupInitialUI() {
        if (actividad != null) {
            tvActividad.setText("Actividad: " + actividad.getNombre());
        }
        tvTecnica.setText("Técnica: " + pomodoro.getNombre());

        // El tiempo inicial es la duración de una sesión de trabajo estándar.
        timeLeftInMillis = pomodoro.getWorkDuration();
        updateTimerText();

        // Al inicio, solo el botón "Iniciar" es visible.
        btnPausar.setVisibility(View.GONE);
        btnReiniciar.setVisibility(View.GONE);
    }

    /**
     * Asigna los listeners (detectores de clics) a todos los botones interactivos.
     */
    private void setupListeners() {
        btnIniciar.setOnClickListener(v -> startInitialTimer());

        btnPausar.setOnClickListener(v -> {
            // Este botón alterna entre pausar y reanudar.
            if (isTimerRunning) {
                pauseTimer();
            } else {
                resumeTimer();
            }
        });

        btnReiniciar.setOnClickListener(v -> {
            // Este botón alterna entre reiniciar y detener.
            if (isBreak) {
                // Durante un descanso, muestra un diálogo de confirmación.
                showStopBreakConfirmationDialog();
            } else {
                // Durante el trabajo, el botón reinicia el temporizador de trabajo.
                resetTimer();
            }
        });

        // Listeners para los botones de incremento de tiempo.
        btnAdd1.setOnClickListener(v -> addTime(TimeUnit.MINUTES.toMillis(1)));
        btnAdd5.setOnClickListener(v -> addTime(TimeUnit.MINUTES.toMillis(5)));
        btnAdd10.setOnClickListener(v -> addTime(TimeUnit.MINUTES.toMillis(10)));
    }

    /**
     * Inicia un nuevo temporizador (CountDownTimer) con una duración específica.
     * @param duration La duración en milisegundos para este ciclo del temporizador.
     */
    private void startTimer(long duration) {
        timeLeftInMillis = duration;
        countDownTimer = new CountDownTimer(timeLeftInMillis, 1000) { // El segundo parámetro es el intervalo (1 segundo).
            @Override
            public void onTick(long millisUntilFinished) {
                // Este método se llama cada segundo.
                timeLeftInMillis = millisUntilFinished;
                updateTimerText(); // Actualiza el texto del reloj en la UI.
            }

            @Override
            public void onFinish() {
                // Este método se llama cuando el temporizador llega a cero.
                isTimerRunning = false;
                timerFinished(); // Ejecuta la lógica de finalización de ciclo.
            }
        }.start();

        isTimerRunning = true;
        updateButtons(); // Actualiza la visibilidad y texto de los botones.
    }

    /**
     * Lógica que se ejecuta cuando el temporizador llega a cero.
     * Decide si iniciar un descanso, mostrar el diálogo de finalización o volver al modo de trabajo.
     */
    private void timerFinished() {
        if (!isBreak) {
            // --- Finalizó un ciclo de TRABAJO ---
            cycleCount++;
            registrarSesionTrabajo(pomodoro.getWorkDuration());

            if (cycleCount >= pomodoro.getCyclesBeforeLongBreak()) {
                // Si se completaron los 4 ciclos, muestra el diálogo de felicitación.
                showCompletionDialog(true);
            } else {
                // Si no, inicia un descanso corto.
                isBreak = true;
                startTimer(pomodoro.getShortBreakDuration());
                updateUiForBreak(true); // Cambia la UI al modo descanso.
            }
        } else {
            // --- Finalizó un ciclo de DESCANSO ---
            isBreak = false;
            startTimer(pomodoro.getWorkDuration()); // Inicia un nuevo ciclo de trabajo
            updateUiForBreak(false); // Cambia la UI al modo trabajo.
        }
    }

    /**
     * Inicia el primer ciclo de trabajo del Pomodoro. Es un método de conveniencia.
     */
    private void startInitialTimer() {
        isBreak = false;
        startTimer(pomodoro.getWorkDuration());
    }

    /**
     * Pausa el temporizador si está en ejecución. Cancela el CountDownTimer actual.
     */
    private void pauseTimer() {
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        isTimerRunning = false;
        updateButtons();
    }

    /**
     * Reanuda el temporizador desde el tiempo en que fue pausado.
     * Inicia un nuevo CountDownTimer con el tiempo restante.
     */
    private void resumeTimer() {
        startTimer(timeLeftInMillis);
    }

    /**
     * Reinicia el temporizador al valor por defecto (trabajo o descanso).
     * No reanuda, simplemente resetea el valor en la pantalla.
     */
    private void resetTimer() {
        pauseTimer(); // Detiene el timer actual.
        // Establece el tiempo de reinicio según si estábamos en descanso o trabajo.
        timeLeftInMillis = isBreak ? pomodoro.getShortBreakDuration() : pomodoro.getWorkDuration();
        updateTimerText();
        updateButtons();
        // El timer está pausado, esperando a que el usuario presione "Reanudar".
    }

    /**
     * Añade tiempo al temporizador actual sin interrumpir el flujo.
     * La clave es pausar, recalcular el tiempo y reanudar.
     * @param millisToAdd Milisegundos que se añadirán al tiempo restante.
     */
    private void addTime(long millisToAdd) {
        boolean wasRunning = isTimerRunning;
        if (isTimerRunning) {
            pauseTimer(); // Pausa para evitar inconsistencias.
        }
        timeLeftInMillis += millisToAdd;
        updateTimerText(); // Muestra el nuevo tiempo inmediatamente.
        if (wasRunning) {
            resumeTimer(); // Reanuda si estaba en ejecución.
        }
    }

    /**
     * Actualiza el TextView del temporizador para mostrar el tiempo en formato MM:SS.
     */
    private void updateTimerText() {
        long minutes = TimeUnit.MILLISECONDS.toMinutes(timeLeftInMillis);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(timeLeftInMillis) - TimeUnit.MINUTES.toSeconds(minutes);
        String timeFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        tvTimer.setText(timeFormatted);
    }

    /**
     * Actualiza la visibilidad y el texto de los botones de control (Iniciar, Pausar, Reiniciar)
     * según el estado actual del temporizador.
     */
    private void updateButtons() {
        // Estado inicial (antes de presionar "Iniciar" por primera vez)
        if (!isTimerRunning && timeLeftInMillis >= pomodoro.getWorkDuration()) {
            btnIniciar.setVisibility(View.VISIBLE);
            btnPausar.setVisibility(View.GONE);
            btnReiniciar.setVisibility(View.GONE);
        } else { // El temporizador ya ha comenzado o está en pausa.
            btnIniciar.setVisibility(View.GONE);
            btnPausar.setVisibility(View.VISIBLE);
            btnReiniciar.setVisibility(View.VISIBLE);
        }

        // Cambia el texto del botón de pausa/reanudar.
        if (isTimerRunning) {
            btnPausar.setText("Pausar");
        } else {
            btnPausar.setText("Reanudar");
        }
    }

    /**
     * Cambia la interfaz para reflejar si es un período de trabajo o de descanso.
     * Principalmente cambia el texto del título y el botón "Reiniciar/Detener".
     * @param isBreakState Verdadero si se debe entrar en modo descanso, falso para modo trabajo.
     */
    private void updateUiForBreak(boolean isBreakState) {
        this.isBreak = isBreakState;
        if (isBreak) {
            tvTecnica.setText("Técnica: Descanso");
            btnReiniciar.setText("Detener"); // El botón ahora cierra la actividad.
            btnReiniciar.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_red_dark));
        } else {
            tvTecnica.setText("Técnica: " + pomodoro.getNombre());
            btnReiniciar.setText("Reiniciar"); // El botón ahora reinicia el ciclo.
            btnReiniciar.setBackgroundColor(ContextCompat.getColor(this, android.R.color.holo_orange_light));
        }
    }

    /**
     * Crea y guarda una nueva SesionTrabajo en la actividad actual a través del gestor.
     * Solo funciona si la actividad es de tipo Academico para poder registrar sesiones.
     * @param duration Duración de la sesión de trabajo completada en milisegundos.
     */
    private void registrarSesionTrabajo(long duration) {
        if (actividad instanceof Academico) {
            long minutesWorked = TimeUnit.MILLISECONDS.toMinutes(duration);
            if (minutesWorked > 0) {
                SesionTrabajo sesion = new SesionTrabajo(LocalDate.now(), pomodoro.getNombre(), (int) minutesWorked);
                for (Actividad act : gestor.getListaActividades(this)) {
                    if (act.getId() == actividad.getId()) {
                        ((Academico) act).registrarSesion(sesion);
                        break;
                    }
                }
                gestor.guardarCambios(this);
                Toast.makeText(this, "Sesión guardada con éxito", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /**
     * Muestra un diálogo de felicitación al completar ciclos.
     * @param isFullCompletion Verdadero si se completaron los 4 ciclos, falso si se detuvo antes.
     */
    private void showCompletionDialog(boolean isFullCompletion) {
        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_completion, null);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_bg);
        }

        TextView dialogMessage = dialogView.findViewById(R.id.dialog_message_completion);
        Button btnContinue = dialogView.findViewById(R.id.btn_dialog_continue);

        if (isFullCompletion) {
            dialogMessage.setText("Has completado 4 ciclos Pomodoro. ¡Es hora de un descanso más largo!");
        } else {
            dialogMessage.setText("¡Buen trabajo! Has completado " + cycleCount + " ciclo(s) Pomodoro.");
        }

        btnContinue.setOnClickListener(v -> {
            dialog.dismiss();
            Intent intent = new Intent(PomodoroActivity.this, GestionActividadesActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        dialog.setCancelable(false);
        dialog.show();
    }

    /**
     * Muestra un diálogo de confirmación para detener la sesión durante un descanso.
     */
    private void showStopBreakConfirmationDialog() {
        pauseTimer(); // Pausa el tiempo mientras el diálogo está visible

        View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_confirm, null);
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(dialogView);
        final AlertDialog dialog = builder.create();

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_bg);
        }

        TextView dialogMessage = dialogView.findViewById(R.id.dialog_message);
        Button btnYes = dialogView.findViewById(R.id.btn_dialog_yes);
        Button btnNo = dialogView.findViewById(R.id.btn_dialog_no);

        dialogMessage.setText("¿Estás seguro de que deseas detener el descanso?");

        btnYes.setOnClickListener(v -> {
            dialog.dismiss();
            showCompletionDialog(false); // Muestra el diálogo de finalización temprana
        });

        btnNo.setOnClickListener(v -> {
            dialog.dismiss();
            resumeTimer(); // Reanuda el temporizador del descanso
        });

        dialog.setOnCancelListener(d -> resumeTimer()); // Si se cierra, también se reanuda

        dialog.show();
    }

    /**
     * Se llama cuando la actividad está a punto de ser detenida.
     * Es crucial para limpiar recursos como el temporizador.
     */
    @Override
    protected void onStop() {
        super.onStop();
        // Asegura que el temporizador se cancele si la actividad se detiene
        // para evitar fugas de memoria o comportamiento inesperado en segundo plano.
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }


}
