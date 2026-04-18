package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public abstract class Enemigo extends Personaje {
    protected int puntosAlEliminar;
    protected Color color;
    protected double faseAnimacion;
    protected double tiempoImpacto;
    protected double distanciaJugador;
    protected boolean atacando;

    protected Enemigo(double x, double y, double ancho, double alto, int vida,
            double velocidad, int danio, int puntosAlEliminar, Color color) {
        super(x, y, ancho, alto, null, vida, velocidad, danio);
        this.puntosAlEliminar = puntosAlEliminar;
        this.color = color;
        this.faseAnimacion = Math.random() * Math.PI * 2;
        this.tiempoImpacto = 0;
        this.distanciaJugador = Double.MAX_VALUE;
        this.atacando = false;
    }

    public void seguirJugador(Jugador jugador, double delta) {
        if (!activo || jugador == null || !jugador.isActivo()) {
            return;
        }

        double centroJugadorX = jugador.getX() + (jugador.getAncho() / 2.0);
        double centroJugadorY = jugador.getY() + (jugador.getAlto() / 2.0);
        double centroEnemigoX = x + (ancho / 2.0);
        double centroEnemigoY = y + (alto / 2.0);

        double dx = centroJugadorX - centroEnemigoX;
        double dy = centroJugadorY - centroEnemigoY;
        double distancia = Math.sqrt((dx * dx) + (dy * dy));

        this.distanciaJugador = distancia;
        this.atacando = distancia < 78;

        if (distancia > 0) {
            x += (dx / distancia) * velocidad * delta;
            y += (dy / distancia) * velocidad * delta;
        }

        faseAnimacion += delta * (atacando ? 3.1 : 2.0);
        if (tiempoImpacto > 0) {
            tiempoImpacto -= delta;
            if (tiempoImpacto < 0) {
                tiempoImpacto = 0;
            }
        }
    }

    @Override
    public void actualizar(double delta) {
    }

    protected Color getColorRender() {
        return tiempoImpacto > 0 ? Color.WHITE : color;
    }

    protected void pintarSombra(GraphicsContext g, double anchoActual, double altoActual, double xActual, double yActual) {
        g.setGlobalAlpha(0.18);
        g.setFill(Color.BLACK);
        g.fillOval(xActual + 3, yActual + altoActual - 2, anchoActual - 6, 10);
        g.setGlobalAlpha(1.0);
    }

    @Override
    public abstract void pintar(GraphicsContext graficos);

    @Override
    public void recibirDanio(int cantidad) {
        tiempoImpacto = 0.16;
        super.recibirDanio(cantidad);
    }

    public int getPuntosAlEliminar() {
        return puntosAlEliminar;
    }
}
