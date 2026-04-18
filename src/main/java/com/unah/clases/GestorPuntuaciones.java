package com.unah.clases;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class GestorPuntuaciones {
    private static final int LIMITE_PUNTAJES = 10;
    private final Path rutaArchivo;

    public GestorPuntuaciones(String nombreArchivo) {
        this.rutaArchivo = Paths.get(nombreArchivo);
        asegurarArchivoExiste();
    }

    private void asegurarArchivoExiste() {
        try {
            if (rutaArchivo.getParent() != null) {
                Files.createDirectories(rutaArchivo.getParent());
            }
            if (!Files.exists(rutaArchivo)) {
                Files.createFile(rutaArchivo);
            }
        } catch (IOException e) {
            throw new RuntimeException("No se pudo preparar el archivo de puntuaciones: " + rutaArchivo, e);
        }
    }

    public List<RegistroPuntaje> cargarPuntuaciones() {
        asegurarArchivoExiste();
        List<RegistroPuntaje> resultados = new ArrayList<>();
        try {
            List<String> lineas = Files.readAllLines(rutaArchivo, StandardCharsets.UTF_8);
            for (String linea : lineas) {
                if (linea == null || linea.trim().isEmpty()) {
                    continue;
                }

                String[] partes = linea.split("\\|", 2);
                if (partes.length != 2) {
                    continue;
                }

                String nombre = partes[0].trim();
                try {
                    int puntaje = Integer.parseInt(partes[1].trim());
                    resultados.add(new RegistroPuntaje(nombre, puntaje));
                } catch (NumberFormatException ignored) {
                    // Línea inválida; se omite para no romper el juego.
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("No se pudo leer el archivo de puntuaciones.", e);
        }

        resultados.sort(Comparator.comparingInt(RegistroPuntaje::getPuntaje).reversed());
        if (resultados.size() > LIMITE_PUNTAJES) {
            return new ArrayList<>(resultados.subList(0, LIMITE_PUNTAJES));
        }
        return resultados;
    }

    public boolean clasifica(int puntaje) {
        List<RegistroPuntaje> puntuaciones = cargarPuntuaciones();
        if (puntuaciones.size() < LIMITE_PUNTAJES) {
            return true;
        }
        return puntaje > puntuaciones.get(puntuaciones.size() - 1).getPuntaje();
    }

    public void registrarPuntaje(String nombre, int puntaje) {
        String nombreLimpio = limpiarNombre(nombre);
        List<RegistroPuntaje> puntuaciones = cargarPuntuaciones();
        puntuaciones.add(new RegistroPuntaje(nombreLimpio, puntaje));
        puntuaciones.sort(Comparator.comparingInt(RegistroPuntaje::getPuntaje).reversed());
        if (puntuaciones.size() > LIMITE_PUNTAJES) {
            puntuaciones = new ArrayList<>(puntuaciones.subList(0, LIMITE_PUNTAJES));
        }
        guardarPuntuaciones(puntuaciones);
    }

    private void guardarPuntuaciones(List<RegistroPuntaje> puntuaciones) {
        List<String> lineas = new ArrayList<>();
        for (RegistroPuntaje registro : puntuaciones) {
            lineas.add(registro.getNombre() + "|" + registro.getPuntaje());
        }

        try {
            Files.write(rutaArchivo, lineas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo guardar el archivo de puntuaciones.", e);
        }
    }

    private String limpiarNombre(String nombre) {
        if (nombre == null) {
            return "Jugador";
        }

        String limpio = nombre.trim().replace("|", "-");
        if (limpio.isEmpty()) {
            return "Jugador";
        }
        if (limpio.length() > 18) {
            return limpio.substring(0, 18);
        }
        return limpio;
    }

    public String getRutaArchivo() {
        return rutaArchivo.toAbsolutePath().toString();
    }
}
