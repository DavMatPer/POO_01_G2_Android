package com.grupo2.focusflow.ui.sostenibilidad;

import android.app.TimePickerDialog;
import android.os.Bundle;
import android.widget.EditText;

import androidx.appcompat.app.AppCompatActivity;


import com.google.android.material.button.MaterialButton;
import com.grupo2.focusflow.R;
import com.grupo2.focusflow.utils.RegistroRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class RegistroHidratacionActivity extends AppCompatActivity {

    // Repo de registros
    private RegistroRepository registroRepo;

    // UI
    private EditText etCantidad;
    private EditText etHora;

    // Hora seleccionada (para guardar exactamente lo que el usuario eligió)
    private LocalTime horaSeleccionada = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Conectamos la Activity con activity_registro.xml
        setContentView(R.layout.activity_registro_hidratacion);

        // Inicializamos repo
        registroRepo = new RegistroRepository(this);

        // UI refs
        etCantidad = findViewById(R.id.etCantidad);
        etHora     = findViewById(R.id.etHora);

        // 1) Abrir selector de hora al tocar el campo (para asegurar AM/PM bien)
        etHora.setOnClickListener(v -> abrirTimePicker());

        // Cancelar: vuelve a Main
        MaterialButton btnCancelar = findViewById(R.id.btnCancelarRegistro);
        btnCancelar.setOnClickListener(v -> finish());

        // Guardar: guarda registro y vuelve.
        // (Aquí guardaremos el registro del día)
        MaterialButton btnGuardar = findViewById(R.id.btnGuardarRegistro);
        btnGuardar.setOnClickListener(v -> {
            // 1) Leer cantidad
            String txtCant = etCantidad.getText() != null ? etCantidad.getText().toString().trim() : "";
            if (txtCant.isEmpty()) {
                etCantidad.setError("Ingrese una cantidad");
                return;
            }

            int ml;
            try {
                ml = Integer.parseInt(txtCant);
            } catch (NumberFormatException e) {
                etCantidad.setError("Debe ser un número");
                return;
            }

            if (ml <= 0) {
                etCantidad.setError("Debe ser mayor que 0");
                return;
            }

            // 2) Hora: si el usuario no la eligió, error (según tu requisito: el usuario pone la hora)
            if (horaSeleccionada == null) {
                etHora.setError("Seleccione la hora");
                return;
            }

            // 3) Guardar el registro en el archivo (fecha de hoy)
            registroRepo.addRegistro(LocalDate.now(), horaSeleccionada, ml);

            // 4) Devolver RESULT_OK para que Main refresque (porcentaje/total/lista)
            setResult(RESULT_OK);
            finish();
        });
    }

    private void abrirTimePicker() {
        // Hora inicial sugerida: ahora
        LocalTime now = LocalTime.now();
        int hour = now.getHour();
        int minute = now.getMinute();

        // Usamos formato 12h visualmente (AM/PM), pero guardamos LocalTime en 24h
        TimePickerDialog dialog = new TimePickerDialog(
                this,
                (view, h, m) -> {
                    horaSeleccionada = LocalTime.of(h, m);

                    // Mostrar en formato "hh:mm AM/PM"
                    DateTimeFormatter fmt = DateTimeFormatter.ofPattern("hh:mm a", Locale.getDefault());
                    etHora.setText(horaSeleccionada.format(fmt));

                    // Limpiar error si había
                    etHora.setError(null);
                },
                hour,
                minute,
                false // false => formato 12h (AM/PM)
        );

        dialog.show();
    }
}
