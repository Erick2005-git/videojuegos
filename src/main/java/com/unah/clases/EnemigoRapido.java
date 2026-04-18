package com.unah.clases;

import com.unah.App;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class EnemigoRapido extends Enemigo {
    private static final String[] RUN_KEYS = { "freezer-run1", "freezer-run2", "freezer-run3" };
    private static final String[] ATTACK_KEYS = { "freezer-attack1", "freezer-attack2" };

    public EnemigoRapido(double x, double y) {
        super(x, y, 50, 58, 1, 180, 1, 150, null);
    }

    @Override
    public void pintar(GraphicsContext g) {
        if (!activo) {
            return;
        }

        double pulso = 1.0 + (Math.sin(faseAnimacion * 0.9) * 0.015);
        double anchoActual = ancho * pulso;
        double altoActual = alto * pulso;
        double xActual = x - ((anchoActual - ancho) / 2.0);
        double yActual = y - ((altoActual - alto) / 2.0);

        pintarSombra(g, anchoActual, altoActual, xActual, yActual);

        String key;
        int destExtraX;
        int destExtraY;
        int destW;
        int destH;

        if (atacando) {
            int indice = ((int) (faseAnimacion * 1.6)) % ATTACK_KEYS.length;
            key = ATTACK_KEYS[indice];
            destExtraX = -14;
            destExtraY = -6;
            destW = (int) anchoActual + 28;
            destH = (int) altoActual + 10;
        } else {
            int indice = ((int) (faseAnimacion * 1.8)) % RUN_KEYS.length;
            key = RUN_KEYS[indice];
            destExtraX = -6;
            destExtraY = -10;
            destW = (int) anchoActual + 14;
            destH = (int) altoActual + 18;
        }

        Image frame = App.imagenes.get(key);
        if (frame != null) {
            if (tiempoImpacto > 0 && ((int) (tiempoImpacto * 50) % 2 == 0)) {
                g.setGlobalAlpha(0.60);
            }
            g.drawImage(frame, xActual + destExtraX, yActual + destExtraY, destW, destH);
            g.setGlobalAlpha(1.0);
        }
    }
}
