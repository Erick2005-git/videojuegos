package com.unah.clases;

import com.unah.App;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;

public class Jugador extends Personaje {
    public static final double ANCHO = 64;
    public static final double ALTO = 64;

    private static final int[] QUIETO_X = { 2, 41 };
    private static final int[] CORRER_X = { 2, 41, 78, 112, 144 };
    private static final int[] AURA_X = { 2, 40, 76, 116, 149, 200, 233, 303, 373, 439 };
    private static final int[] SHOOT_X = { 2, 116, 153, 439 };

    private static final int[] QUIETO_SSJ_X = { 2, 41 };
    private static final int[] CORRER_SSJ_X = { 2, 41, 78, 113, 144 };
    private static final int[] AURA_SSJ_X = { 2, 40, 76, 117, 150, 200, 233, 303, 370, 439 };
    private static final int[] SHOOT_SSJ_X = { 2, 116, 153, 439 };

    private boolean transformado;
    private double energia;
    private final double energiaMax;
    private final double consumoEnergia;
    private final double recargaEnergia;
    private int vidas;
    private int puntuacion;
    private long ultimoDisparoNano;
    private long enfriamientoDisparoNormalNano;
    private long enfriamientoDisparoTransformadoNano;
    private double tiempoAnimacion;
    private double tiempoGolpe;
    private double tiempoDisparo;
    private double tiempoTransformacionVisual;
    private boolean moviendo;

    public Jugador(double x, double y, String spriteKey) {
        super(x, y, ANCHO, ALTO, spriteKey, 1, 260, 1);
        this.transformado = false;
        this.energiaMax = 100;
        this.energia = energiaMax;
        this.consumoEnergia = 25;
        this.recargaEnergia = 10;
        this.vidas = 3;
        this.puntuacion = 0;
        this.ultimoDisparoNano = 0;
        this.enfriamientoDisparoNormalNano = 250_000_000L;
        this.enfriamientoDisparoTransformadoNano = 150_000_000L;
        this.tiempoAnimacion = 0;
        this.tiempoGolpe = 0;
        this.tiempoDisparo = 0;
        this.tiempoTransformacionVisual = 0;
        this.moviendo = false;
    }

    @Override
    public void actualizar(double delta) {
        tiempoAnimacion += delta * (moviendo ? (transformado ? 2.6 : 2.2) : 0.45);
        if (tiempoGolpe > 0) {
            tiempoGolpe -= delta;
            if (tiempoGolpe < 0) {
                tiempoGolpe = 0;
            }
        }
        if (tiempoDisparo > 0) {
            tiempoDisparo -= delta;
            if (tiempoDisparo < 0) {
                tiempoDisparo = 0;
            }
        }
        if (tiempoTransformacionVisual > 0) {
            tiempoTransformacionVisual -= delta;
            if (tiempoTransformacionVisual < 0) {
                tiempoTransformacionVisual = 0;
            }
        }
        actualizarEnergia(delta);
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        if (!activo) {
            return;
        }

        double oscilacionY = transformado ? Math.sin(tiempoAnimacion) * 1.2 : 0;
        double xDibujo = x;
        double yDibujo = y + oscilacionY;

        graficos.setGlobalAlpha(0.18);
        graficos.setFill(Color.BLACK);
        graficos.fillOval(x + 12, y + alto - 6, ancho - 24, 12);
        graficos.setGlobalAlpha(1.0);

        if (transformado || tiempoTransformacionVisual > 0) {
            double brillo = 0.18 + ((Math.sin(tiempoAnimacion * 1.5) + 1.0) * 0.12);
            graficos.setGlobalAlpha(brillo);
            graficos.setFill(Color.GOLD);
            graficos.fillOval(x - 8, yDibujo - 10, ancho + 16, alto + 20);
            graficos.setGlobalAlpha(brillo * 0.85);
            graficos.setStroke(Color.LEMONCHIFFON);
            graficos.setLineWidth(2.0);
            graficos.strokeOval(x - 5, yDibujo - 6, ancho + 10, alto + 12);
            graficos.setGlobalAlpha(1.0);
        }

        Image sheet = App.imagenes.get("goku-sheet");
        if (sheet != null) {
            SpriteFrame frame = obtenerFrameActual();
            if (tiempoGolpe > 0 && ((int) (tiempoGolpe * 50) % 2 == 0)) {
                graficos.setGlobalAlpha(0.55);
            }
            graficos.drawImage(sheet, frame.x, frame.y, frame.w, frame.h, xDibujo, yDibujo, ancho, alto);
            graficos.setGlobalAlpha(1.0);
        }
    }

    private SpriteFrame obtenerFrameActual() {
        boolean ssj = transformado;
        if (tiempoTransformacionVisual > 0) {
            int indiceAura = Math.min(8, (int) ((0.55 - tiempoTransformacionVisual) * 12));
            return ssj ? crearFrame(AURA_SSJ_X, indiceAura, 377, 58) : crearFrame(AURA_X, indiceAura, 90, 55);
        }
        if (tiempoDisparo > 0) {
            int indice = Math.min(1, (int) ((0.18 - tiempoDisparo) / 0.09));
            return ssj ? crearFrame(SHOOT_SSJ_X, indice, 545, 113) : crearFrame(SHOOT_X, indice, 256, 90);
        }
        if (moviendo) {
            int indice = ((int) (tiempoAnimacion * 3.0)) % 4;
            return ssj ? crearFrame(CORRER_SSJ_X, indice, 443, 42) : crearFrame(CORRER_X, indice, 154, 43);
        }
        return ssj ? crearFrame(QUIETO_SSJ_X, 0, 443, 42) : crearFrame(QUIETO_X, 0, 154, 43);
    }

    private SpriteFrame crearFrame(int[] xs, int indice, int yFrame, int altoFrame) {
        int x0 = xs[Math.max(0, Math.min(indice, xs.length - 2))];
        int x1 = xs[Math.max(1, Math.min(indice + 1, xs.length - 1))];
        int anchoFrame = Math.max(24, x1 - x0);
        return new SpriteFrame(x0, yFrame, anchoFrame, altoFrame);
    }

    public void mover(boolean izquierda, boolean derecha, boolean arriba, boolean abajo,
            double anchoEscena, double altoEscena, double delta) {
        double dx = 0;
        double dy = 0;

        if (izquierda) {
            dx -= 1;
        }
        if (derecha) {
            dx += 1;
        }
        if (arriba) {
            dy -= 1;
        }
        if (abajo) {
            dy += 1;
        }

        moviendo = dx != 0 || dy != 0;

        if (dx != 0 && dy != 0) {
            double normalizador = Math.sqrt(2);
            dx /= normalizador;
            dy /= normalizador;
        }

        x += dx * velocidad * delta;
        y += dy * velocidad * delta;

        if (x < 0) {
            x = 0;
        }
        if (y < 0) {
            y = 0;
        }
        if (x + ancho > anchoEscena) {
            x = anchoEscena - ancho;
        }
        if (y + alto > altoEscena) {
            y = altoEscena - alto;
        }
    }

    public Proyectil disparar(long tiempoActualNano) {
        long enfriamientoActual = transformado
                ? enfriamientoDisparoTransformadoNano
                : enfriamientoDisparoNormalNano;

        if (tiempoActualNano - ultimoDisparoNano < enfriamientoActual) {
            return null;
        }

        ultimoDisparoNano = tiempoActualNano;
        tiempoDisparo = 0.18;
        int danioProyectil = transformado ? 10 : danio;
        double xDisparo = x + (ancho / 2.0) - 4;
        double yDisparo = y - 14;
        return new Proyectil(xDisparo, yDisparo, 8, 14, -420, danioProyectil);
    }

    public boolean activarTransformacion() {
        if (!puedeTransformarse()) {
            return false;
        }
        transformado = true;
        tiempoTransformacionVisual = 0.55;
        velocidad = 310;
        return true;
    }

    public void desactivarTransformacion() {
        transformado = false;
        tiempoTransformacionVisual = 0;
        velocidad = 260;
    }

    public void alternarTransformacion() {
        if (transformado || tiempoTransformacionVisual > 0) {
            desactivarTransformacion();
        } else {
            activarTransformacion();
        }
    }

    public void actualizarEnergia(double delta) {
        if (transformado || tiempoTransformacionVisual > 0) {
            energia -= consumoEnergia * delta;
            if (energia <= 0) {
                energia = 0;
                desactivarTransformacion();
            }
        } else if (energia < energiaMax) {
            energia += recargaEnergia * delta;
            if (energia > energiaMax) {
                energia = energiaMax;
            }
        }
    }

    public boolean puedeTransformarse() {
        return energia >= 30;
    }

    public boolean estaTransformado() {
        return transformado;
    }

    public double getEnergia() {
        return energia;
    }

    public double getEnergiaMax() {
        return energiaMax;
    }

    public int getVidas() {
        return vidas;
    }

    public void ganarEnergia(double cantidad) {
        energia += cantidad;
        if (energia > energiaMax) {
            energia = energiaMax;
        }
    }

    public void ganarVida(int cantidad) {
        vidas += cantidad;
    }

    public void perderVida() {
        tiempoGolpe = 0.35;
        vidas--;
        if (vidas <= 0) {
            vidas = 0;
            activo = false;
        }
    }

    public void perderTodasLasVidas() {
        tiempoGolpe = 0.45;
        vidas = 0;
        activo = false;
    }

    public int getPuntuacion() {
        return puntuacion;
    }

    public void sumarPuntos(int puntos) {
        this.puntuacion += puntos;
    }

    private static class SpriteFrame {
        private final int x;
        private final int y;
        private final int w;
        private final int h;

        private SpriteFrame(int x, int y, int w, int h) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }
    }
}
