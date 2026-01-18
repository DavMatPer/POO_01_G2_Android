package com.grupo2.focusflow.ui.hidratación;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.grupo2.focusflow.R;
import com.grupo2.focusflow.utils.MetaRepository;

import java.time.LocalDate;

public class MetaActivity extends AppCompatActivity {

    // Repositorio para meta
    private MetaRepository metaRepo;

    // UI
    private TextView tvMetaActual;
    private EditText etNuevaMeta;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Conectamos la Activity con activity_meta.xml
        setContentView(R.layout.activity_meta);

        // Inicializamos repositorio
        metaRepo = new MetaRepository(this);

        // Referencias UI
        tvMetaActual = findViewById(R.id.tvMetaActual);
        etNuevaMeta  = findViewById(R.id.etNuevaMeta);

        // 1) Mostrar meta actual (de HOY, heredada si no existe meta hoy)
        int metaActual = metaRepo.getMetaHoy();
        tvMetaActual.setText(metaActual + " ml");

        // Botón Cancelar: vuelve a la pantalla anterior (Main)
        MaterialButton btnCancelar = findViewById(R.id.btnCancelarMeta);
        btnCancelar.setOnClickListener(v -> finish());

        // Botón Guardar: guarda meta y vuelve.
        // (Aquí guardamos la meta en almacenamiento interno)
        MaterialButton btnGuardar = findViewById(R.id.btnGuardarMeta);
        btnGuardar.setOnClickListener(v -> {
            // 1) Leer la nueva meta
            String texto = etNuevaMeta.getText() != null ? etNuevaMeta.getText().toString().trim() : "";

            // 2) Validación básica
            if (texto.isEmpty()) {
                etNuevaMeta.setError("Ingrese una meta");
                return;
            }

            int nuevaMeta;
            try {
                nuevaMeta = Integer.parseInt(texto);
            } catch (NumberFormatException e) {
                etNuevaMeta.setError("Debe ser un número");
                return;
            }

            if (nuevaMeta <= 0) {
                etNuevaMeta.setError("Debe ser mayor que 0");
                return;
            }

            // 3) Guardar (se reescribe si ya había meta hoy)
            metaRepo.setMeta(LocalDate.now(), nuevaMeta);

            // 4) Devolver RESULT_OK para que Main refresque (aunque tú ya refrescas igual)
            setResult(RESULT_OK);
            finish();
        });
    }
}
