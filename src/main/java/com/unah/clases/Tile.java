package com.unah.clases;

import com.unah.App;
import javafx.scene.canvas.GraphicsContext;

public class Tile {
    public static final int TAMANIO = 70;

    private double x;
    private double y;
    private int altoImagen;
    private int anchoImagen;
    private int xImagen;
    private int yImagen;
    private String indiceImagen;
    private int velocidad;

    public Tile(int x, int y, int anchoImagen, int altoImagen, int xImagen, int yImagen, String indiceImagen,
            int velocidad) {
        this.x = x;
        this.y = y;
        this.altoImagen = altoImagen;
        this.anchoImagen = anchoImagen;
        this.xImagen = xImagen;
        this.yImagen = yImagen;
        this.indiceImagen = indiceImagen;
        this.velocidad = velocidad;
    }

    public Tile(int tipoTile, int x, int y, String indiceImagen, int velocidad) {
        this.x = x;
        this.y = y;
        this.indiceImagen = indiceImagen;
        this.velocidad = velocidad;
        switch (tipoTile) {
            case 1:
                this.altoImagen = 70;
                this.anchoImagen = 70;
                this.xImagen = 0;
                this.yImagen = 0;
                break;
            case 2:
                this.altoImagen = 70;
                this.anchoImagen = 70;
                this.xImagen = 0;
                this.yImagen = 70;
                break;
            case 3:
                this.altoImagen = 70;
                this.anchoImagen = 70;
                this.xImagen = 0;
                this.yImagen = 140;
                break;
            case 4:
                this.altoImagen = 70;
                this.anchoImagen = 70;
                this.xImagen = 490;
                this.yImagen = 558;
                break;
            case 5:
                this.altoImagen = 70;
                this.anchoImagen = 70;
                this.xImagen = 560;
                this.yImagen = 558;
                break;
            case 6:
                this.altoImagen = 70;
                this.anchoImagen = 70;
                this.xImagen = 560;
                this.yImagen = 698;
                break;
            case 666:
                this.altoImagen = 70;
                this.anchoImagen = 70;
                this.xImagen = 70;
                this.yImagen = 558;
                break;
            default:
                this.altoImagen = 70;
                this.anchoImagen = 70;
                this.xImagen = 0;
                this.yImagen = 0;
                break;
        }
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

    public int getVelocidad() {
        return velocidad;
    }

    public void setVelocidad(int velocidad) {
        this.velocidad = velocidad;
    }

    public void desplazar(double dy) {
        y += dy;
    }

    public void pintar(GraphicsContext graficos) {
        graficos.drawImage(
                App.imagenes.get(this.indiceImagen),
                this.xImagen, this.yImagen,
                this.anchoImagen, this.altoImagen,
                this.x, this.y,
                this.anchoImagen, this.altoImagen);
    }
}
