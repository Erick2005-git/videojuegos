package com.unah.clases;

public abstract class Personaje extends ObjetoJuego {
    protected int vida;
    protected double velocidad;
    protected int danio;

    protected Personaje(double x, double y, double ancho, double alto, String spriteKey,
            int vida, double velocidad, int danio) {
        super(x, y, ancho, alto, spriteKey);
        this.vida = vida;
        this.velocidad = velocidad;
        this.danio = danio;
    }

    public void recibirDanio(int cantidad) {
        vida -= cantidad;
        if (vida <= 0) {
            vida = 0;
            activo = false;
        }
    }

    public boolean estaMuerto() {
        return vida <= 0;
    }

    public int getVida() {
        return vida;
    }

    public void setVida(int vida) {
        this.vida = vida;
    }

    public double getVelocidad() {
        return velocidad;
    }

    public void setVelocidad(double velocidad) {
        this.velocidad = velocidad;
    }

    public int getDanio() {
        return danio;
    }

    public void setDanio(int danio) {
        this.danio = danio;
    }
}
