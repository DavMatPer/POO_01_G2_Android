package com.grupo2.focusflow.modelo.juego;

public class Carta {
    private int id;
    private int imagenResId; // Recurso drawable
    private boolean estaRevelada;
    private boolean estaEmparejada;

    public Carta(int id, int imagenResId) {
        this.id = id;
        this.imagenResId = imagenResId;
        this.estaRevelada = false;
        this.estaEmparejada = false;
    }
    // Getters y Setters
    public int getImagenResId() { return imagenResId; }
    public boolean isEstaRevelada() { return estaRevelada; }
    public void setEstaRevelada(boolean estado) { this.estaRevelada = estado; }
    public boolean isEstaEmparejada() { return estaEmparejada; }
    public void setEstaEmparejada(boolean estado) { this.estaEmparejada = estado; }
}
