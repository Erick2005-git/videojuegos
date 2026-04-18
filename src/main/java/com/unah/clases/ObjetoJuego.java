package com.unah.clases;

import com.unah.App;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public abstract class ObjetoJuego {
    protected double x;
    protected double y;
    protected double ancho;
    protected double alto;
    protected String spriteKey;
    protected boolean activo;

    protected ObjetoJuego(double x, double y, double ancho, double alto, String spriteKey) {
        this.x = x;
        this.y = y;
        this.ancho = ancho;
        this.alto = alto;
        this.spriteKey = spriteKey;
        this.activo = true;
    }

    public abstract void actualizar(double delta);

    public void pintar(GraphicsContext graficos) {
        if (!activo || spriteKey == null) {
            return;
        }
        graficos.drawImage(App.imagenes.get(spriteKey), x, y, ancho, alto);
    }

    public Rectangle obtenerRectangulo() {
        return new Rectangle(x, y, ancho, alto);
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public double getAncho() {
        return ancho;
    }

    public void setAncho(double ancho) {
        this.ancho = ancho;
    }

    public double getAlto() {
        return alto;
    }

    public void setAlto(double alto) {
        this.alto = alto;
    }

    public String getSpriteKey() {
        return spriteKey;
    }

    public void setSpriteKey(String spriteKey) {
        this.spriteKey = spriteKey;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }
}
