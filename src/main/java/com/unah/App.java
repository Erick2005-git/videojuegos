package com.unah;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.Random;

import com.unah.clases.Enemigo;
import com.unah.clases.EnemigoBasico;
import com.unah.clases.EnemigoRapido;
import com.unah.clases.EnemigoTanque;
import com.unah.clases.EfectoImpacto;
import com.unah.clases.FondoNamekusei;
import com.unah.clases.AudioManager;
import com.unah.clases.GestorPuntuaciones;
import com.unah.clases.Item;
import com.unah.clases.Item.TipoItem;
import com.unah.clases.Jugador;
import com.unah.clases.Obstaculo;
import com.unah.clases.RegistroPuntaje;
import com.unah.clases.Proyectil;
import com.unah.clases.Tile;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.event.EventHandler;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.TextInputDialog;
import javafx.scene.image.Image;
import javafx.scene.image.PixelReader;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyEvent;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

public class App extends Application {
    private static final double ANCHO_VENTANA = 1000;
    private static final double ALTO_VENTANA = 500;
    private static final double UMBRAL_SCROLL_Y = 170;
    private static final double ESPACIADO_GENERACION_OBSTACULOS = 320;
    private static final double ALTURA_MAPA_PIXELES = 10 * Tile.TAMANIO;

    private Scene escena;
    private Group root;
    private Canvas canvas;
    private GraphicsContext graficos;

    private Jugador jugador;
    private final ArrayList<Proyectil> proyectiles = new ArrayList<>();
    private final ArrayList<Enemigo> enemigos = new ArrayList<>();
    private final ArrayList<Obstaculo> obstaculos = new ArrayList<>();
    private final ArrayList<Item> items = new ArrayList<>();
    private final ArrayList<EfectoImpacto> efectos = new ArrayList<>();
    public static HashMap<String, Image> imagenes;
    private ArrayList<Tile> tiles;
    private FondoNamekusei fondo;
    private final AudioManager audioManager = new AudioManager();

    private boolean derecha = false;
    private boolean izquierda = false;
    private boolean arriba = false;
    private boolean abajo = false;
    private boolean disparar = false;
    private boolean transformacionPresionada = false;

    private double scrollAcumulado = 0;
    private double siguienteGeneracionObstaculos = ESPACIADO_GENERACION_OBSTACULOS;
    private int siguienteOleada = 0;
    private final Random random = new Random();
    private final GestorPuntuaciones gestorPuntuaciones = new GestorPuntuaciones("puntajes-top10.txt");
    private List<RegistroPuntaje> topPuntuaciones = new ArrayList<>();
    private boolean puntajeProcesado = false;
    private boolean dialogoPuntajePendiente = false;
    private boolean enGameOver = false;

    private final int[][] mapa = {
            { 6, 0, 0, 0, 0, 0, 0 },
            { 4, 0, 0, 0, 0, 0, 0 },
            { 4, 0, 0, 0, 0, 0, 0 },
            { 4, 0, 0, 0, 0, 0, 0 },
            { 4, 0, 0, 0, 0, 6, 0 },
            { 4, 0, 0, 2, 666, 4, 0 },
            { 4, 0, 0, 0, 1, 4, 0 },
            { 5, 0, 0, 0, 0, 5, 0 },
            { 0, 0, 0, 0, 0, 0, 0 },
            { 0, 0, 0, 0, 0, 0, 0 }
    };

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage ventana) {
        inicializarComponentes();
        graficos = canvas.getGraphicsContext2D();
        root.getChildren().add(canvas);
        ventana.setScene(escena);
        ventana.setTitle("Juego super genial");
        gestionarEventos();
        ventana.show();
        audioManager.reproducirMusica();
        cicloJuego();
    }

    public void inicializarComponentes() {
        root = new Group();
        escena = new Scene(root, ANCHO_VENTANA, ALTO_VENTANA);
        canvas = new Canvas(ANCHO_VENTANA, ALTO_VENTANA);
        imagenes = new HashMap<>();
        fondo = new FondoNamekusei(canvas.getWidth(), canvas.getHeight());
        cargarImagenes();
        audioManager.inicializar();
        cargarTiles();
        inicializarJuego();
        topPuntuaciones = gestorPuntuaciones.cargarPuntuaciones();
    }

    private void inicializarJuego() {
        jugador = new Jugador(120, 380, "goku");
        proyectiles.clear();
        enemigos.clear();
        obstaculos.clear();
        items.clear();
        efectos.clear();
        scrollAcumulado = 0;
        siguienteGeneracionObstaculos = ESPACIADO_GENERACION_OBSTACULOS;
        siguienteOleada = 0;
        puntajeProcesado = false;
        dialogoPuntajePendiente = false;
        enGameOver = false;
        derecha = false;
        izquierda = false;
        arriba = false;
        abajo = false;
        disparar = false;
        transformacionPresionada = false;
        cargarTiles();
        agregarItemsIniciales();
        generarObstaculosIniciales();
    }

    public void cargarImagenes() {
        imagenes.put("goku-sheet", new Image(getClass().getResource("goku.png").toExternalForm()));
        imagenes.put("goku", new Image(getClass().getResource("goku.png").toExternalForm()));
        imagenes.put("goku-furioso", new Image(getClass().getResource("goku-furioso.png").toExternalForm()));
        imagenes.put("cell-sheet", new Image(getClass().getResource("cell.png").toExternalForm()));
        imagenes.put("freezer-sheet", new Image(getClass().getResource("freezer.png").toExternalForm()));
        imagenes.put("freezer-run1", new Image(getClass().getResource("freezer_run1.png").toExternalForm()));
        imagenes.put("freezer-run2", new Image(getClass().getResource("freezer_run2.png").toExternalForm()));
        imagenes.put("freezer-run3", new Image(getClass().getResource("freezer_run3.png").toExternalForm()));
        imagenes.put("freezer-attack1", new Image(getClass().getResource("freezer_attack1.png").toExternalForm()));
        imagenes.put("freezer-attack2", new Image(getClass().getResource("freezer_attack2.png").toExternalForm()));
        imagenes.put("janemba-sheet", new Image(getClass().getResource("janemba.png").toExternalForm()));
        imagenes.put("item", new Image(getClass().getResource("item.png").toExternalForm()));

        Image obstaculosSheet = new Image(getClass().getResource("obstaculos.png").toExternalForm());
        int celdaW = (int) obstaculosSheet.getWidth() / 3;
        int celdaH = (int) obstaculosSheet.getHeight() / 2;
        for (int fila = 0; fila < 2; fila++) {
            for (int columna = 0; columna < 3; columna++) {
                int indice = (fila * 3) + columna + 1;
                WritableImage roca = crearSpriteObstaculoLimpio(obstaculosSheet, columna * celdaW, fila * celdaH, celdaW, celdaH);
                imagenes.put("roca" + indice, roca);
            }
        }
    }

    private WritableImage crearSpriteObstaculoLimpio(Image sheet, int srcX, int srcY, int srcW, int srcH) {
        PixelReader reader = sheet.getPixelReader();
        WritableImage limpia = new WritableImage(srcW, srcH);
        PixelWriter writer = limpia.getPixelWriter();

        int minX = srcW;
        int minY = srcH;
        int maxX = -1;
        int maxY = -1;

        for (int y = 0; y < srcH; y++) {
            for (int x = 0; x < srcW; x++) {
                Color color = reader.getColor(srcX + x, srcY + y);
                if (esPixelFondoObstaculo(color)) {
                    writer.setColor(x, y, Color.TRANSPARENT);
                } else {
                    writer.setColor(x, y, color);
                    if (x < minX) {
                        minX = x;
                    }
                    if (y < minY) {
                        minY = y;
                    }
                    if (x > maxX) {
                        maxX = x;
                    }
                    if (y > maxY) {
                        maxY = y;
                    }
                }
            }
        }

        if (maxX < minX || maxY < minY) {
            return limpia;
        }

        int margen = 4;
        minX = Math.max(0, minX - margen);
        minY = Math.max(0, minY - margen);
        maxX = Math.min(srcW - 1, maxX + margen);
        maxY = Math.min(srcH - 1, maxY + margen);

        return new WritableImage(limpia.getPixelReader(), minX, minY, (maxX - minX) + 1, (maxY - minY) + 1);
    }

    private boolean esPixelFondoObstaculo(Color color) {
        if (color.getOpacity() < 0.05) {
            return true;
        }
        double max = Math.max(color.getRed(), Math.max(color.getGreen(), color.getBlue()));
        double min = Math.min(color.getRed(), Math.min(color.getGreen(), color.getBlue()));
        double saturacion = max == 0 ? 0 : (max - min) / max;
        return saturacion < 0.08;
    }

    public void pintar() {
        fondo.pintar(graficos, scrollAcumulado);

        for (Obstaculo obstaculo : obstaculos) {
            obstaculo.pintar(graficos);
        }
        for (Item item : items) {
            item.pintar(graficos);
        }
        for (Enemigo enemigo : enemigos) {
            enemigo.pintar(graficos);
        }
        for (Proyectil proyectil : proyectiles) {
            proyectil.pintar(graficos);
        }
        for (EfectoImpacto efecto : efectos) {
            efecto.pintar(graficos);
        }

        jugador.pintar(graficos);
        pintarHUD();

        if (!jugador.isActivo()) {
            pintarGameOver();
        }
    }

    private void pintarHUD() {
        graficos.setFill(Color.BLACK);
        graficos.fillText("Puntuación: " + jugador.getPuntuacion(), 15, 20);
        graficos.fillText("Vidas: " + jugador.getVidas(), 15, 40);
        graficos.fillText("Modo: " + (jugador.estaTransformado() ? "SAIYAJIN" : "NORMAL"), 15, 60);
        graficos.fillText("Enemigos activos: " + enemigos.size(), 15, 80);
        graficos.fillText("Nivel de amenaza: " + getNivelAmenaza(), 15, 100);
        graficos.fillText("Scroll: " + (int) scrollAcumulado, 15, 120);
        graficos.fillText("Disparo: X | Transformación: SPACE | Reinicio: R", 15, 140);
        graficos.fillText("Top 1: " + obtenerResumenTop1(), 15, 175);

        double xBarra = 15;
        double yBarra = 190;
        double anchoBarra = 180;
        double altoBarra = 16;
        double porcentaje = jugador.getEnergia() / jugador.getEnergiaMax();

        graficos.strokeRect(xBarra, yBarra, anchoBarra, altoBarra);
        graficos.setFill(jugador.estaTransformado() ? Color.GOLD : Color.LIGHTGREEN);
        graficos.fillRect(xBarra, yBarra, anchoBarra * porcentaje, altoBarra);
        graficos.setFill(Color.BLACK);
        graficos.fillText("Energía: " + (int) jugador.getEnergia(), xBarra, yBarra + 30);
    }

    private void pintarGameOver() {
        graficos.setFill(new Color(0, 0, 0, 0.55));
        graficos.fillRect(0, 0, ANCHO_VENTANA, ALTO_VENTANA);
        graficos.setFill(Color.WHITE);
        graficos.fillText("GAME OVER", ANCHO_VENTANA / 2 - 45, ALTO_VENTANA / 2 - 70);
        graficos.fillText("Puntaje final: " + jugador.getPuntuacion(), ANCHO_VENTANA / 2 - 65, ALTO_VENTANA / 2 - 42);
        graficos.fillText("Choque con obstáculo o pérdida total de vidas", ANCHO_VENTANA / 2 - 140,
                ALTO_VENTANA / 2 - 15);
        graficos.fillText("Presiona R para reiniciar", ANCHO_VENTANA / 2 - 78, ALTO_VENTANA / 2 + 8);
        graficos.fillText("Top 5 actual:", ANCHO_VENTANA / 2 - 45, ALTO_VENTANA / 2 + 35);

        int yBase = (int) (ALTO_VENTANA / 2 + 60);
        int limite = Math.min(5, topPuntuaciones.size());
        for (int i = 0; i < limite; i++) {
            RegistroPuntaje registro = topPuntuaciones.get(i);
            graficos.fillText((i + 1) + ". " + registro.getNombre() + " - " + registro.getPuntaje(),
                    ANCHO_VENTANA / 2 - 90, yBase + (i * 20));
        }

        if (topPuntuaciones.isEmpty()) {
            graficos.fillText("Aún no hay puntuaciones guardadas.", ANCHO_VENTANA / 2 - 110, ALTO_VENTANA / 2 + 45);
        }
    }

    public void cargarTiles() {
        tiles = new ArrayList<>();
        for (int fila = 0; fila < mapa.length; fila++) {
            for (int columna = 0; columna < mapa[fila].length; columna++) {
                if (mapa[fila][columna] != 0) {
                    tiles.add(new Tile(mapa[fila][columna], columna * Tile.TAMANIO, fila * Tile.TAMANIO, "tilemap", 0));
                }
            }
        }
    }

    private void agregarItemsIniciales() {
        items.add(new Item(150, 220, 22, 22, "item", TipoItem.ENERGIA, 25));
        items.add(new Item(680, 120, 22, 22, "item", TipoItem.PUNTOS, 150));
    }

    private void generarObstaculosIniciales() {
        obstaculos.add(new Obstaculo(240, 170, 90, 90, Color.TRANSPARENT, "roca2"));
        obstaculos.add(new Obstaculo(520, 250, 94, 94, Color.TRANSPARENT, "roca5"));
        obstaculos.add(new Obstaculo(760, 95, 88, 88, Color.TRANSPARENT, "roca4"));
    }

    public void gestionarEventos() {
        escena.setOnKeyPressed(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent evento) {
                switch (evento.getCode()) {
                    case RIGHT:
                        derecha = true;
                        break;
                    case LEFT:
                        izquierda = true;
                        break;
                    case UP:
                        arriba = true;
                        break;
                    case DOWN:
                        abajo = true;
                        break;
                    case X:
                        disparar = true;
                        break;
                    case SPACE:
                        if (!enGameOver && !transformacionPresionada) {
                            boolean antes = jugador.estaTransformado();
                            jugador.alternarTransformacion();
                            if (antes != jugador.estaTransformado()) {
                                audioManager.reproducirPowerup();
                            }
                            transformacionPresionada = true;
                        }
                        break;
                    case R:
                        if (enGameOver) {
                            reiniciarPartida();
                        }
                        break;
                    default:
                        break;
                }
            }
        });

        escena.setOnKeyReleased(new EventHandler<KeyEvent>() {
            @Override
            public void handle(KeyEvent evento) {
                switch (evento.getCode()) {
                    case RIGHT:
                        derecha = false;
                        break;
                    case LEFT:
                        izquierda = false;
                        break;
                    case UP:
                        arriba = false;
                        break;
                    case DOWN:
                        abajo = false;
                        break;
                    case X:
                        disparar = false;
                        break;
                    case SPACE:
                        transformacionPresionada = false;
                        break;
                    default:
                        break;
                }
            }
        });
    }

    public void cicloJuego() {
        AnimationTimer animationTimer = new AnimationTimer() {
            private long ultimoTiempo = 0;

            @Override
            public void handle(long tiempoActualNanoSegundos) {
                if (ultimoTiempo == 0) {
                    ultimoTiempo = tiempoActualNanoSegundos;
                    return;
                }

                double delta = (tiempoActualNanoSegundos - ultimoTiempo) / 1_000_000_000.0;
                ultimoTiempo = tiempoActualNanoSegundos;

                actualizar(delta, tiempoActualNanoSegundos);
                if (dialogoPuntajePendiente) {
                    dialogoPuntajePendiente = false;
                    Platform.runLater(() -> solicitarNombreYRegistrarPuntaje());
                }
                pintar();
            }
        };
        animationTimer.start();
    }

    public void actualizar(double delta, long tiempoActualNanoSegundos) {
        if (!jugador.isActivo()) {
            enGameOver = true;
            procesarFinDeJuegoSiCorresponde();
            return;
        }

        jugador.mover(izquierda, derecha, arriba, abajo, ANCHO_VENTANA, ALTO_VENTANA, delta);
        aplicarScrollSiCorresponde();
        jugador.actualizar(delta);

        if (disparar) {
            Proyectil nuevoProyectil = jugador.disparar(tiempoActualNanoSegundos);
            if (nuevoProyectil != null) {
                proyectiles.add(nuevoProyectil);
                audioManager.reproducirDisparo();
            }
        }

        procesarOleadas();
        generarObstaculosSegunDistancia();

        for (Proyectil proyectil : proyectiles) {
            proyectil.actualizar(delta);
        }
        for (EfectoImpacto efecto : efectos) {
            efecto.actualizar(delta);
        }

        double dificultadExtra = getNivelAmenaza() - 1;
        for (Enemigo enemigo : enemigos) {
            enemigo.seguirJugador(jugador, delta);
            if (enemigo.getY() > ALTO_VENTANA + 80) {
                enemigo.setActivo(false);
            }
            if (enemigo instanceof EnemigoTanque) {
                EnemigoTanque tanque = (EnemigoTanque) enemigo;
                Proyectil disparoTanque = tanque.intentarDisparar(jugador, tiempoActualNanoSegundos, dificultadExtra);
                if (disparoTanque != null) {
                    proyectiles.add(disparoTanque);
                }
            }
        }

        verificarColisiones();
        reciclarTiles();

        proyectiles.removeIf(proyectil -> !proyectil.isActivo());
        enemigos.removeIf(enemigo -> !enemigo.isActivo());
        obstaculos.removeIf(obstaculo -> !obstaculo.isActivo());
        items.removeIf(item -> !item.isActivo());
        efectos.removeIf(efecto -> !efecto.isActivo());
    }

    private void aplicarScrollSiCorresponde() {
        if (!arriba) {
            return;
        }
        if (jugador.getY() < UMBRAL_SCROLL_Y) {
            double desplazamiento = UMBRAL_SCROLL_Y - jugador.getY();
            jugador.setY(UMBRAL_SCROLL_Y);
            desplazarMundo(desplazamiento);
        }
    }

    private void desplazarMundo(double desplazamiento) {
        if (desplazamiento <= 0) {
            return;
        }
        scrollAcumulado += desplazamiento;
        for (Tile tile : tiles) {
            tile.desplazar(desplazamiento);
        }
        for (Enemigo enemigo : enemigos) {
            enemigo.setY(enemigo.getY() + desplazamiento);
        }
        for (Obstaculo obstaculo : obstaculos) {
            obstaculo.desplazar(desplazamiento);
        }
        for (Item item : items) {
            item.desplazar(desplazamiento);
        }
    }

    private void reciclarTiles() {
        for (Tile tile : tiles) {
            if (tile.getY() >= ALTO_VENTANA) {
                tile.setY(tile.getY() - ALTURA_MAPA_PIXELES);
            }
        }
    }

    private void procesarOleadas() {
        switch (siguienteOleada) {
            case 0:
                if (scrollAcumulado >= 50) {
                    enemigos.add(new EnemigoBasico(260, 40));
                    enemigos.add(new EnemigoBasico(420, 90));
                    enemigos.add(new EnemigoBasico(580, 40));
                    siguienteOleada++;
                }
                break;
            case 1:
                if (scrollAcumulado >= 260) {
                    enemigos.add(new EnemigoRapido(120, 10));
                    enemigos.add(new EnemigoRapido(760, 10));
                    siguienteOleada++;
                }
                break;
            case 2:
                if (scrollAcumulado >= 520) {
                    enemigos.add(new EnemigoTanque(450, 35));
                    siguienteOleada++;
                }
                break;
            case 3:
                if (scrollAcumulado >= 880) {
                    enemigos.add(new EnemigoBasico(220, 20));
                    enemigos.add(new EnemigoRapido(520, 40));
                    enemigos.add(new EnemigoBasico(760, 20));
                    siguienteOleada++;
                }
                break;
            case 4:
                if (scrollAcumulado >= 1280) {
                    enemigos.add(new EnemigoTanque(180, 20));
                    enemigos.add(new EnemigoRapido(480, 10));
                    enemigos.add(new EnemigoRapido(760, 10));
                    siguienteOleada++;
                }
                break;
            case 5:
                if (scrollAcumulado >= 1700) {
                    enemigos.add(new EnemigoBasico(120, 20));
                    enemigos.add(new EnemigoBasico(310, 70));
                    enemigos.add(new EnemigoTanque(500, 20));
                    enemigos.add(new EnemigoBasico(690, 70));
                    enemigos.add(new EnemigoRapido(840, 20));
                    siguienteOleada++;
                }
                break;
            case 6:
                if (scrollAcumulado >= 2200) {
                    enemigos.add(new EnemigoTanque(250, 20));
                    enemigos.add(new EnemigoTanque(650, 20));
                    enemigos.add(new EnemigoRapido(470, 90));
                    siguienteOleada++;
                }
                break;
            default:
                while (enemigos.isEmpty() && scrollAcumulado >= 2600) {
                    generarOleadaInfinita();
                    siguienteOleada++;
                }
                break;
        }
    }

    private void generarOleadaInfinita() {
        int nivel = getNivelAmenaza();
        int basicos = 2 + random.nextInt(2 + nivel);
        int rapidos = 1 + random.nextInt(Math.max(1, nivel));
        int tanques = nivel >= 3 ? 1 + random.nextInt(Math.max(1, nivel - 2)) : 0;

        for (int i = 0; i < basicos; i++) {
            enemigos.add(new EnemigoBasico(100 + random.nextInt(780), -20 - (i * 50)));
        }
        for (int i = 0; i < rapidos; i++) {
            enemigos.add(new EnemigoRapido(100 + random.nextInt(780), -40 - (i * 60)));
        }
        for (int i = 0; i < tanques; i++) {
            enemigos.add(new EnemigoTanque(150 + random.nextInt(700), -60 - (i * 80)));
        }
    }

    private void generarObstaculosSegunDistancia() {
        while (scrollAcumulado >= siguienteGeneracionObstaculos) {
            double tamano = 72 + random.nextInt(26);
            double x = 70 + random.nextInt((int) (ANCHO_VENTANA - tamano - 140));
            double y = -100 - random.nextInt(130);
            int indiceRoca = 1 + random.nextInt(6);
            obstaculos.add(new Obstaculo(x, y, tamano, tamano, Color.TRANSPARENT, "roca" + indiceRoca));

            if (random.nextBoolean()) {
                TipoItem tipo = random.nextInt(4) == 0 ? TipoItem.VIDA : (random.nextBoolean() ? TipoItem.ENERGIA : TipoItem.PUNTOS);
                int valor = tipo == TipoItem.ENERGIA ? 20 : (tipo == TipoItem.VIDA ? 1 : 100);
                items.add(new Item(x + tamano + 20, y + 10, 22, 22, "item", tipo, valor));
            }

            double reduccion = Math.min(80, getNivelAmenaza() * 8.0);
            siguienteGeneracionObstaculos += (ESPACIADO_GENERACION_OBSTACULOS - reduccion);
        }
    }

    private void verificarColisiones() {
        for (Proyectil proyectil : proyectiles) {
            if (!proyectil.isActivo()) {
                continue;
            }

            if (proyectil.isDelJugador()) {
                for (Enemigo enemigo : enemigos) {
                    if (!enemigo.isActivo()) {
                        continue;
                    }
                    if (proyectil.obtenerRectangulo().intersects(enemigo.obtenerRectangulo().getBoundsInLocal())) {
                        enemigo.recibirDanio(proyectil.getDanio());
                        proyectil.setActivo(false);
                        agregarEfectoImpacto(enemigo.getX() + (enemigo.getAncho() / 2.0),
                                enemigo.getY() + (enemigo.getAlto() / 2.0),
                                enemigo.isActivo() ? Color.WHITE : Color.GOLD,
                                enemigo.isActivo() ? 20 : 32,
                                enemigo.isActivo() ? 0.18 : 0.28,
                                enemigo.isActivo() ? 18 : 26);
                        audioManager.reproducirImpacto();
                        if (!enemigo.isActivo()) {
                            jugador.sumarPuntos(enemigo.getPuntosAlEliminar());
                        }
                        break;
                    }
                }
            } else {
                if (jugador.isActivo()
                        && proyectil.obtenerRectangulo().intersects(jugador.obtenerRectangulo().getBoundsInLocal())) {
                    proyectil.setActivo(false);
                    jugador.perderVida();
                    agregarEfectoImpacto(jugador.getX() + (jugador.getAncho() / 2.0),
                            jugador.getY() + (jugador.getAlto() / 2.0),
                            Color.ORANGERED, 26, 0.24, 24);
                    audioManager.reproducirImpacto();
                }
            }
        }

        for (Enemigo enemigo : enemigos) {
            if (!enemigo.isActivo()) {
                continue;
            }
            if (jugador.obtenerRectangulo().intersects(enemigo.obtenerRectangulo().getBoundsInLocal())) {
                enemigo.setActivo(false);
                jugador.perderVida();
                agregarEfectoImpacto(jugador.getX() + (jugador.getAncho() / 2.0),
                        jugador.getY() + (jugador.getAlto() / 2.0),
                        Color.CRIMSON, 30, 0.22, 28);
                audioManager.reproducirImpacto();
            }
        }

        for (Obstaculo obstaculo : obstaculos) {
            if (!obstaculo.isActivo()) {
                continue;
            }
            if (jugador.obtenerRectangulo().intersects(obstaculo.obtenerRectangulo().getBoundsInLocal())) {
                agregarEfectoImpacto(jugador.getX() + (jugador.getAncho() / 2.0),
                        jugador.getY() + (jugador.getAlto() / 2.0),
                        Color.DARKORANGE, 40, 0.3, 36);
                audioManager.reproducirImpacto();
                jugador.perderTodasLasVidas();
                return;
            }
        }

        for (Item item : items) {
            if (!item.isActivo()) {
                continue;
            }
            if (jugador.obtenerRectangulo().intersects(item.obtenerRectangulo().getBoundsInLocal())) {
                agregarEfectoImpacto(item.getX() + (item.getAncho() / 2.0),
                        item.getY() + (item.getAlto() / 2.0),
                        item.getTipo() == TipoItem.VIDA ? Color.HOTPINK
                                : (item.getTipo() == TipoItem.ENERGIA ? Color.LIMEGREEN : Color.GOLD),
                        18, 0.22, 20);
                audioManager.reproducirPowerup();
                aplicarItem(item);
            }
        }
    }

    private void agregarEfectoImpacto(double centroX, double centroY, Color color, double tamanoInicial,
            double duracion, double expansion) {
        efectos.add(new EfectoImpacto(centroX - (tamanoInicial / 2.0), centroY - (tamanoInicial / 2.0),
                tamanoInicial, duracion, color, expansion));
    }

    private void procesarFinDeJuegoSiCorresponde() {
        if (puntajeProcesado) {
            return;
        }
        puntajeProcesado = true;
        if (gestorPuntuaciones.clasifica(jugador.getPuntuacion())) {
            dialogoPuntajePendiente = true;
        } else {
            topPuntuaciones = gestorPuntuaciones.cargarPuntuaciones();
        }
    }

    private void solicitarNombreYRegistrarPuntaje() {
        TextInputDialog dialogo = new TextInputDialog("Jugador");
        dialogo.setTitle("Nuevo puntaje destacado");
        dialogo.setHeaderText("Entraste al Top 10 con " + jugador.getPuntuacion() + " puntos");
        dialogo.setContentText("Nombre del jugador:");

        Optional<String> resultado = dialogo.showAndWait();
        String nombre = resultado.orElse("Jugador");
        gestorPuntuaciones.registrarPuntaje(nombre, jugador.getPuntuacion());
        topPuntuaciones = gestorPuntuaciones.cargarPuntuaciones();
        System.out.println("Puntaje guardado en: " + gestorPuntuaciones.getRutaArchivo());
    }

    private void reiniciarPartida() {
        topPuntuaciones = gestorPuntuaciones.cargarPuntuaciones();
        inicializarJuego();
    }

    private String obtenerResumenTop1() {
        if (topPuntuaciones.isEmpty()) {
            return "Sin registros";
        }
        RegistroPuntaje primero = topPuntuaciones.get(0);
        return primero.getNombre() + " - " + primero.getPuntaje();
    }

    private void aplicarItem(Item item) {
        switch (item.getTipo()) {
            case ENERGIA:
                jugador.ganarEnergia(item.getValor());
                break;
            case VIDA:
                jugador.ganarVida(item.getValor());
                break;
            case PUNTOS:
                jugador.sumarPuntos(item.getValor());
                break;
            default:
                break;
        }
        item.capturar();
    }

    private int getNivelAmenaza() {
        if (scrollAcumulado < 700) {
            return 1;
        }
        if (scrollAcumulado < 1400) {
            return 2;
        }
        if (scrollAcumulado < 2200) {
            return 3;
        }
        if (scrollAcumulado < 3200) {
            return 4;
        }
        return 5;
    }
}
