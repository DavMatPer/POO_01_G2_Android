package com.grupo2.focusflow.ui.actividades;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.grupo2.focusflow.R;
import com.grupo2.focusflow.modelo.gestoractividad.GestorActividades;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Actividad;

public class RegistrarAvanceActivity extends AppCompatActivity {
    private Actividad act;
    private GestorActividades gestor;

    private TextView tvIdActividad, tvNombreActividad, tvAvanceActual;
    private Button btnGuardarAvance, btnCancelar;
    private EditText etNuevoAvance;




    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_registrar_avance);

        act = (Actividad) getIntent().getSerializableExtra("ACTIVIDAD");
        gestor = GestorActividades.getInstance(this);

        inicializarComponentes();

        tvIdActividad.setText(String.valueOf(act.getId()));
        tvNombreActividad.setText(act.getNombre());
        tvAvanceActual.setText(act.getAvance() + "%");

        // configurar el oton de guardar
        // debe de saltar la alerta de confirmacion
        btnGuardarAvance.setOnClickListener(v -> {

            String nuevoAvanceStr = etNuevoAvance.getText().toString();
            if (nuevoAvanceStr.isEmpty()) {
                etNuevoAvance.setError("El avance no puede estar vacío");
                return;
            }
            int nuevoAvance = Integer.parseInt(nuevoAvanceStr);

            if (nuevoAvance >= act.getAvance() && nuevoAvance <= 100) {

                // Crear Alerta
                View dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_confirm, null);
                AlertDialog.Builder builder = new AlertDialog.Builder(this);
                builder.setView(dialogView);

                final AlertDialog dialog = builder.create();
                dialog.getWindow().setBackgroundDrawableResource(R.drawable.dialog_bg);

                TextView dialogMessage = dialogView.findViewById(R.id.dialog_message);
                Button btnYes = dialogView.findViewById(R.id.btn_dialog_yes);
                Button btnNo = dialogView.findViewById(R.id.btn_dialog_no);

                dialogMessage.setText("¿Está seguro que desea actualizar el avance de la actividad");

                btnYes.setOnClickListener(view -> {
                    gestor.actualizarProgresoActividad(act, nuevoAvance, this);
                    Intent intent = new Intent(RegistrarAvanceActivity.this, GestionActividadesActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                    startActivity(intent);
                    finish();
                });

                btnNo.setOnClickListener(view -> {
                    dialog.dismiss();
                });
                dialog.show();
            } else {
                etNuevoAvance.setError(String.format("El avance debe estar entre %d y 100", act.getAvance()));
            }
        });

        btnCancelar.setOnClickListener(v -> finish());




        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void inicializarComponentes() {
        tvIdActividad = findViewById(R.id.tvIdActividad);
        tvNombreActividad = findViewById(R.id.tvNombreActividad);
        tvAvanceActual = findViewById(R.id.tvAvanceActual);

        btnGuardarAvance = findViewById(R.id.btnGuardarAvance);
        btnCancelar = findViewById(R.id.btnCancelar);

        etNuevoAvance = findViewById(R.id.etNuevoAvance);
    }
}

