package com.grupo2.focusflow.ui;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.grupo2.focusflow.R;
import com.grupo2.focusflow.ui.actividades.GestionActividadesActivity;
import com.grupo2.focusflow.ui.hidratación.ControlHidratacionActivity;
import com.grupo2.focusflow.ui.juego.IniciarJuegoActivity;
import com.grupo2.focusflow.ui.sostenibilidad.SostenibilidadActivity;

public class MainActivity extends AppCompatActivity {

    private Button btnGestionActividades, btnJuego, btnControlHidratacion, btnSostenibilidad, btnSalir;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        inicializarComponentes();
        configurarListeners();


        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });


    }


    private void inicializarComponentes() {
        btnGestionActividades = findViewById(R.id.btnGestionActividades);
        btnJuego = findViewById(R.id.btnJuego);
        btnControlHidratacion = findViewById(R.id.btnControlHidratacion);
        btnSostenibilidad = findViewById(R.id.btnSostenibilidad);
        btnSalir = findViewById(R.id.btnSalir);
    }

    private void configurarListeners() {
        btnGestionActividades.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                nextActivity(GestionActividadesActivity.class);
            }
        });

        btnJuego.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                nextActivity(IniciarJuegoActivity.class);
            }
        });

        btnSostenibilidad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                nextActivity(SostenibilidadActivity.class);
            }
        });

        btnControlHidratacion.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                nextActivity(ControlHidratacionActivity.class);
            }
        });

        btnSalir.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finishAffinity();
            }
        });

    }

    private void nextActivity(Class<? extends Activity> cls) {
        Intent nextActivity = new Intent(this, cls);
        startActivity(nextActivity);
    }
}