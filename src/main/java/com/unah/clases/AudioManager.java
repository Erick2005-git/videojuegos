package com.unah.clases;

import javafx.scene.media.AudioClip;
import javafx.scene.media.Media;
import javafx.scene.media.MediaPlayer;

public class AudioManager {
    private MediaPlayer musicaFondo;
    private AudioClip sfxDisparo;
    private AudioClip sfxImpacto;
    private AudioClip sfxPowerup;
    private boolean disponible;

    public void inicializar() {
        try {
            Media media = new Media(getClass().getResource("/com/unah/musica_fondo.wav").toExternalForm());
            musicaFondo = new MediaPlayer(media);
            musicaFondo.setCycleCount(MediaPlayer.INDEFINITE);
            musicaFondo.setVolume(0.32);

            sfxDisparo = new AudioClip(getClass().getResource("/com/unah/disparo.wav").toExternalForm());
            sfxDisparo.setVolume(0.30);
            sfxImpacto = new AudioClip(getClass().getResource("/com/unah/impacto.wav").toExternalForm());
            sfxImpacto.setVolume(0.35);
            sfxPowerup = new AudioClip(getClass().getResource("/com/unah/powerup.wav").toExternalForm());
            sfxPowerup.setVolume(0.40);
            disponible = true;
        } catch (Exception e) {
            disponible = false;
            System.out.println("Audio no disponible: " + e.getMessage());
        }
    }

    public void reproducirMusica() {
        if (disponible && musicaFondo != null) {
            musicaFondo.play();
        }
    }

    public void detenerMusica() {
        if (musicaFondo != null) {
            musicaFondo.stop();
        }
    }

    public void reproducirDisparo() {
        if (disponible && sfxDisparo != null) {
            sfxDisparo.play();
        }
    }

    public void reproducirImpacto() {
        if (disponible && sfxImpacto != null) {
            sfxImpacto.play();
        }
    }

    public void reproducirPowerup() {
        if (disponible && sfxPowerup != null) {
            sfxPowerup.play();
        }
    }
}
