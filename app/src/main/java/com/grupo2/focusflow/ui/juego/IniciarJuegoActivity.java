package com.grupo2.focusflow.ui.juego;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.grupo2.focusflow.R;

public class IniciarJuegoActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_iniciar_juego); // El XML que tiene el botón de tu imagen

        findViewById(R.id.btnIniciar).setOnClickListener(v -> {
            Intent intent = new Intent(IniciarJuegoActivity.this, MemoriaActivity.class);
            startActivity(intent);
        });

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());
    }
}