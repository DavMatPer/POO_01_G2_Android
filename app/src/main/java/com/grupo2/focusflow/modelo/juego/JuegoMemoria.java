package com.grupo2.focusflow.modelo.juego;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class JuegoMemoria {
    private List<Carta> cartas;
    private int paresEncontrados;

    public JuegoMemoria(int[] imagenes) {
        cartas = new ArrayList<>();
        // Crear pares de cartas basados en la temática de sostenibilidad
        for (int img : imagenes) {
            cartas.add(new Carta(img, img));
            cartas.add(new Carta(img, img));
        }
        Collections.shuffle(cartas); // Mezclar cartas
        paresEncontrados = 0;
    }

    public List<Carta> getCartas() { return cartas; }
    public void incrementarPares() { paresEncontrados++; }
    public boolean juegoTerminado() { return paresEncontrados == 8; }
}
