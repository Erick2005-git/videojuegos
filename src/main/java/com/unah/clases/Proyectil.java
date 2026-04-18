package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Proyectil extends ObjetoJuego {
    private final double velocidadX;
    private final double velocidadY;
    private final int danio;
    private final boolean delJugador;
    private final Color color;

    public Proyectil(double x, double y, double ancho, double alto, double velocidadY, int danio) {
        this(x, y, ancho, alto, 0, velocidadY, danio, true, Color.BLACK);
    }

    public Proyectil(double x, double y, double ancho, double alto,
            double velocidadX, double velocidadY, int danio, boolean delJugador, Color color) {
        super(x, y, ancho, alto, null);
        this.velocidadX = velocidadX;
        this.velocidadY = velocidadY;
        this.danio = danio;
        this.delJugador = delJugador;
        this.color = color;
    }

    @Override
    public void actualizar(double delta) {
        x += velocidadX * delta;
        y += velocidadY * delta;
        if (y + alto < -40 || y > 560 || x + ancho < -40 || x > 1040) {
            activo = false;
        }
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        if (!activo) {
            return;
        }
        graficos.setGlobalAlpha(0.2);
        graficos.setFill(color);
        graficos.fillOval(x - 3, y - 3, ancho + 6, alto + 6);
        graficos.setGlobalAlpha(1.0);
        graficos.setFill(color);
        graficos.fillRoundRect(x, y, ancho, alto, 6, 6);
        graficos.setStroke(Color.WHITE);
        graficos.setLineWidth(1.0);
        graficos.strokeRoundRect(x, y, ancho, alto, 6, 6);
    }

    public int getDanio() {
        return danio;
    }

    public boolean isDelJugador() {
        return delJugador;
    }
}
