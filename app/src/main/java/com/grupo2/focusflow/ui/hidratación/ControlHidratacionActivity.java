package com.grupo2.focusflow.ui.hidratación;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;


import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.CircularProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.grupo2.focusflow.R;
import com.grupo2.focusflow.controlador.RegistrosAdapter;
import com.grupo2.focusflow.modelo.hidratacion.Registro;
import com.grupo2.focusflow.utils.MetaRepository;
import com.grupo2.focusflow.utils.RegistroRepository;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;


public class ControlHidratacionActivity extends AppCompatActivity {

    //Boton Atras
    MaterialButton btnBack;

    // Repos (DATA)
    private MetaRepository metaRepo;
    private RegistroRepository registroRepo;

    // UI refs
    private TextInputLayout tilFecha;
    private TextInputEditText etFecha;

    private TextView tvMetaValue;
    private TextView tvPercent;
    private TextView tvTotal;
    private TextView tvEmptyRegistros;

    private CircularProgressIndicator progressCircle;

    private RecyclerView rvRegistros;
    private RegistrosAdapter adapter; // Adapter simple

    // Fecha seleccionada (por ahora trabajamos HOY; luego podrás usar la seleccionada)
    private LocalDate fechaSeleccionada = LocalDate.now();

    // Launchers (para volver desde Meta y Registro y refrescar)
    private final ActivityResultLauncher<Intent> metaLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> refrescarPantalla());

    private final ActivityResultLauncher<Intent> registroLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> refrescarPantalla());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // 1) SIEMPRE primero setContentView (para que findViewById no sea null)
        setContentView(R.layout.activity_control_hidratacion);

        // 2) Inicializar repositorios (DATA)
        metaRepo = new MetaRepository(this);
        registroRepo = new RegistroRepository(this);

        // 2.1) Limpieza recomendada (NO afecta el día actual; solo borra historial antiguo del archivo)
        //      - Registros: mantener 30 días
        registroRepo.purgeOlderThanDays(30);
        // metaRepo.purgeOlderThanDays(365); // opcional

        // 3) Vincular UI
        btnBack = findViewById(R.id.btnBack);

        tilFecha = findViewById(R.id.tilFecha);
        etFecha  = findViewById(R.id.etFecha);

        tvMetaValue = findViewById(R.id.tvMetaValue);
        tvPercent   = findViewById(R.id.tvPercent);
        tvTotal     = findViewById(R.id.tvTotal);
        tvEmptyRegistros = findViewById(R.id.tvEmptyRegistros);

        progressCircle = findViewById(R.id.progressCircle);

        rvRegistros = findViewById(R.id.rvRegistros);
        rvRegistros.setLayoutManager(new LinearLayoutManager(this));
        adapter = new RegistrosAdapter();
        rvRegistros.setAdapter(adapter);

        // 3.1) Click en un registro: muestra diálogo y permite ELIMINAR.
        //      Si el usuario confirma, se borra del CSV y se refresca la pantalla (lista/total/%/círculo).
        adapter.setOnRegistroClickListener(registro -> {
            new AlertDialog.Builder(ControlHidratacionActivity.this)
                    .setTitle("Eliminar registro")
                    .setMessage("¿Deseas eliminar este registro?\n\n" + registro.getTextoParaLista())
                    .setPositiveButton("Eliminar", (dialog, which) -> {

                        // Borra del archivo por coincidencia exacta: fecha + hora + ml
                        // (Tu repository elimina SOLO la primera coincidencia)
                        registroRepo.deleteRegistro(
                                fechaSeleccionada,
                                registro.getHora(),
                                registro.getTotal()
                        );

                        // Refresca UI: vuelve a leer CSV, recalcula total, % y actualiza RecyclerView
                        refrescarPantalla();
                    })
                    .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                    .show();
        });


        // 4) Fecha: mostrar hoy por defecto
        mostrarFechaEnUI(fechaSeleccionada);

        // 5) Calendario: click en campo o en ícono
        etFecha.setOnClickListener(v -> abrirCalendario());
        tilFecha.setEndIconOnClickListener(v -> abrirCalendario());

        // 6) Botones navegación
        MaterialButton btnMeta = findViewById(R.id.btnEstablecerMeta);
        btnMeta.setOnClickListener(v -> {
            Intent i = new Intent(ControlHidratacionActivity.this, MetaActivity.class);
            metaLauncher.launch(i);
        });

        MaterialButton btnRegistrar = findViewById(R.id.btnRegistrar);
        btnRegistrar.setOnClickListener(v -> {
            Intent i = new Intent(ControlHidratacionActivity.this, RegistroHidratacionActivity.class);
            registroLauncher.launch(i);
        });

        btnBack.setOnClickListener(v -> finish());


        // 7) Cargar datos y pintar UI
        refrescarPantalla();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Si el usuario dejó la app abierta y cambió el día (00:00),
        // al volver se recalcula y los "Registros del día" se verán vacíos (filtrado por fecha).
        // También se refresca meta/total/%.
        refrescarPantalla();
    }

    private void refrescarPantalla() {
        // 1) Leer meta del día (persistida).
        //    - Si es HOY: getMetaHoy()
        //    - Si es otra fecha (seleccionada): getMeta(fecha)
        int meta = fechaSeleccionada.equals(LocalDate.now())
                ? metaRepo.getMetaHoy()
                : metaRepo.getMeta(fechaSeleccionada);

        // 2) Leer registros del día
        List<Registro> registros = registroRepo.getRegistros(fechaSeleccionada);

        // 3) Total consumido
        int total = 0;
        for (Registro r : registros) total += r.getTotal();

        // 4) Porcentaje (evitar división por 0 si meta=0)
        int porcentaje = 0;
        if (meta > 0) {
            porcentaje = (int) Math.min(100, Math.round((total * 100.0) / meta));
        }

        // 5) Pintar UI: meta, total, % y progress (el círculo se irá llenando según aumenten registros)
        tvMetaValue.setText(meta + " ml");
        tvTotal.setText(total + " ml");

        tvPercent.setText(porcentaje + "%");
        progressCircle.setProgress(porcentaje);

        // 6) Lista vacía (visual)
        if (registros.isEmpty()) {
            tvEmptyRegistros.setVisibility(TextView.VISIBLE);
            rvRegistros.setVisibility(RecyclerView.GONE);
        } else {
            tvEmptyRegistros.setVisibility(TextView.GONE);
            rvRegistros.setVisibility(RecyclerView.VISIBLE);
        }

        // 7) Actualizar recycler
        adapter.setData(registros);
    }

    private void abrirCalendario() {
        Calendar c = Calendar.getInstance();
        int year  = c.get(Calendar.YEAR);
        int month = c.get(Calendar.MONTH);
        int day   = c.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dp = new DatePickerDialog(
                this,
                (view, y, m, d) -> {
                    // Guardar fecha seleccionada
                    fechaSeleccionada = LocalDate.of(y, m + 1, d);

                    // Pintar fecha y refrescar datos del día
                    mostrarFechaEnUI(fechaSeleccionada);
                    refrescarPantalla();
                },
                year, month, day
        );
        dp.show();
    }

    private void mostrarFechaEnUI(LocalDate fecha) {
        // Tu UI muestra dd/MM/yyyy
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.getDefault());
        etFecha.setText(fecha.format(fmt));
    }
}
