package com.unah.clases;

import com.unah.App;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class Obstaculo extends ObjetoJuego {
    private final Color colorBase;
    private final int variante;
    private final double fase;
    private final String spriteObstaculo;

    public Obstaculo(double x, double y, double ancho, double alto, Color colorBase) {
        this(x, y, ancho, alto, colorBase, null);
    }

    public Obstaculo(double x, double y, double ancho, double alto, Color colorBase, String spriteObstaculo) {
        super(x, y, ancho, alto, null);
        this.colorBase = colorBase;
        this.variante = ancho > alto * 1.45 ? 0 : (alto > ancho * 1.08 ? 1 : 2);
        this.fase = Math.random() * Math.PI * 2;
        this.spriteObstaculo = spriteObstaculo;
    }

    @Override
    public void actualizar(double delta) {
    }

    @Override
    public void pintar(GraphicsContext g) {
        if (!activo) {
            return;
        }

        g.setGlobalAlpha(0.22);
        g.setFill(Color.BLACK);
        g.fillOval(x + 6, y + alto - 2, ancho - 12, 12);
        g.setGlobalAlpha(1.0);

        Image sprite = spriteObstaculo == null ? null : App.imagenes.get(spriteObstaculo);
        if (sprite != null) {
            double flotacion = Math.sin(fase + (y * 0.02)) * 1.5;
            g.drawImage(sprite, x - 4, y - 6 + flotacion, ancho + 8, alto + 8);
            return;
        }

        switch (variante) {
            case 0:
                pintarIslaRocosa(g);
                break;
            case 1:
                pintarCristal(g);
                break;
            default:
                pintarRoca(g);
                break;
        }
    }

    private void pintarIslaRocosa(GraphicsContext g) {
        g.setFill(aclarar(colorBase, 0.10));
        g.fillRoundRect(x, y + alto * 0.15, ancho, alto * 0.75, 18, 18);
        g.setFill(aclarar(colorBase, 0.25));
        g.fillRoundRect(x + 8, y + 5, ancho - 16, alto * 0.34, 18, 18);
        g.setFill(Color.web("#76df75", 0.85));
        g.fillRoundRect(x + 8, y + 4, ancho - 16, Math.max(8, alto * 0.22), 18, 18);
        g.setStroke(Color.color(0, 0, 0, 0.35));
        g.strokeRoundRect(x, y + alto * 0.15, ancho, alto * 0.75, 18, 18);
    }

    private void pintarCristal(GraphicsContext g) {
        g.setFill(aclarar(colorBase, 0.15));
        g.beginPath();
        g.moveTo(x + ancho * 0.50, y);
        g.lineTo(x + ancho * 0.18, y + alto * 0.38);
        g.lineTo(x + ancho * 0.28, y + alto);
        g.lineTo(x + ancho * 0.72, y + alto);
        g.lineTo(x + ancho * 0.82, y + alto * 0.38);
        g.closePath();
        g.fill();
        g.setFill(Color.web("#ccfff4", 0.18 + (Math.sin(fase) + 1) * 0.06));
        g.beginPath();
        g.moveTo(x + ancho * 0.48, y + alto * 0.08);
        g.lineTo(x + ancho * 0.38, y + alto * 0.45);
        g.lineTo(x + ancho * 0.55, y + alto * 0.78);
        g.lineTo(x + ancho * 0.64, y + alto * 0.42);
        g.closePath();
        g.fill();
        g.setStroke(Color.color(0, 0, 0, 0.4));
        g.strokePolygon(new double[] { x + ancho * 0.50, x + ancho * 0.18, x + ancho * 0.28, x + ancho * 0.72,
                x + ancho * 0.82 },
                new double[] { y, y + alto * 0.38, y + alto, y + alto, y + alto * 0.38 }, 5);
    }

    private void pintarRoca(GraphicsContext g) {
        g.setFill(colorBase);
        g.fillRoundRect(x, y, ancho, alto, 18, 18);
        g.setFill(aclarar(colorBase, 0.18));
        g.fillRoundRect(x + 6, y + 6, ancho * 0.42, alto * 0.22, 10, 10);
        g.setStroke(Color.color(0, 0, 0, 0.35));
        g.strokeRoundRect(x, y, ancho, alto, 18, 18);
        g.setStroke(Color.color(1, 1, 1, 0.10));
        g.strokeLine(x + ancho * 0.24, y + alto * 0.36, x + ancho * 0.50, y + alto * 0.70);
        g.strokeLine(x + ancho * 0.60, y + alto * 0.22, x + ancho * 0.68, y + alto * 0.78);
    }

    private Color aclarar(Color color, double cantidad) {
        return new Color(Math.min(1, color.getRed() + cantidad), Math.min(1, color.getGreen() + cantidad),
                Math.min(1, color.getBlue() + cantidad), color.getOpacity());
    }

    public void desplazar(double dy) {
        y += dy;
        if (y > 560) {
            activo = false;
        }
    }
}
