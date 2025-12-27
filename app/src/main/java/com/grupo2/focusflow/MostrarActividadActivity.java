package com.grupo2.focusflow;

import static android.view.View.GONE;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.grupo2.focusflow.controlador.SesionAdapter;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Academico;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Actividad;
import com.grupo2.focusflow.modelo.gestoractividad.enfoque.TecnicaEnfoque;

import java.text.SimpleDateFormat;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

// ... (imports)
public class MostrarActividadActivity extends AppCompatActivity {

    private DateTimeFormatter formatterModerno = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private SesionAdapter adaptador; // No olvides declarar el adaptador

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_mostrar_actividad);

        // 1. Recibir el objeto con validación
        Actividad actividad = (Actividad) getIntent().getSerializableExtra("ACTIVIDAD");

        if (actividad != null) {
            // Forma segura
            View cabecera = findViewById(R.id.cabecera);
            if (cabecera != null) {
                TextView tvTitulo = cabecera.findViewById(R.id.tvTitulo);
                if (tvTitulo != null) {
                    tvTitulo.setText("DETALLES DE LA ACTIVIDAD (ID " + actividad.getId() + ")");
                }
            }


            llenarDatos(actividad);
            configurarRecyclerView(actividad); // Nueva función para las sesiones
        }

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

        // Manejo de insets para el diseño EdgeToEdge
        View mainView = findViewById(R.id.main);
        if (mainView != null) {
            ViewCompat.setOnApplyWindowInsetsListener(mainView, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }
    }

    private void llenarDatos(Actividad act) {
        configurarFila(R.id.detNombre, "Nombre:", act.getNombre());
        configurarFila(R.id.detTipo, "Tipo:", act.getTipo().name());

        if (act instanceof Academico) {
            configurarFila(R.id.detAsignatura, "Asignatura:", ((Academico) act).getAsignatura());
        }

        configurarFila(R.id.detPrioridad, "Prioridad:", act.getPrioridad().name());
        configurarFila(R.id.detEstado, "Estado:", act.getEstado().name());

        // --- CORRECCIÓN PARA LOCALDATE ---
        if (act.getFechaLimite() != null) {
            // LocalDate se formatea así:
            String fechaStr = act.getFechaLimite().format(formatterModerno);
            configurarFila(R.id.detFechaLimite, "Fecha Límite:", fechaStr);
        } else {
            configurarFila(R.id.detFechaLimite, "Fecha Límite:", "Sin fecha");
        }

        configurarFila(R.id.detTiempoEstimado, "Tiempo Estimado Total:", act.getTiempoEstimado() + " horas");
        configurarFila(R.id.detAvance, "Avance Actual:", act.getAvance() + "%");
    }

    private void configurarRecyclerView(Actividad act) {
        RecyclerView rvSesiones = findViewById(R.id.rvSesiones);
        rvSesiones.setLayoutManager(new LinearLayoutManager(this));

        // Aquí deberías obtener las sesiones de la actividad
        // Por ahora usamos una lista vacía o de prueba para evitar que se vea vacío
        // adaptador = new SesionAdapter(act.getListaSesiones());
        // rvSesiones.setAdapter(adaptador);
    }

    private void configurarFila(int includeId, String etiqueta, String valor) {
        View layout = findViewById(includeId);
        if (layout != null) {
            TextView tvEtiq = layout.findViewById(R.id.tvEtiqueta);
            TextView tvVal = layout.findViewById(R.id.tvValor);
            if (tvEtiq != null) tvEtiq.setText(etiqueta);
            if (tvVal != null) tvVal.setText(valor);
        }
    }
}