package com.unah.clases;

import com.unah.App;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class EnemigoTanque extends Enemigo {
    private static final SpriteFrame[] MOVER = {
            new SpriteFrame(0, 205, 120, 140),
            new SpriteFrame(120, 205, 120, 140),
            new SpriteFrame(240, 205, 120, 140),
            new SpriteFrame(360, 205, 120, 140),
            new SpriteFrame(480, 205, 120, 140)
    };

    private long ultimoDisparoNano;
    private final long enfriamientoDisparoNano;

    public EnemigoTanque(double x, double y) {
        super(x, y, 78, 88, 5, 70, 1, 350, Color.web("#b5621e"));
        this.ultimoDisparoNano = 0;
        this.enfriamientoDisparoNano = 1_700_000_000L;
    }

    @Override
    public void pintar(GraphicsContext g) {
        if (!activo) {
            return;
        }
        Image sheet = App.imagenes.get("cell-sheet");
        double pulso = 1.0 + (Math.sin(faseAnimacion * 0.9) * 0.02);
        double anchoActual = ancho * pulso;
        double altoActual = alto * pulso;
        double xActual = x - ((anchoActual - ancho) / 2.0);
        double yActual = y - ((altoActual - alto) / 2.0);

        pintarSombra(g, anchoActual, altoActual, xActual, yActual);
        if (sheet != null) {
            SpriteFrame frame = MOVER[((int) (faseAnimacion * 2.5)) % MOVER.length];
            if (tiempoImpacto > 0 && ((int) (tiempoImpacto * 50) % 2 == 0)) {
                g.setGlobalAlpha(0.60);
            }
            g.drawImage(sheet, frame.x, frame.y, frame.w, frame.h, xActual - 10, yActual - 12, anchoActual + 22, altoActual + 18);
            g.setGlobalAlpha(1.0);
        }

        double barraX = xActual + 4;
        double barraY = yActual - 8;
        double anchoBarra = anchoActual - 8;
        g.setFill(Color.color(0, 0, 0, 0.35));
        g.fillRoundRect(barraX, barraY, anchoBarra, 5, 5, 5);
        g.setFill(Color.web("#72ff69"));
        g.fillRoundRect(barraX, barraY, anchoBarra * (vida / 5.0), 5, 5, 5);
    }

    public Proyectil intentarDisparar(Jugador jugador, long tiempoActualNano, double dificultadExtra) {
        if (!activo || jugador == null || !jugador.isActivo()) {
            return null;
        }
        long enfriamientoActual = Math.max(700_000_000L,
                (long) (enfriamientoDisparoNano - (dificultadExtra * 120_000_000L)));
        if (tiempoActualNano - ultimoDisparoNano < enfriamientoActual) {
            return null;
        }

        ultimoDisparoNano = tiempoActualNano;
        double origenX = x + (ancho / 2.0) - 8;
        double origenY = y + alto * 0.65;
        double destinoX = jugador.getX() + (jugador.getAncho() / 2.0);
        double destinoY = jugador.getY() + (jugador.getAlto() / 2.0);
        double dx = destinoX - origenX;
        double dy = destinoY - origenY;
        double distancia = Math.sqrt((dx * dx) + (dy * dy));
        if (distancia == 0) {
            distancia = 1;
        }
        double velocidadBase = 180 + (dificultadExtra * 35);
        double velocidadX = (dx / distancia) * velocidadBase;
        double velocidadY = (dy / distancia) * velocidadBase;
        int danioDisparo = dificultadExtra >= 3 ? 2 : 1;
        return new Proyectil(origenX, origenY, 16, 12, velocidadX, velocidadY, danioDisparo, false, Color.MEDIUMPURPLE);
    }

    private static class SpriteFrame {
        final int x;
        final int y;
        final int w;
        final int h;

        SpriteFrame(int x, int y, int w, int h) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }
    }
}
