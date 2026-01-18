package com.grupo2.focusflow.ui.juego;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.grupo2.focusflow.R;
import com.grupo2.focusflow.modelo.juego.Carta;
import com.grupo2.focusflow.modelo.juego.JuegoMemoria;

public class MemoriaActivity extends AppCompatActivity {
    // Variables de Interfaz (Debe coincidir con el XML)
    private GridLayout gridTablero;
    private TextView txtTiempo, txtMejorTiempo;

    // Variables de Lógica y Estado
    private JuegoMemoria juego;
    private View primeraVistaSeleccionada;
    private int primerIndice = -1;
    private boolean bloqueado = false;

    // Variables para el Tiempo
    private int segundosTranscurridos = 0;
    private Handler timerHandler = new Handler();
    private boolean juegoActivo = false;

    // Emojis sostenibles para evitar problemas de estiramiento de imagen
    private final String[] emojisSostenibles = {"♻️", "🌳", "⚡", "💧", "☀️", "🌬️", "🍃", "🌍"};

    // Hilo que cuenta los segundos
    private Runnable timerRunnable = new Runnable() {
        @Override
        public void run() {
            if (juegoActivo) {
                segundosTranscurridos++;
                txtTiempo.setText("Tiempo: " + segundosTranscurridos + "s");
                timerHandler.postDelayed(this, 1000);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_memoria);

        // 1. Vincular componentes del XML
        gridTablero = findViewById(R.id.gridTablero);
        txtTiempo = findViewById(R.id.txtTiempo);
        txtMejorTiempo = findViewById(R.id.txtMejorTiempo);
        Button btnReiniciar = findViewById(R.id.btnReiniciar);
        Button btnBack = findViewById(R.id.btnBack);

        // 2. Configurar el botón de reinicio
        btnReiniciar.setOnClickListener(v -> reiniciarJuego());
        // 2.1 Connfigurar el botón de volver
        btnBack.setOnClickListener(v -> finish());


        // 3. Cargar récord y empezar
        mostrarMejorTiempo();
        iniciarJuego();
    }

    private void iniciarJuego() {
        // Limpiar el tablero anterior
        gridTablero.removeAllViews();

        // Crear nueva lógica de juego (8 pares)
        int[] datos = {0, 1, 2, 3, 4, 5, 6, 7};
        juego = new JuegoMemoria(datos); //

        // Resetear cronómetro
        segundosTranscurridos = 0;
        txtTiempo.setText("Tiempo: 0s");
        juegoActivo = true;
        timerHandler.removeCallbacks(timerRunnable);
        timerHandler.postDelayed(timerRunnable, 1000);

        // Resetear selección
        primeraVistaSeleccionada = null;
        primerIndice = -1;
        bloqueado = false;

        configurarTableroUI();
    }

    private void configurarTableroUI() {
        for (int i = 0; i < juego.getCartas().size(); i++) {
            // Inflamos la carta desde item_carta.xml
            View vistaCarta = getLayoutInflater().inflate(R.layout.item_carta, gridTablero, false);

            // LayoutParams para que se ajuste 4x4
            GridLayout.LayoutParams params = new GridLayout.LayoutParams();
            params.width = 0;
            params.height = GridLayout.LayoutParams.WRAP_CONTENT;
            params.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1, 1f);
            params.setMargins(8, 8, 8, 8);
            vistaCarta.setLayoutParams(params);

            final int indice = i;
            vistaCarta.setOnClickListener(v -> manejarClic(indice, vistaCarta));
            gridTablero.addView(vistaCarta);
        }
    }

    private void manejarClic(int indice, View vista) {
        Carta carta = juego.getCartas().get(indice); //
        if (bloqueado || carta.isEstaRevelada() || carta.isEstaEmparejada()) return;

        // Mostrar emoji con animación
        String emoji = emojisSostenibles[carta.getImagenResId()];
        ejecutarAnimacion(vista, emoji, true);
        carta.setEstaRevelada(true);

        if (primerIndice == -1) {
            primeraVistaSeleccionada = vista;
            primerIndice = indice;
        } else {
            bloqueado = true;
            verificarPar(indice, vista);
        }
    }

    private void verificarPar(int segundoIndice, View segundaVista) {
        Carta c1 = juego.getCartas().get(primerIndice);
        Carta c2 = juego.getCartas().get(segundoIndice);

        if (c1.getImagenResId() == c2.getImagenResId()) {
            // Son iguales: Marcar como emparejadas para que no se volteen
            c1.setEstaEmparejada(true);
            c2.setEstaEmparejada(true);
            juego.incrementarPares(); //
            resetearSeleccion();

            if (juego.juegoTerminado()) { //
                finalizarJuego();
            }
        } else {
            // No son iguales: Voltear tras 1 segundo
            new Handler().postDelayed(() -> {
                ejecutarAnimacion(primeraVistaSeleccionada, "", false);
                ejecutarAnimacion(segundaVista, "", false);
                c1.setEstaRevelada(false);
                c2.setEstaRevelada(false);
                resetearSeleccion();
            }, 1000);
        }
    }

    private void ejecutarAnimacion(View vista, String emoji, boolean mostrarFrente) {
        TextView txtEmoji = vista.findViewById(R.id.txtEmoji);
        TextView txtReverso = vista.findViewById(R.id.txtReverso);

        Animation flipOut = AnimationUtils.loadAnimation(this, R.anim.card_flip_out); //
        Animation flipIn = AnimationUtils.loadAnimation(this, R.anim.card_flip_in); //

        flipOut.setAnimationListener(new Animation.AnimationListener() {
            @Override
            public void onAnimationEnd(Animation animation) {
                if (mostrarFrente) {
                    txtEmoji.setText(emoji);
                    txtEmoji.setVisibility(View.VISIBLE);
                    txtReverso.setVisibility(View.GONE);
                } else {
                    txtEmoji.setVisibility(View.GONE);
                    txtReverso.setVisibility(View.VISIBLE);
                }
                vista.startAnimation(flipIn);
            }
            @Override public void onAnimationStart(Animation animation) {}
            @Override public void onAnimationRepeat(Animation animation) {}
        });
        vista.startAnimation(flipOut);
    }

    private void finalizarJuego() {
        juegoActivo = false;
        timerHandler.removeCallbacks(timerRunnable);

        // Guardar Mejor Tiempo (Récord)
        SharedPreferences prefs = getSharedPreferences("MemoriaPrefs", MODE_PRIVATE);
        int mejorActual = prefs.getInt("mejor_tiempo", Integer.MAX_VALUE);

        if (segundosTranscurridos < mejorActual) {
            prefs.edit().putInt("mejor_tiempo", segundosTranscurridos).apply();
            Toast.makeText(this, "¡Nuevo Récord! " + segundosTranscurridos + "s", Toast.LENGTH_LONG).show();
            mostrarMejorTiempo();
        } else {
            Toast.makeText(this, "¡Victoria! Tiempo: " + segundosTranscurridos + "s", Toast.LENGTH_LONG).show();
        }
    }

    private void mostrarMejorTiempo() {
        SharedPreferences prefs = getSharedPreferences("MemoriaPrefs", MODE_PRIVATE);
        int mejor = prefs.getInt("mejor_tiempo", -1);
        if (mejor != -1) {
            txtMejorTiempo.setText("Récord: " + mejor + "s");
        } else {
            txtMejorTiempo.setText("Récord: --");
        }
    }

    private void reiniciarJuego() {
        iniciarJuego();
    }

    private void resetearSeleccion() {
        primeraVistaSeleccionada = null;
        primerIndice = -1;
        bloqueado = false;
    }

    @Override
    protected void onPause() {
        super.onPause();
        juegoActivo = false;
        timerHandler.removeCallbacks(timerRunnable);
    }
}