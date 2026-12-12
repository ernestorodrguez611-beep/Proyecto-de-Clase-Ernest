import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javax.swing.JPanel;
import javax.swing.Timer;

public class PanelJuego extends JPanel implements KeyListener {
public static final int ANCHO_ESCENARIO = 600;
    public static final int ALTO_VENTANA = 720;
    public static final int TAM_TILE = 48;
    private static final int COLUMNAS = ANCHO_ESCENARIO / TAM_TILE; // 12 columnas
    private static final int FILAS_MUNDO = 90; // Mapa extenso de abajo hacia arriba

    private static class SpawnPlanificado {
        final int distanciaActivacion;
        final String tipoEnemigo;
        final int xRelativa;
        boolean yaGenerado = false;

        SpawnPlanificado(int distanciaActivacion, String tipoEnemigo, int xRelativa) {
            this.distanciaActivacion = distanciaActivacion;
            this.tipoEnemigo = tipoEnemigo;
            this.xRelativa = xRelativa;
        }
    }

    private final GestorRecursos recursos = new GestorRecursos();
    private final GestorPuntuaciones gestorPuntuaciones = new GestorPuntuaciones("top10_puntuaciones.txt");
    private final List<EntidadJuego> entidades = new ArrayList<>();
    private final List<SpawnPlanificado> agendaEnemigos = new ArrayList<>();
    private final Random random = new Random();

    private int[][] mapaTiles;
    private Jugador jugador;
    private Timer timerJuego;

    // Coordenadas de mundo: y=0 es la parte superior del mapa total, y=FILAS_MUNDO*TAM_TILE es la base
    private int altoMundo;
    private int camaraY; // Esquina superior visible del escenario
    private int distanciaAvanzada = 0; // distancia que recorre el personaje o peon
    private int proximaDistanciaObstaculo = 220;
    private int puntuacion = 0;
    private boolean jugando = true;
    private boolean finProcesado = false;

    private boolean teclaArriba, teclaAbajo, teclaIzquierda, teclaDerecha, teclaDisparo;

    public PanelJuego() {
        setPreferredSize(new Dimension(ANCHO_ESCENARIO, ALTO_VENTANA));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        inicializarRecursos();
        inicializarEstadoJuego();

        // Ciclo principal del juego (~60 FPS)
        timerJuego = new Timer(16, e -> cicloJuego());
        timerJuego.start();
    }

    private void inicializarRecursos() {
        // cambiar color del juego
        recursos.cargarImagen("tile_0", "assets/piso.png", new Color(0, 0, 0), TAM_TILE, TAM_TILE);
        recursos.cargarImagen("tile_1", "assets/muro.png", new Color(15, 120, 105), TAM_TILE, TAM_TILE);
        recursos.cargarImagen("tile_2", "assets/panel.png", new Color(100, 62, 74), TAM_TILE, TAM_TILE);

        recursos.cargarImagen("jugador", "assets/jugador.png", new Color(0, 210, 255), 40, 40);
        recursos.cargarImagen("proyectil", "assets/laser.png", new Color(255, 230, 60), 8, 8);

        recursos.cargarImagen("dron", "assets/dron.png", new Color(255, 90, 90), 36, 36);
        recursos.cargarImagen("agil", "assets/agil.png", new Color(255, 150, 40), 32, 32);
        recursos.cargarImagen("tanque", "assets/tanque.png", new Color(170, 55, 210), 46, 46);

        recursos.cargarImagen("obstaculo", "assets/obstaculo.png", new Color(120, 45, 45), 54, 54);
        recursos.cargarImagen("chip", "assets/chip.png", new Color(60, 230, 140), 28, 28);
        recursos.cargarImagen("celda", "assets/celda.png", new Color(90, 170, 255), 28, 28);
    }

    private void inicializarEstadoJuego() {
        entidades.clear();
        agendaEnemigos.clear();
        generarMapaTiles();

        altoMundo = FILAS_MUNDO * TAM_TILE;
        camaraY = altoMundo - ALTO_VENTANA;
        distanciaAvanzada = 0;
        proximaDistanciaObstaculo = 200;
        puntuacion = 0;
        jugando = true;
        finProcesado = false;

        double jugadorX = (ANCHO_ESCENARIO / 2.0) - 20;
        double jugadorY = camaraY + ALTO_VENTANA - 110;
        jugador = new Jugador(jugadorX, jugadorY, 40, 40, 4.5, 3,
                recursos.getImagen("jugador"), TAM_TILE, ANCHO_ESCENARIO - TAM_TILE);
        entidades.add(jugador);

        // Colocar algunos items iniciales para la vida
        entidades.add(new Item(180, camaraY + 350, Item.TipoItem.CHIP_DATOS, 200, recursos.getImagen("chip")));
        entidades.add(new Item(390, camaraY + 120, Item.TipoItem.CELDA_REPARACION, 1, recursos.getImagen("celda")));

        configurarSpawnsPlanificados();
    }

    private void generarMapaTiles() {
        mapaTiles = new int[FILAS_MUNDO][COLUMNAS];
        for (int fila = 0; fila < FILAS_MUNDO; fila++) {
            for (int col = 0; col < COLUMNAS; col++) {
                // Bordes laterales fijos de ancho fijo
                if (col == 0 || col == COLUMNAS - 2) {
                    mapaTiles[fila][col] = 1;
                } else if ((fila + col) % 7 == 0) {
                    mapaTiles[fila][col] = 1;
                } else {
                    mapaTiles[fila][col] = 0;
                }
            }
        }
    }

    // se puso asi porque dependiento de la distancia mas enemigos con diferentes funcionalidades van aparecer
    private void configurarSpawnsPlanificados() {
        agendaEnemigos.add(new SpawnPlanificado(120, "dron", 160));
        agendaEnemigos.add(new SpawnPlanificado(240, "dron", 400));
        agendaEnemigos.add(new SpawnPlanificado(380, "agil", 280));
        agendaEnemigos.add(new SpawnPlanificado(540, "dron", 130));
        agendaEnemigos.add(new SpawnPlanificado(560, "agil", 430));
        agendaEnemigos.add(new SpawnPlanificado(760, "tanque", 290));
        agendaEnemigos.add(new SpawnPlanificado(950, "agil", 170));
        agendaEnemigos.add(new SpawnPlanificado(980, "agil", 410));
        agendaEnemigos.add(new SpawnPlanificado(1200, "tanque", 220));
        agendaEnemigos.add(new SpawnPlanificado(1220, "dron", 380));
        agendaEnemigos.add(new SpawnPlanificado(1500, "tanque", 290));
    }

    private void cicloJuego() {
        if (jugando) {
            actualizarEstado();
        } else if (!finProcesado) {
            finProcesado = true;
            gestorPuntuaciones.procesarFinPartida(puntuacion);
        }
        repaint();
    }

    private void actualizarEstado() {
        
        jugador.setDirecciones(teclaArriba, teclaAbajo, teclaIzquierda, teclaDerecha);
        jugador.actualizar();

        if (teclaDisparo && jugador.puedeDisparar()) {
            entidades.add(jugador.disparar(recursos.getImagen("proyectil")));
        }

        // Scroll vertical hacia arriba cuando el jugador 
        int lineaAvancePantalla = ALTO_VENTANA / 2;
        int jugadorPantallaY = (int) (jugador.getY() - camaraY);
        if (jugadorPantallaY < lineaAvancePantalla && camaraY > 0) {
            int delta = lineaAvancePantalla - jugadorPantallaY;
            camaraY = Math.max(0, camaraY - delta);
            distanciaAvanzada += delta;
        }

        // esta linea sirve para que no se regrese
        jugador.aplicarLimiteInferiorScroll(camaraY + ALTO_VENTANA - 12);

        // dependidndo de la distancia genera los obstaculos
        if (distanciaAvanzada >= proximaDistanciaObstaculo) {
            generarObstaculo();
            proximaDistanciaObstaculo += 150; // yo recomiendo entre 250 y 300 
        }

        // 4. Activar enemigos planificados según la distancia recorrida
        for (SpawnPlanificado spawn : agendaEnemigos) {
            if (!spawn.yaGenerado && distanciaAvanzada >= spawn.distanciaActivacion) {
                spawn.yaGenerado = true;
                double spawnY = camaraY - 30;
                switch (spawn.tipoEnemigo) {
                    case "dron":
                        entidades.add(new DronRatreador(spawn.xRelativa, spawnY, recursos.getImagen("dron")));
                        break;
                    case "agil":
                        entidades.add(new UnidadAgil(spawn.xRelativa, spawnY, recursos.getImagen("agil")));
                        break;
                    case "tanque":
                        entidades.add(new TanqueLigero(spawn.xRelativa, spawnY, recursos.getImagen("tanque")));
                        break;
                }
            }
        }

        // 5. Actualizar entidades
        for (EntidadJuego ent : new ArrayList<>(entidades)) {
            if (!ent.isActiva()) continue;
            if (ent instanceof Enemigo) {
                ent.actualizar(jugador);
            } else {
                ent.actualizar();
            }

            // Eliminar proyectiles que salen por arriba
            if (ent instanceof Proyectil && ent.getY() + ent.getAlto() < camaraY - 40) {
                ent.setActiva(false);
            }

            // Eliminar o reciclar obstaculos que salen por abajo de la pantalla
            if (ent instanceof Obstaculo && ent.getY() > camaraY + ALTO_VENTANA + 40) {
                double nuevaX = TAM_TILE + random.nextInt(ANCHO_ESCENARIO - (2 * TAM_TILE) - 56);
                double nuevaY = camaraY - 70;
                ((Obstaculo) ent).reciclar(nuevaX, nuevaY, 54, 54, recursos.getImagen("obstaculo"));
            }
        }

        // Resolver colisiones con Rectangle
        resolverColisiones();

        //  Limpiar entidades inactivas
        Iterator<EntidadJuego> it = entidades.iterator();
        while (it.hasNext()) {
            EntidadJuego e = it.next();
            if (e != jugador && !e.isActiva()) {
                it.remove();
            }
        }
    }



    private void generarObstaculo() { // Genera los enemigos o obstaculos y pueden variar de tamaño  
        int anchoObs = 50 ;  // modificando estos dos se puede hacer que el obstaculo sea mas ancho y largo
        int altoObs = 50;   // 50 como predeterminado 
        int minX = TAM_TILE + 7;
        int maxX = ANCHO_ESCENARIO - TAM_TILE - anchoObs - 8;
        double xObs = minX + random.nextInt(Math.max(1, maxX - minX + 1));
        double yObs = camaraY - altoObs - 20;
        entidades.add(new Obstaculo(xObs, yObs, anchoObs, altoObs, recursos.getImagen("obstaculo")));

        // Ocasionalmente agregar un ítem en el carril
        if (random.nextInt(3) == 0) {
            double xItem = minX + random.nextInt(Math.max(1, maxX - minX + 1));
            double yItem = yObs - 85;
            if (random.nextBoolean()) {
                entidades.add(new Item(xItem, yItem, Item.TipoItem.CHIP_DATOS, 150, recursos.getImagen("chip")));
            } else {
                entidades.add(new Item(xItem, yItem, Item.TipoItem.CELDA_REPARACION, 1, recursos.getImagen("celda")));
            }
        }
    }

    // Este sirve para el choque entre los proyectiles y el jugador

    private void resolverColisiones() {
        for (EntidadJuego e1 : entidades) {
            if (!(e1 instanceof Proyectil) || !e1.isActiva()) continue;
            for (EntidadJuego e2 : entidades) {
                if (!(e2 instanceof Enemigo) || !e2.isActiva()) continue;
                if (e1.getBounds().intersects(e2.getBounds())) {
                    e1.setActiva(false);
                    Enemigo enemigo = (Enemigo) e2;
                    enemigo.recibirImpacto(1);
                    if (!enemigo.isActiva()) {
                        puntuacion += enemigo.getPuntosAlDestruir();
                    }
                    break;
                }
            }
        }

        // Jugador vs Obstáculos, Items y Enemigos
        for (EntidadJuego ent : entidades) {
            if (ent == jugador || !ent.isActiva()) continue;
            if (jugador.getBounds().intersects(ent.getBounds())) {
                if (ent instanceof Obstaculo) {
                    // Regla: si el personaje choca con un obstaculo, pierde automáticamente
                    jugando = false;
                    return;
                } else if (ent instanceof Item) {
                    Item item = (Item) ent;
                    if (item.getTipo() == Item.TipoItem.CHIP_DATOS) {
                        puntuacion += item.getValor();
                    } else if (item.getTipo() == Item.TipoItem.CELDA_REPARACION) {
                        jugador.setVida(jugador.getVida() + item.getValor());
                        puntuacion += 50;
                    }
                    item.setActiva(false);
                } else if (ent instanceof Enemigo) {
                    jugador.setVida(jugador.getVida() - 1);
                    ent.setActiva(false);
                    if (jugador.getVida() <= 0) {
                        jugando = false;
                        return;
                    }
                }
            }
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // Pintar Tile map visible
        int filaInicio = Math.max(0, camaraY / TAM_TILE);
        int filaFin = Math.min(FILAS_MUNDO - 1, (camaraY + ALTO_VENTANA) / TAM_TILE + 1);

        for (int fila = filaInicio; fila <= filaFin; fila++) {
            for (int col = 0; col < COLUMNAS; col++) {
                int idTile = mapaTiles[fila][col];
                int px = col * TAM_TILE;
                int py = (fila * TAM_TILE) - camaraY;
                g.drawImage(recursos.getImagen("tile_" + idTile), px, py, TAM_TILE, TAM_TILE, null);
            }
        }

        //Pintar entidades activas
        for (EntidadJuego ent : entidades) {
            ent.dibujar(g, camaraY);
        }

        //Marcador de puntuación simple en pantalla
        g.setColor(Color.WHITE);
        g.setFont(new Font("Consolas", Font.BOLD, 28));
        g.drawString(String.valueOf(puntuacion), 24, 42);

        g.setFont(new Font("Consolas", Font.PLAIN, 14));
        g.drawString("VIDA: " + jugador.getVida(), 24, 66);

        // Pantalla de fin de juego y Top 10
        if (!jugando) {
            g.setColor(new Color(0, 0, 0, 190));
            g.fillRect(0, 0, ANCHO_ESCENARIO, ALTO_VENTANA);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Consolas", Font.BOLD, 34));
            g.drawString("FIN DEL JUEGO", 185, 130);

            g.setFont(new Font("Consolas", Font.BOLD, 22));
            g.drawString("PUNTUACION: " + puntuacion, 200, 170);

            g.setFont(new Font("Consolas", Font.BOLD, 18));
            g.drawString("TOP 10 PUNTUACIONES", 195, 220);

            g.setFont(new Font("Consolas", Font.PLAIN, 16));
            int yRank = 250;
            int pos = 1;
            for (GestorPuntuaciones.RegistroPuntaje reg : gestorPuntuaciones.getTop10()) {
                g.drawString(pos + ". " + reg.nombre + " - " + reg.puntos, 195, yRank);
                yRank += 26;
                pos++;
            }

            g.setColor(new Color(120, 230, 255));
            g.setFont(new Font("Consolas", Font.BOLD, 16));
            g.drawString("Presiona [R] para reiniciar", 180, 560);
        }
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) teclaArriba = true;
        if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) teclaAbajo = true;
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) teclaIzquierda = true;
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) teclaDerecha = true;
        if (code == KeyEvent.VK_SPACE) teclaDisparo = true;
        if (code == KeyEvent.VK_R && !jugando) {
            inicializarEstadoJuego();
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        int code = e.getKeyCode();
        if (code == KeyEvent.VK_W || code == KeyEvent.VK_UP) teclaArriba = false;
        if (code == KeyEvent.VK_S || code == KeyEvent.VK_DOWN) teclaAbajo = false;
        if (code == KeyEvent.VK_A || code == KeyEvent.VK_LEFT) teclaIzquierda = false;
        if (code == KeyEvent.VK_D || code == KeyEvent.VK_RIGHT) teclaDerecha = false;
        if (code == KeyEvent.VK_SPACE) teclaDisparo = false;
    }

    @Override
    public void keyTyped(KeyEvent e) {
       
    }
    
}
