package com.grupo2.focusflow.ui.sostenibilidad;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.grupo2.focusflow.R;
import com.grupo2.focusflow.modelo.sostenibilidad.enums.Acciones;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/**
 * Actividad para que el usuario registre las acciones de sostenibilidad que realizó en el día.
 */
public class RegistroSostenibilidadActivity extends AppCompatActivity {

    // --- Componentes de la UI ---
    private CheckBox cbTransporte, cbImpresiones, cbEnvases, cbMateriales;
    private Button btnGuardar, btnCancelar;
    private TextView tvFecha;

    /**
     * Método principal que se ejecuta al crear la actividad.
     * @param savedInstanceState Estado previamente guardado.
     */
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        /*
        Codigo para validar que ya se realizo el registro y que solo salganlas actividaddes que no se han realizado
        Si ya se realizó todo diria que ya se realizó todo.
         */
        setContentView(R.layout.activity_registro_sostenibilidad);

        // 1. Inicializa los componentes de la UI. Debe ir primero.
        inicializarComponentes();

        // 2. Muestra la fecha actual con un formato legible.
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
        tvFecha.setText(String.format("(%s)", LocalDate.now().format(formatter)));

        // 3. Configura los listeners de los botones.
        configurarListeners();
    }

    /**
     * Vincula las vistas del layout XML con las variables de la clase.
     */
    private void inicializarComponentes() {
        tvFecha = findViewById(R.id.tvFecha);
        cbTransporte = findViewById(R.id.cbTransporte);
        cbImpresiones = findViewById(R.id.cbImpresiones);
        cbEnvases = findViewById(R.id.cbEnvases);
        cbMateriales = findViewById(R.id.cbMateriales);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnCancelar = findViewById(R.id.btnCancelar);
    }

    /**
     * Asigna los listeners (detectores de clics) a los botones de guardar y cancelar.
     */
    private void configurarListeners() {
        btnGuardar.setOnClickListener(v -> {
            ArrayList<Integer> seleccionadas = new ArrayList<>();

            // Recopila las acciones seleccionadas usando el ordinal del enum para más seguridad.
            if (cbTransporte.isChecked()) seleccionadas.add(Acciones.TRANSPORTE_SOSTENIBLE.ordinal());
            if (cbImpresiones.isChecked()) seleccionadas.add(Acciones.NO_IMPRESIONES.ordinal());
            if (cbEnvases.isChecked()) seleccionadas.add(Acciones.NO_ENVASES_DESCARTABLES.ordinal());
            if (cbMateriales.isChecked()) seleccionadas.add(Acciones.RECICLAJE.ordinal());

            // Prepara el Intent para devolver los datos a SostenibilidadActivity.
            Intent resultIntent = new Intent();
            resultIntent.putIntegerArrayListExtra("acciones", seleccionadas);

            // Establece el resultado como OK y adjunta los datos.
            setResult(RESULT_OK, resultIntent);

            // Cierra esta actividad y vuelve a la anterior.
            finish();
        });

        btnCancelar.setOnClickListener(v -> {
            // Si el usuario cancela, simplemente establece el resultado como CANCELADO y cierra.
            setResult(RESULT_CANCELED);
            finish();
        });
    }
}
