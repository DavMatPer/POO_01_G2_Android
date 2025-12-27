package com.grupo2.focusflow;

import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.grupo2.focusflow.controlador.ActividadAdapter;
import com.grupo2.focusflow.modelo.gestoractividad.GestorActividades;

public class GestionActividadesActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private ActividadAdapter adapter;
    private GestorActividades gestor;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_gestor_actividades);

        // obtener el gestor
        gestor = GestorActividades.getInstance(this);

        // configurar el recycler view
        recyclerView = findViewById(R.id.rcActividades);
        recyclerView.setLayoutManager( new LinearLayoutManager(this));

        // crear el adaptador y pasarle la lista de actividades
        adapter = new ActividadAdapter(gestor.getListaActividades());

        // conectar el adapter al recycler view
        recyclerView.setAdapter(adapter);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}