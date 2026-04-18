package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class EfectoImpacto extends ObjetoJuego {
    private final double duracionMaxima;
    private double tiempoRestante;
    private final Color color;
    private final double expansion;

    public EfectoImpacto(double x, double y, double tamanoInicial, double duracionMaxima, Color color, double expansion) {
        super(x, y, tamanoInicial, tamanoInicial, null);
        this.duracionMaxima = duracionMaxima;
        this.tiempoRestante = duracionMaxima;
        this.color = color;
        this.expansion = expansion;
    }

    @Override
    public void actualizar(double delta) {
        tiempoRestante -= delta;
        if (tiempoRestante <= 0) {
            tiempoRestante = 0;
            activo = false;
        }
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        if (!activo) {
            return;
        }

        double progreso = 1.0 - (tiempoRestante / duracionMaxima);
        double tamanoActual = ancho + (expansion * progreso);
        double alpha = Math.max(0.0, 1.0 - progreso);
        double offset = (tamanoActual - ancho) / 2.0;

        graficos.setGlobalAlpha(alpha * 0.65);
        graficos.setFill(color);
        graficos.fillOval(x - offset, y - offset, tamanoActual, tamanoActual);

        graficos.setGlobalAlpha(alpha);
        graficos.setStroke(Color.WHITE);
        graficos.setLineWidth(1.5);
        graficos.strokeOval(x - offset, y - offset, tamanoActual, tamanoActual);
        graficos.setGlobalAlpha(1.0);
    }
}
