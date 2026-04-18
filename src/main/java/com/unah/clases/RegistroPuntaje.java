package com.unah.clases;

public class RegistroPuntaje {
    private final String nombre;
    private final int puntaje;

    public RegistroPuntaje(String nombre, int puntaje) {
        this.nombre = nombre;
        this.puntaje = puntaje;
    }

    public String getNombre() {
        return nombre;
    }

    public int getPuntaje() {
        return puntaje;
    }
}
