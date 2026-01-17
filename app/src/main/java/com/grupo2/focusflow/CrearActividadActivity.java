package com.grupo2.focusflow;

import static android.widget.Toast.makeText;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.grupo2.focusflow.modelo.gestoractividad.actividad.Academico;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Actividad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Personal;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.Estado;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.Prioridad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.enums.TipoActividad;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;

public class CrearActividadActivity extends AppCompatActivity {

    // Crear las variables para recibir los datos del usuario
    private Spinner spinnerCategoria, spinnerTipoAcademico, spinnerPrioridad;
    private EditText etNombre, etDescripcion, etAsignatura, etFecha, etTiempoEstimado, etLugar;
    private LinearLayout layoutTipo, layoutAsignatura, layoutLugar;
    private Button btnGuardar, btnCancelar;
    private LocalDate fechaSeleccionada; // Calendario para fecha
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_crear_actividad);

        inicializarComponentes();
        configurarSpinners();
        configurarDatePicker();

        btnCancelar.setOnClickListener(v -> finish());
        btnGuardar.setOnClickListener(v -> procesarGuardado());

        // Logica para mostrar los elementos de academico y de personal segun corresponda
        // Escuchador para el cambio de selección en el Spinner de Categoría
        spinnerCategoria.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView parent, View view, int position, long id) {
                // Obtenemos la opción seleccionada
                String seleccion = parent.getItemAtPosition(position).toString();

                // Lógica para Categoría ACADÉMICA
                if (seleccion.equalsIgnoreCase("Académica")) {
                    // Mostramos elementos académicos [cite: 44]
                    layoutTipo.setVisibility(View.VISIBLE);
                    layoutAsignatura.setVisibility(View.VISIBLE);

                    // El campo Lugar se puede dejar visible ya que es opcional en ambos [cite: 42, 44]
                    layoutLugar.setVisibility(View.VISIBLE);
                }
                // Lógica para Categoría PERSONAL
                else if (seleccion.equalsIgnoreCase("Personal")) {
                    // Mostramos elementos personales [cite: 42]
                    layoutLugar.setVisibility(View.VISIBLE);

                    // Ocultamos elementos académicos que no aplican [cite: 44]
                    layoutTipo.setVisibility(View.GONE);
                    layoutAsignatura.setVisibility(View.GONE);
                }
            }

            @Override
            public void onNothingSelected(AdapterView parent) {
                // Opcionalmente, definir un estado por defecto si nada está seleccionado
            }
        });

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }

    private void inicializarComponentes() {
        spinnerCategoria = findViewById(R.id.spinnerCategoria);
        spinnerTipoAcademico = findViewById(R.id.spinnerTipoAcademico);
        spinnerPrioridad = findViewById(R.id.spinnerPrioridad);
        etNombre = findViewById(R.id.etNombre);
        etDescripcion = findViewById(R.id.etDescripcion);
        etAsignatura = findViewById(R.id.etAsignatura);
        etFecha = findViewById(R.id.etFecha);
        etLugar = findViewById(R.id.etLugar);
        etTiempoEstimado = findViewById(R.id.etTiempoEstimado);

        layoutTipo = findViewById(R.id.layoutTipo);
        layoutAsignatura = findViewById(R.id.layoutAsignatura);
        layoutLugar = findViewById(R.id.layoutLugar);

        btnGuardar = findViewById(R.id.btnGuardar);
        btnCancelar = findViewById(R.id.btnCancelar);
    }

    private void configurarSpinners() {
        // 1. Adapter para Categoría
        ArrayAdapter<CharSequence> adapterCat = ArrayAdapter.createFromResource(this,
                R.array.categorias_array, android.R.layout.simple_spinner_item);
        adapterCat.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoria.setAdapter(adapterCat);

        // 2. Adapter para Tipo (Académico)
        ArrayAdapter<CharSequence> adapterTipo = ArrayAdapter.createFromResource(this,
                R.array.tipos_academicos_array, android.R.layout.simple_spinner_item);
        adapterTipo.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTipoAcademico.setAdapter(adapterTipo);

        // 3. Adapter para Prioridad
        ArrayAdapter<CharSequence> adapterPrio = ArrayAdapter.createFromResource(this,
                R.array.prioridades_array, android.R.layout.simple_spinner_item);
        adapterPrio.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerPrioridad.setAdapter(adapterPrio);
    }

    private void configurarDatePicker() {
        etFecha.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                fechaSeleccionada = LocalDate.of(year, month + 1, day);
                etFecha.setText(fechaSeleccionada.format(DateTimeFormatter.ofPattern("MM/dd/yyyy")));
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });
    }

    private void procesarGuardado() {
        if (!validarCampos()) return;

        Actividad nueva;
        String categoria = spinnerCategoria.getSelectedItem().toString();

        // Datos comunes
        String nombre = etNombre.getText().toString();
        String desc = etDescripcion.getText().toString();
        Prioridad prio = Prioridad.valueOf(spinnerPrioridad.getSelectedItem().toString().toUpperCase());
        String lugar = etLugar.getText().toString();

        if (categoria.equalsIgnoreCase("Académica")) {
            TipoActividad tipo = TipoActividad.valueOf(spinnerTipoAcademico.getSelectedItem().toString().toUpperCase());
            int horas = Integer.parseInt(etTiempoEstimado.getText().toString()) ;
            nueva = new Academico(etAsignatura.getText().toString(),tipo, nombre,   prio,  fechaSeleccionada, horas ,  desc);
        } else {
            int mins = Integer.parseInt(etTiempoEstimado.getText().toString());
            nueva = new Personal(nombre, prio, fechaSeleccionada, mins, desc, lugar);
        }

        // Devolver el objeto serializado a la actividad anterior
        Intent intent = new Intent();
        intent.putExtra("NUEVA_ACTIVIDAD", nueva);
        setResult(RESULT_OK, intent);
        finish();
    }

    private boolean validarCampos() {
        if (etNombre.getText().toString().isEmpty() || fechaSeleccionada == null) {
            Toast.makeText(this, "Nombre y Fecha son obligatorios", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }
}

