package com.unah.clases;

import com.unah.App;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;

public class EnemigoBasico extends Enemigo {
    private static final int FRAME_W = 123;
    private static final int FRAME_H = 140;
    private static final int MOVE_Y = 317;
    private static final int ATTACK_Y = 545;

    public EnemigoBasico(double x, double y) {
        super(x, y, 54, 54, 1, 110, 1, 100, null);
    }

    @Override
    public void pintar(GraphicsContext g) {
        if (!activo) {
            return;
        }
        Image sheet = App.imagenes.get("janemba-sheet");
        double pulso = 1.0 + (Math.sin(faseAnimacion) * 0.03);
        double anchoActual = ancho * pulso;
        double altoActual = alto * pulso;
        double xActual = x - ((anchoActual - ancho) / 2.0);
        double yActual = y - ((altoActual - alto) / 2.0);

        pintarSombra(g, anchoActual, altoActual, xActual, yActual);
        if (sheet != null) {
            int indice = ((int) (faseAnimacion * (atacando ? 1.2 : 0.95))) % 4;
            int srcX = indice * FRAME_W;
            int srcY = atacando ? ATTACK_Y : MOVE_Y;
            if (tiempoImpacto > 0 && ((int) (tiempoImpacto * 50) % 2 == 0)) {
                g.setGlobalAlpha(0.60);
            }
            g.drawImage(sheet, srcX, srcY, FRAME_W, FRAME_H, xActual - 8, yActual - 10, anchoActual + 18, altoActual + 18);
            g.setGlobalAlpha(1.0);
        }
    }
}
