package com.grupo2.focusflow.ui.actividades;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.grupo2.focusflow.R;
import com.grupo2.focusflow.controlador.ActividadAdapter;
import com.grupo2.focusflow.modelo.gestoractividad.GestorActividades;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.Actividad;
import com.grupo2.focusflow.modelo.gestoractividad.actividad.ActividadComparators;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class GestionActividadesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private Spinner spinner;
    private ActividadAdapter adapter;
    private GestorActividades gestor;
    private ActivityResultLauncher<Intent> crearActividadLauncher;

    // --- CAMBIO CLAVE ---
    // Esta es LA ÚNICA lista que usará el adaptador.
    // La inicializamos aquí, vacía, y la controlamos completamente desde esta Activity.
    private ArrayList<Actividad> listaActividadesParaAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gestor_actividades);

        // 1. Inicializar componentes y la lista local
        gestor = GestorActividades.getInstance(this);
        listaActividadesParaAdapter = new ArrayList<>(); // La creamos aquí, vacía.

        // 2. Configurar el RecyclerView
        recyclerView = findViewById(R.id.rcActividades);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // 3. Crear el adaptador y pasarle NUESTRA lista local
        adapter = new ActividadAdapter(listaActividadesParaAdapter);

        // 4. Conectar el adapter al RecyclerView
        recyclerView.setAdapter(adapter);

        // El resto del código de onCreate no necesita cambios
        crearActividadLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Actividad nueva = (Actividad) result.getData().getSerializableExtra("NUEVA_ACTIVIDAD");
                        if (nueva != null) {
                            // La única responsabilidad aquí es guardar el dato.
                            // La actualización de la UI la hará onResume().
                            gestor.registrarActividad(nueva, this);
                        }
                    }
                }
        );

        Button btnAdd = findViewById(R.id.btnAdd);
        btnAdd.setOnClickListener(v -> {
            Intent intent = new Intent(GestionActividadesActivity.this, CrearActividadActivity.class);
            crearActividadLauncher.launch(intent);
        });

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        spinner = findViewById(R.id.spinnerOrden);
        ArrayAdapter<CharSequence> adapterSpinner = ArrayAdapter.createFromResource(this,
                R.array.ordernar_actividades, android.R.layout.simple_spinner_item);
        adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapterSpinner);

        // configurar organización
        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                ordenarLista();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // No hacer nada
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Esta lógica ahora es 100% segura y clara.

        // 1. Obtén los datos más recientes desde el Gestor
        ArrayList<Actividad> datosDesdeGestor = gestor.getListaActividades(this);

        // 2. Limpia la lista que el adaptador está usando
        listaActividadesParaAdapter.clear();

        // 3. Añade los nuevos datos a esa misma lista
        listaActividadesParaAdapter.addAll(datosDesdeGestor);

        // 4. Ordena la lista según el criterio actual del spinner
        ordenarLista();
    }

    private void ordenarLista() {
        if (spinner != null && listaActividadesParaAdapter != null && !listaActividadesParaAdapter.isEmpty()) {
            String criterio = spinner.getSelectedItem().toString();
            Comparator<Actividad> comparator = ActividadComparators.getComparator(criterio);
            Collections.sort(listaActividadesParaAdapter, comparator);
            adapter.notifyDataSetChanged();
        }
    }
}
