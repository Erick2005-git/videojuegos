# 🎮 Videojuego Freezer - Documentación Técnica

## Tabla de Contenidos
1. [Resumen del Proyecto](#resumen-del-proyecto)
2. [Arquitectura del Código](#arquitectura-del-código)
3. [Conceptos Fundamentales de Videojuegos](#conceptos-fundamentales-de-videojuegos)
4. [Componentes Principales](#componentes-principales)
5. [Flujo del Juego](#flujo-del-juego)
6. [Patrones de Diseño](#patrones-de-diseño)

---

## Resumen del Proyecto

### Descripción General

**Freezer** es un videojuego 2D tipo shooter vertical desarrollado en **Java con JavaFX**, diseñado como proyecto educativo para enseñar los fundamentos de la programación orientada a objetos (POO) y el desarrollo de videojuegos.

El juego implementa:
- ✅ Sistema de física y colisiones
- ✅ Animaciones basadas en frames (Spritesheet)
- ✅ Múltiples tipos de enemigos con inteligencia artificial
- ✅ Sistema de puntuaciones con persistencia en archivos
- ✅ Efectos visuales y de sonido
- ✅ Transformaciones del personaje con cambios de habilidades
- ✅ Sistema de energía y munición

### Tecnologías Utilizadas

| Tecnología | Versión | Propósito |
|------------|---------|----------|
| **Java** | 11+ | Lenguaje de programación |
| **JavaFX** | 13 | Framework gráfico y multimedia |
| **Maven** | 3.6+ | Gestor de dependencias y build |
| **FXML** | - | Diseño de interfaces (opcional) |

### Requisitos del Sistema

- Java 11 o superior
- Maven instalado
- Mínimo 100MB de espacio en disco
- Resolución mínima de pantalla: 1000x500 píxeles

---

## Arquitectura del Código

### Estructura de Carpetas

```
videogame/
├── pom.xml                           # Configuración Maven
├── src/main/java/com/unah/
│   ├── App.java                      # Punto de entrada - Game Loop
│   └── clases/
│       ├── Personaje.java            # Clase base abstracta para todos los personajes
│       ├── Jugador.java              # Clase del jugador con animaciones
│       ├── Enemigo.java              # Clase abstracta base para enemigos
│       ├── EnemigoBasico.java        # Enemigo débil y lento
│       ├── EnemigoRapido.java        # Enemigo rápido pero frágil
│       ├── EnemigoTanque.java        # Enemigo resistente y lento
│       ├── Proyectil.java            # Balas disparadas por el jugador
│       ├── Obstaculo.java            # Plataformas y obstáculos del mapa
│       ├── Item.java                 # Items coleccionables
│       ├── Tile.java                 # Bloques del tilemap
│       ├── Animacion.java            # Sistema de animación por frames
│       ├── AudioManager.java         # Gestor de sonidos
│       ├── GestorPuntuaciones.java   # Manejo de scores persistentes
│       ├── EfectoImpacto.java        # Efectos visuales de impacto
│       ├── FondoNamekusei.java       # Rendering del fondo paralaje
│       └── RegistroPuntaje.java      # Modelo de datos para puntajes
```

### Jerarquía de Clases (Herencia)

```
ObjetoJuego (Abstract)
├── Personaje (Abstract)
│   ├── Jugador
│   └── Enemigo (Abstract)
│       ├── EnemigoBasico
│       ├── EnemigoRapido
│       └── EnemigoTanque
├── Proyectil
├── Obstaculo
├── Item
├── Tile
└── EfectoImpacto
```

### Características de Herencia

**ObjetoJuego**: Clase base que define:
- Posición (x, y)
- Dimensiones (ancho, alto)
- Estado activo/inactivo
- Métodos abstractos: `actualizar()`, `pintar()`

**Personaje**: Extiende ObjetoJuego con:
- Sistema de vida/HP
- Velocidad de movimiento
- Puntos de daño
- Sistema de colisiones

---

## Conceptos Fundamentales de Videojuegos

### 1. 🔄 Game Loop (Ciclo de Juego)

Es el **corazón del videojuego**. Se ejecuta continuamente (60 veces por segundo en este proyecto) realizando tres fases:

```
┌─────────────────────────────────┐
│    INICIO DEL CICLO             │
└──────────────┬──────────────────┘
               │
       ┌───────▼───────┐
       │ 1. ENTRADA    │  (Procesa teclado, mouse)
       │ Input         │  Los controles del jugador se registran
       └───────┬───────┘
               │
       ┌───────▼───────────┐
       │ 2. ACTUALIZACIÓN  │  (Update/Lógica)
       │ Movimiento, IA,   │  Posiciones, colisiones, daño
       │ Colisiones        │  Estados de personajes
       └───────┬───────────┘
               │
       ┌───────▼───────────┐
       │ 3. RENDERIZADO    │  (Draw/Pintura)
       │ Dibujar en        │  Todo se dibuja en el Canvas
       │ pantalla          │
       └───────┬───────────┘
               │
    ┌──────────▼──────────┐
    │ ¿Fin del juego?     │
    │ NO → Repetir        │
    │ SÍ → Salir          │
    └─────────────────────┘
```

**Implementación en App.java**:
```java
AnimationTimer animationTimer = new AnimationTimer() {
    @Override
    public void handle(long tiempoActualNanoSegundos) {
        pintar();           // RENDERIZADO
        actualizar(delta);  // ACTUALIZACIÓN
    }
};
animationTimer.start();  // Inicia el game loop
```

### 2. 🎞️ Animaciones por Frames (Spritesheet)

**Concepto**: Una imagen grande contiene múltiples "frames" (fotogramas) pequeños. Mostrándolos secuencialmente, se crea la ilusión de movimiento.

**Estructura del Spritesheet en este proyecto**:
```
┌─────────────────────────────────────────┐
│ QUIETO       │ QUIETO_SSJ               │  Fila 0
├─────────────────────────────────────────┤
│ CORRER       │ CORRER_SSJ               │  Fila 1
├─────────────────────────────────────────┤
│ AURA/PODER   │ AURA_SSJ                 │  Fila 2
├─────────────────────────────────────────┤
│ DISPARAR     │ DISPARAR_SSJ             │  Fila 3
└─────────────────────────────────────────┘
```

**Ejemplo de animación de Correr**:
- Frame 1: Posición X=2
- Frame 2: Posición X=41
- Frame 3: Posición X=78
- Frame 4: Posición X=112
- Frame 5: Posición X=144

**Tiempo de transición**: Cada frame se muestra 0.05 segundos, creando una animación fluida.

**Clase responsable**: `Animacion.java`
- Almacena índices de frames
- Controla duración y transiciones
- Calcula el frame actual según el tiempo transcurrido

### 3. 🗺️ Tilemap

Un **tilemap** es una técnica de diseño de mapas que divide el escenario en pequeños bloques cuadrados llamados **tiles** (generalmente 70x70 píxeles en este proyecto).

**Ventajas**:
- ✅ Ahorra memoria (una imagen con todos los tiles)
- ✅ Fácil de diseñar (editor visual simple)
- ✅ Escalable (agregar más tiles es sencillo)

**Estructura**:
```java
int[][] mapa = {
    { 6, 0, 0, 0, 0, 0, 0 },
    { 4, 0, 0, 0, 0, 0, 0 },
    { 4, 0, 0, 2, 666, 4, 0 },
    // ...
}
```

Cada número representa un tile diferente en el tilemap.png:
- `0` = Vacio (transparente)
- `1` = Piso
- `2` = Pared
- `4` = Pared lateral
- `5` = Esquina
- `6` = Esquina superior
- `666` = Elemento especial

**Renderizado**: En tiempo de ejecución, cada número se "traduce" a la región correspondiente en la imagen tilemap.png.

### 4. 💥 Sistema de Colisiones

**Tipos de colisiones en este proyecto**:

#### a) **Colisión Rectángulo-Rectángulo (AABB)**
Verifica si dos rectángulos se solapan. Es el método más común en juegos 2D.

```java
public boolean estaColisionando(ObjetoJuego otro) {
    return this.x < otro.x + otro.ancho &&
           this.x + this.ancho > otro.x &&
           this.y < otro.y + otro.alto &&
           this.y + this.alto > otro.y;
}
```

**Aplicaciones**:
- Jugador vs Enemigos
- Jugador vs Items
- Proyectiles vs Enemigos
- Jugador vs Obstáculos

#### b) **Colisión Circular**
Usa distancia entre centros (implementada en enemigos IA).

```java
double distancia = Math.sqrt((dx*dx) + (dy*dy));
if (distancia < radioAtaque) {
    // Colisión detectada
}
```

### 5. 🤖 Inteligencia Artificial (IA) de Enemigos

**Comportamiento básico**:
1. **Persecución**: El enemigo se mueve hacia el jugador usando movimiento vectorial
2. **Ataque**: Si está cerca del jugador, comienza a atacar
3. **Evitar Obstáculos**: Algunos enemigos tienen patrones especiales

**Implementación**:
```java
public void seguirJugador(Jugador jugador, double delta) {
    // 1. Calcular vector hacia el jugador
    double dx = jugador.getCentroX() - this.getCentroX();
    double dy = jugador.getCentroY() - this.getCentroY();
    double distancia = Math.sqrt((dx*dx) + (dy*dy));
    
    // 2. Normalizar y aplicar velocidad
    if (distancia > 0) {
        x += (dx / distancia) * velocidad * delta;
        y += (dy / distancia) * velocidad * delta;
    }
    
    // 3. Determinar si ataca
    atacando = distancia < RANGO_ATAQUE;
}
```

**Tipos de IA en el proyecto**:

| Tipo | Velocidad | Vida | Patrón |
|------|-----------|------|--------|
| **Básico** | Normal | 1 | Persigue directo |
| **Rápido** | 1.5x | 1 (frágil) | Zigzag hacia jugador |
| **Tanque** | 0.6x | 3 | Carga frontal |

### 6. ⏰ Delta Time (Tiempo Independiente)

**Problema**: Los computadores ejecutan código a diferentes velocidades. En uno rápido, el juego sería muy rápido; en uno lento, muy lento.

**Solución**: Usar **delta time** (tiempo transcurrido desde el último frame).

```java
double delta = (tiempoActual - tiempoAnterior) / 1_000_000_000.0;

// En lugar de:
x += velocidad;  // ¡Velocidad fija!

// Usar:
x += velocidad * delta;  // Velocidad proporcional al tiempo
```

**Beneficio**: El juego corre a la misma velocidad en todas las máquinas.

### 7. 🎨 Rendering (Renderizado)

**Pipeline de renderizado en JavaFX**:

```
Canvas (Lienzo)
    ↓
GraphicsContext (Pincel)
    ├─ drawImage()    → Dibuja imágenes/sprites
    ├─ fillRect()     → Dibuja rectángulos
    ├─ fillOval()     → Dibuja óvalos
    ├─ setFill()      → Establece color
    ├─ setStroke()    → Establece borde
    └─ setFont()      → Establece fuente de texto
    ↓
Frame Buffer (Buffer de pantalla)
    ↓
Monitor (Pantalla del usuario)
```

**Orden de renderizado** (importante para capas):
1. Fondo paralaje
2. Tiles de escenario
3. Obstáculos
4. Items
5. Enemigos
6. Jugador
7. Proyectiles
8. Efectos
9. HUD (Puntuación, vidas, energía)

---

## Componentes Principales

### 📍 App.java - Orquestador Principal

**Responsabilidades**:
- Crear y configurar la ventana del juego
- Implementar el game loop
- Procesar entrada del usuario
- Actualizar y renderizar todos los objetos
- Manejar la lógica de juego (colisiones, generación de enemigos)

**Atributos clave**:
```java
private Jugador jugador;                    // Personaje principal
private ArrayList<Proyectil> proyectiles;   // Balas activas
private ArrayList<Enemigo> enemigos;        // Enemigos en el mapa
private ArrayList<Obstaculo> obstaculos;    // Plataformas
private ArrayList<Item> items;              // Items coleccionables
private ArrayList<EfectoImpacto> efectos;   // Efectos visuales
private FondoNamekusei fondo;               // Fondo con paralaje
private AudioManager audioManager;          // Gestor de sonidos
private GestorPuntuaciones gestorPuntuaciones; // Puntuaciones persistentes
```

**Métodos principales**:
- `start()`: Inicializa la aplicación
- `cicloJuego()`: Configura el game loop
- `actualizar(delta)`: Lógica de actualización
- `pintar()`: Dibuja todos los objetos

### 👾 Personaje.java - Clase Base Abstracta

Define el comportamiento común de todos los personajes (jugador, enemigos).

**Atributos**:
```java
protected double x, y;           // Posición
protected double ancho, alto;    // Dimensiones
protected String spriteKey;      // Clave de la imagen
protected int vida;              // Puntos de vida
protected double velocidad;      // Velocidad de movimiento
protected int danio;             // Daño infligido
protected boolean activo;        // ¿Vivo o muerto?
```

**Métodos abstractos**:
```java
public abstract void actualizar(double delta);
public abstract void pintar(GraphicsContext graficos);
```

### 🧑 Jugador.java - El Protagonista

**Características especiales**:
- ✅ Control con teclado (WASD para movimiento, SPACE para disparar)
- ✅ Sistema de transformación SSJ (Super Saiyan)
- ✅ Animaciones complejas (quieto, corriendo, disparando, transformación)
- ✅ Sistema de energía dual:
  - Energía normal (para vivir)
  - Energía de transformación (para el poder especial)

**Estados**:
```
NORMAL (default)
  ├── Quieto
  ├── Corriendo
  ├── Disparando
  └── Transformándose → SSJ (Super Saiyan)
      ├── Quieto SSJ
      ├── Corriendo SSJ
      ├── Disparando SSJ (más rápido)
      └── Perdiendo transformación
```

**Animaciones de transformación**:
```java
if (tiempoTransformacionVisual > 0) {
    // Mostrar efecto visual de transformación
    // Aura brillante, color diferente, etc.
    tiempoTransformacionVisual -= delta;
}
```

### 👹 Enemigo.java - Clase Abstracta de Adversarios

Define el comportamiento común de enemigos.

**Método clave - Persecución**:
```java
public void seguirJugador(Jugador jugador, double delta) {
    // 1. Calcular dirección hacia el jugador
    double dx = jugador.getCentroX() - getCentroX();
    double dy = jugador.getCentroY() - getCentroY();
    double distancia = Math.sqrt((dx*dx) + (dy*dy));
    
    // 2. Moverse hacia el jugador
    if (distancia > 0) {
        x += (dx / distancia) * velocidad * delta;
        y += (dy / distancia) * velocidad * delta;
    }
    
    // 3. Detectar si está atacando
    atacando = distancia < 78;
}
```

**Subclases**:

#### EnemigoBasico
- **Velocidad**: Normal (150)
- **Vida**: 1
- **Daño**: 10
- **Color**: Verde
- **Comportamiento**: Corre directo hacia el jugador

#### EnemigoRapido
- **Velocidad**: 1.5x más rápido (225)
- **Vida**: 1 (frágil)
- **Daño**: 15
- **Color**: Amarillo
- **Comportamiento**: Se mueve en zigzag, difícil de alcanzar

#### EnemigoTanque
- **Velocidad**: 0.5x más lento (75)
- **Vida**: 3 (resistente)
- **Daño**: 20
- **Color**: Rojo
- **Comportamiento**: Avanza lentamente pero es muy fuerte

### 🎯 Proyectil.java - Balas del Jugador

Objetos que viajan en línea recta hasta impactar o salir de pantalla.

**Atributos**:
```java
private double velocidadX, velocidadY;  // Dirección de movimiento
private long tiempoVida;                // Duración máxima
private boolean transformado;           // ¿Viene de transformación?
```

**Lógica**:
```java
public void actualizar(double delta) {
    x += velocidadX * delta;
    y += velocidadY * delta;
    tiempoVida -= delta;
    
    // Auto-destruirse si se sale de pantalla o vence tiempo
    if (x < 0 || x > ANCHO_PANTALLA || 
        y < 0 || y > ALTO_PANTALLA || 
        tiempoVida <= 0) {
        activo = false;
    }
}
```

### 📊 GestorPuntuaciones.java - Persistencia de Datos

Maneja el archivo `puntajes-top10.txt` con los mejores puntajes.

**Estructura del archivo**:
```
Nombre|Puntuación
Jugador1|5000
Jugador2|4500
Jugador3|3200
...
```

**Métodos principales**:
```java
public List<RegistroPuntaje> cargarPuntuaciones()
public void guardarPuntaje(RegistroPuntaje registro)
public int obtenerPosicionEnRanking(int puntuacion)
```

**Características**:
- Mantiene solo los Top 10
- Formato de archivo simple (fácil de leer)
- Carga/guarda automáticamente
- Manejo robusto de errores

### 🔊 AudioManager.java - Efectos de Sonido

Gestiona reproducción de efectos de sonido y música.

**Sonidos implementados**:
- 🎵 Transformación SSJ
- 💥 Impacto de proyectil
- 😵 Daño del jugador
- 🎮 Game Over
- 📈 Recolección de item

### 🎨 FondoNamekusei.java - Fondo Paralaje

Crea efecto de profundidad mediante capas de fondo que se desplazan a diferentes velocidades.

**Técnica de Paralaje**:
```
Capa 1 (Más cerca) - Velocidad: 2x → Se mueve rápido
Capa 2 (Medio)     - Velocidad: 1x → Se mueve normal
Capa 3 (Lejano)    - Velocidad: 0.5x → Se mueve lento

Resultado: Efecto 3D, sensación de profundidad
```

---

## Flujo del Juego

### 1️⃣ Inicio del Juego

```
┌─ Ejecutar App.main()
├─ Crear ventana (1000x500 píxeles)
├─ Inicializar canvas
├─ Cargar imágenes (sprites, tilemaps)
├─ Crear jugador en posición inicial
├─ Crear primeros enemigos
├─ Iniciar game loop (60 FPS)
└─ Mostrar ventana al usuario
```

### 2️⃣ Loop de Juego (Repetido 60 veces/segundo)

```
ENTRADA (60 veces/segundo)
  ├─ ¿Presionó A? → izquierda = true
  ├─ ¿Presionó D? → derecha = true
  ├─ ¿Presionó W? → arriba = true
  ├─ ¿Presionó S? → abajo = true
  ├─ ¿Presionó SPACE? → disparar = true
  └─ ¿Presionó SHIFT? → transformar = true

ACTUALIZACIÓN
  ├─ Actualizar posición del jugador según entrada
  ├─ Actualizar posición y IA de enemigos
  ├─ Actualizar proyectiles (avanzar en línea recta)
  ├─ Verificar COLISIONES:
  │   ├─ Proyectil vs Enemigo → Daño + Puntos
  │   ├─ Jugador vs Enemigo → Daño + Knockback
  │   ├─ Jugador vs Item → Recolectar + Puntos
  │   ├─ Jugador vs Obstaculo → Bloquear movimiento
  │   └─ Proyectil vs Obstaculo → Destruir proyectil
  ├─ Generar nuevos enemigos según scroll
  ├─ Remover objetos inactivos (proyectiles fuera de pantalla)
  └─ Verificar Game Over (si vidas = 0)

RENDERIZADO
  ├─ Limpiar canvas (fondo negro)
  ├─ Dibujar fondo paralaje
  ├─ Dibujar tiles/obstáculos
  ├─ Dibujar enemigos
  ├─ Dibujar proyectiles
  ├─ Dibujar jugador
  ├─ Dibujar efectos especiales
  ├─ Dibujar HUD:
  │   ├─ Puntuación
  │   ├─ Vidas
  │   ├─ Energía
  │   ├─ Estado de transformación
  │   └─ Oleada de enemigos
  └─ Mostrar en pantalla
```

### 3️⃣ Fin del Juego

```
¿Vidas = 0?
  ├─ SÍ → Game Over
  │   ├─ Pausar game loop
  │   ├─ Mostrar diálogo para ingresar nombre
  │   ├─ Guardar puntaje en archivo
  │   ├─ Mostrar top 10 puntajes
  │   └─ Opción: Reiniciar o Salir
  └─ NO → Continuar jugando
```

---

## Patrones de Diseño

### 1. 🎭 Patrón Strategy

**Usado en**: Diferentes tipos de enemigos (EnemigoBasico, EnemigoRapido, EnemigoTanque)

```
Enemigo (Strategy)
  ├── EnemigoBasico.pintar()    → Estrategia 1
  ├── EnemigoRapido.pintar()    → Estrategia 2
  └── EnemigoTanque.pintar()    → Estrategia 3
```

**Ventaja**: Cada enemigo puede tener comportamiento único sin alterar la clase base.

### 2. 🏭 Patrón Factory

**Usado en**: Creación de enemigos en App.java

```java
Enemigo nuevoEnemigo;
int tipo = random.nextInt(3);
switch(tipo) {
    case 0: nuevoEnemigo = new EnemigoBasico(...); break;
    case 1: nuevoEnemigo = new EnemigoRapido(...); break;
    case 2: nuevoEnemigo = new EnemigoTanque(...); break;
}
enemigos.add(nuevoEnemigo);
```

### 3. 📋 Patrón Observer (Implícito)

**Concepto**: App.java "observa" el estado del jugador y reacciona:

```
Cambio de estado del jugador
  ↓
App.java detecta (mediante actualizar/pintar)
  ↓
Tomar acción (generar enemigos, actualizar HUD, etc.)
```

### 4. 🔄 Patrón Model-View-Separator

- **Model**: Las clases de datos (Jugador, Enemigo, Item)
- **View**: El renderizado en App.java
- **Controller**: La lógica de entrada y actualización

---

## Conceptos Avanzados

### Optimización

1. **Pooling de Objetos**: Reutilizar proyectiles en lugar de crear nuevos
2. **Spatial Partitioning**: Dividir el mapa en celdas para colisiones eficientes
3. **Culling**: No renderizar objetos fuera de pantalla

### Escalabilidad

- Agregar nuevos tipos de enemigos: Crear clase que herede de Enemigo
- Agregar nuevas armas: Modificar lógica de disparo en Jugador
- Agregar niveles: Crear diferentes mapas con diferentes tilemaps

### Dificultad Progresiva

```java
int oleada = scroll / ESPACIADO_GENERACION_OBSTACULOS;
double multiplicadorDificultad = 1.0 + (oleada * 0.1);
// Aumentar velocidad, vida, daño de enemigos según oleada
```

---

## Conclusión

Este proyecto implementa los **conceptos fundamentales de desarrollo de videojuegos** de una forma accesible para estudiantes:

- ✅ **Game Loop**: Corazón del juego
- ✅ **Animaciones**: Ilusión de movimiento
- ✅ **Colisiones**: Interacción entre objetos
- ✅ **IA**: Comportamiento de enemigos
- ✅ **Persistencia**: Guardar datos (puntajes)
- ✅ **Arquitectura OOP**: Herencia, polimorfismo, abstracción
- ✅ **Patrones de Diseño**: Strategy, Factory, Observer

**Puntos de extensión**:
1. Agregar más enemigos
2. Crear sistema de power-ups
3. Implementar múltiples niveles
4. Agregar boss fights
5. Sistema de upgrades
6. Tabla de líderes en red

---

**Autor**: Proyecto educativo - UNAH  
**Versión**: 1.0  
**Última actualización**: Abril 2026
