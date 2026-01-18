package com.grupo2.focusflow.ui.actividades;

import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.grupo2.focusflow.R;
import com.grupo2.focusflow.controlador.SesionAdapter;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Academico;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Actividad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.sesion.SesionTrabajo;

import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

public class MostrarActividadActivity extends AppCompatActivity {

    private final DateTimeFormatter formatterModerno = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mostrar_actividad);

        Actividad actividad = (Actividad) getIntent().getSerializableExtra("ACTIVIDAD");

        if (actividad != null) {
            View cabecera = findViewById(R.id.cabecera);
            if (cabecera != null) {
                TextView tvTitulo = cabecera.findViewById(R.id.tvTitulo);
                if (tvTitulo != null) {
                    tvTitulo.setText("DETALLES DE LA ACTIVIDAD (ID " + actividad.getId() + ")");
                }
            }

            llenarDatos(actividad);
            configurarRecyclerView(actividad); // Llama a la lógica del RecyclerView
        }

        findViewById(R.id.btnVolver).setOnClickListener(v -> finish());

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
        } else {
            findViewById(R.id.detAsignatura).setVisibility(View.GONE);
        }

        configurarFila(R.id.detPrioridad, "Prioridad:", act.getPrioridad().name());
        configurarFila(R.id.detEstado, "Estado:", act.getEstado().name());

        if (act.getFechaLimite() != null) {
            String fechaStr = act.getFechaLimite().format(formatterModerno);
            configurarFila(R.id.detFechaLimite, "Fecha Límite:", fechaStr);
        } else {
            configurarFila(R.id.detFechaLimite, "Fecha Límite:", "Sin fecha");
        }

        configurarFila(R.id.detTiempoEstimado, "Tiempo Estimado:", act.getTiempoEstimado() + " min");
        configurarFila(R.id.detAvance, "Avance Actual:", act.getAvance() + "%");
    }

    private void configurarRecyclerView(Actividad act) {
        // Vincula el layout que contiene toda la sección del historial
        LinearLayout layoutHistorial = findViewById(R.id.layoutHistorial);

        // Comprueba si la actividad es académica y si tiene sesiones
        if (act instanceof Academico) {
            ArrayList<SesionTrabajo> sesiones = ((Academico) act).getSesiones();

            if (sesiones != null && !sesiones.isEmpty()) {
                // Si hay sesiones, hace visible la sección y configura el RecyclerView
                layoutHistorial.setVisibility(View.VISIBLE);

                RecyclerView rvSesiones = findViewById(R.id.rvSesiones);
                rvSesiones.setLayoutManager(new LinearLayoutManager(this));

                SesionAdapter adaptador = new SesionAdapter(sesiones);
                rvSesiones.setAdapter(adaptador);
            } else {
                // Si es académica pero no tiene sesiones, oculta la sección
                layoutHistorial.setVisibility(View.GONE);
            }
        } else {
            // Si no es una actividad académica, oculta la sección
            layoutHistorial.setVisibility(View.GONE);
        }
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
