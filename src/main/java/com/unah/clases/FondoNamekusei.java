package com.unah.clases;

import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.RadialGradient;
import javafx.scene.paint.Stop;

public class FondoNamekusei {
    private final double anchoVentana;
    private final double altoVentana;

    private final double[][] nubes = {
            { 90, 70, 1.0 },
            { 330, 55, 0.82 },
            { 620, 92, 1.22 },
            { 835, 60, 0.92 },
            { 170, 135, 0.62 },
            { 780, 135, 0.7 }
    };

    public FondoNamekusei(double anchoVentana, double altoVentana) {
        this.anchoVentana = anchoVentana;
        this.altoVentana = altoVentana;
    }

    public void pintar(GraphicsContext g, double scrollAcumulado) {
        pintarCielo(g);
        pintarPlanetas(g, scrollAcumulado);
        pintarNubes(g, scrollAcumulado);
        pintarMar(g, scrollAcumulado);
        pintarHorizonte(g);
        pintarIslasLejanas(g, scrollAcumulado);
        pintarTierra(g, scrollAcumulado);
    }

    private void pintarCielo(GraphicsContext g) {
        LinearGradient cielo = new LinearGradient(
                0, 0, 0, 1, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#0a2840")),
                new Stop(0.28, Color.web("#1f5f7c")),
                new Stop(0.62, Color.web("#43a86e")),
                new Stop(1.0, Color.web("#83d38f")));
        g.setFill(cielo);
        g.fillRect(0, 0, anchoVentana, altoVentana);

        g.setFill(Color.web("#d9ffef", 0.05));
        for (int i = 0; i < 28; i++) {
            double x = (i * 127) % anchoVentana;
            double y = (i * 43) % (altoVentana * 0.55);
            g.fillOval(x, y, 2, 2);
        }
    }

    private void pintarPlanetas(GraphicsContext g, double scroll) {
        double parallax = scroll * 0.03;

        double lx1 = 815 - parallax * 0.6;
        double ly1 = 62;
        double lr1 = 62;
        RadialGradient luna1 = new RadialGradient(0, 0, 0.38, 0.38, 0.62, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#ffefb3")),
                new Stop(0.7, Color.web("#e0bf3d")),
                new Stop(1.0, Color.web("#9c7c1e")));
        g.setFill(luna1);
        g.fillOval(lx1 - lr1, ly1 - lr1, lr1 * 2, lr1 * 2);
        g.setFill(Color.web("#bd9527", 0.25));
        g.fillOval(lx1 + 10, ly1 - 18, 18, 14);
        g.fillOval(lx1 - 28, ly1 + 18, 12, 10);
        g.fillOval(lx1 + 4, ly1 + 28, 10, 8);

        double lx2 = 125 + parallax * 0.5;
        double ly2 = 82;
        double lr2 = 39;
        RadialGradient luna2 = new RadialGradient(0, 0, 0.35, 0.35, 0.65, true, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#e5f6ff")),
                new Stop(0.6, Color.web("#5cb8e8")),
                new Stop(1.0, Color.web("#1d4d7c")));
        g.setFill(luna2);
        g.fillOval(lx2 - lr2, ly2 - lr2, lr2 * 2, lr2 * 2);
    }

    private void pintarNubes(GraphicsContext g, double scroll) {
        double parallax = scroll * 0.13;
        for (double[] nube : nubes) {
            double nx = ((nube[0] - parallax * 0.5) % (anchoVentana + 240));
            if (nx < -240) {
                nx += anchoVentana + 240;
            }
            dibujarNube(g, nx, nube[1], nube[2]);
        }
    }

    private void dibujarNube(GraphicsContext g, double cx, double cy, double escala) {
        g.setFill(Color.web("#7ff0aa", 0.18));
        g.fillOval(cx - 42 * escala, cy - 18 * escala, 84 * escala, 36 * escala);
        g.fillOval(cx - 62 * escala, cy - 10 * escala, 46 * escala, 30 * escala);
        g.fillOval(cx + 16 * escala, cy - 8 * escala, 42 * escala, 28 * escala);
        g.setFill(Color.web("#d9fff0", 0.10));
        g.fillOval(cx - 22 * escala, cy - 12 * escala, 46 * escala, 14 * escala);
    }

    private void pintarMar(GraphicsContext g, double scroll) {
        double yMar = altoVentana * 0.56;
        LinearGradient mar = new LinearGradient(0, yMar, 0, altoVentana, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#74e0b1", 0.55)),
                new Stop(0.25, Color.web("#2fa86f", 0.72)),
                new Stop(0.7, Color.web("#146b47", 0.92)),
                new Stop(1.0, Color.web("#0a3828", 0.98)));
        g.setFill(mar);
        g.fillRect(0, yMar, anchoVentana, altoVentana - yMar);

        double oleaje = (scroll * 0.15) % anchoVentana;
        g.setStroke(Color.web("#8dffd0", 0.15));
        g.setLineWidth(2.0);
        for (int i = -1; i < 5; i++) {
            double baseX = (i * 240) - oleaje;
            g.strokeArc(baseX, yMar + 8, 210, 28, 0, 180, javafx.scene.shape.ArcType.OPEN);
            g.strokeArc(baseX + 30, yMar + 34, 180, 24, 0, 180, javafx.scene.shape.ArcType.OPEN);
        }

        g.setFill(Color.web("#fff5b5", 0.12));
        g.fillOval(780, yMar + 18, 74, 18);
        g.setFill(Color.web("#bde9ff", 0.10));
        g.fillOval(110, yMar + 25, 52, 14);
    }

    private void pintarHorizonte(GraphicsContext g) {
        double yHorizonte = altoVentana * 0.54;
        LinearGradient linea = new LinearGradient(0, yHorizonte - 12, 0, yHorizonte + 18, false,
                CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#d6ffd5", 0.0)),
                new Stop(0.6, Color.web("#8fffb8", 0.22)),
                new Stop(1.0, Color.web("#1d6d43", 0.62)));
        g.setFill(linea);
        g.fillRect(0, yHorizonte - 12, anchoVentana, 32);
        g.setStroke(Color.web("#7dffb2", 0.22));
        g.setLineWidth(1.7);
        g.strokeLine(0, yHorizonte + 1, anchoVentana, yHorizonte + 1);
    }

    private void pintarIslasLejanas(GraphicsContext g, double scroll) {
        double parallax = scroll * 0.08;
        double y = altoVentana * 0.64;
        g.setFill(Color.web("#2f7e49", 0.34));
        dibujarColina(g, 120 - parallax, y + 6, 320, 44);
        dibujarColina(g, 410 - parallax * 0.85, y + 12, 300, 40);
        dibujarColina(g, 730 - parallax * 0.7, y + 10, 360, 48);
        dibujarColina(g, 950 - parallax * 0.65, y + 20, 240, 36);
    }

    private void pintarTierra(GraphicsContext g, double scroll) {
        double yBase = altoVentana * 0.74;
        LinearGradient tierra = new LinearGradient(0, yBase, 0, altoVentana, false, CycleMethod.NO_CYCLE,
                new Stop(0.0, Color.web("#6a4d2a")),
                new Stop(0.35, Color.web("#4f341c")),
                new Stop(1.0, Color.web("#27170d")));
        g.setFill(tierra);
        g.fillRect(0, yBase, anchoVentana, altoVentana - yBase);

        double parallax = scroll * 0.18;
        g.setFill(Color.web("#75c96f", 0.78));
        dibujarColina(g, 90 - parallax, yBase + 8, 230, 42);
        dibujarColina(g, 320 - parallax * 0.9, yBase - 2, 280, 54);
        dibujarColina(g, 600 - parallax * 0.8, yBase + 4, 250, 40);
        dibujarColina(g, 880 - parallax * 0.7, yBase - 4, 260, 52);

        g.setFill(Color.web("#315a2a", 0.95));
        dibujarColina(g, 40 - parallax * 1.2, yBase + 28, 160, 30);
        dibujarColina(g, 260 - parallax, yBase + 22, 220, 38);
        dibujarColina(g, 520 - parallax * 0.95, yBase + 24, 200, 34);
        dibujarColina(g, 760 - parallax * 0.9, yBase + 20, 230, 40);
        dibujarColina(g, 970 - parallax * 0.85, yBase + 26, 180, 28);
    }

    private void dibujarColina(GraphicsContext g, double cx, double baseY, double ancho, double alto) {
        g.beginPath();
        g.moveTo(cx - ancho / 2, baseY + alto);
        g.bezierCurveTo(cx - ancho / 2, baseY, cx + ancho / 2, baseY, cx + ancho / 2, baseY + alto);
        g.closePath();
        g.fill();
    }
}
