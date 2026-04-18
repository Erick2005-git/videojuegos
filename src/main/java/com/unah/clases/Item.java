package com.unah.clases;

import com.unah.App;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.shape.Rectangle;

public class Item extends ObjetoJuego {
    public enum TipoItem {
        ENERGIA,
        PUNTOS,
        VIDA
    }

    private final TipoItem tipo;
    private final int valor;
    private boolean capturado;

    public Item(double x, double y, double ancho, double alto, String indiceImagen, TipoItem tipo, int valor) {
        super(x, y, ancho, alto, indiceImagen);
        this.tipo = tipo;
        this.valor = valor;
        this.capturado = false;
    }

    @Override
    public void actualizar(double delta) {
        // El desplazamiento lo controla App mediante el scroll del mundo.
    }

    @Override
    public void pintar(GraphicsContext graficos) {
        if (!activo || capturado) {
            return;
        }
        graficos.drawImage(App.imagenes.get(spriteKey), x, y, ancho, alto);
    }

    @Override
    public Rectangle obtenerRectangulo() {
        return new Rectangle(x, y, ancho, alto);
    }

    public void desplazar(double dy) {
        y += dy;
        if (y > 560) {
            activo = false;
        }
    }

    public TipoItem getTipo() {
        return tipo;
    }

    public int getValor() {
        return valor;
    }

    public boolean isCapturado() {
        return capturado;
    }

    public void capturar() {
        this.capturado = true;
        this.activo = false;
    }
}
