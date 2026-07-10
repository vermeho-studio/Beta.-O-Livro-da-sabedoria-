package com.vermeho.main;

import java.awt.Canvas;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferStrategy;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import javax.swing.JFrame;

import com.vermeho.entities.BulletShoot;
import com.vermeho.entities.Enemy;
import com.vermeho.entities.Entity;
import com.vermeho.entities.KeyLevel;
import com.vermeho.entities.Player;
import com.vermeho.graficos.Spritesheet;
import com.vermeho.graficos.UI;
import com.vermeho.world.Tile;
import com.vermeho.world.World;

public class Game extends Canvas implements Runnable, java.awt.event.KeyListener {

    private static final long serialVersionUID = 1L;

    /* ============================
       🔹 CONFIGURATIONS & JFRAME
       ============================ */
    public static JFrame frame; 
    private Thread thread;
    private boolean isRunning = true;

    public static final int WIDTH = 320;
    public static final int HEIGHT = 240;
    public final int SCALE = 3;

    /* ==========================
       🔹 GAME OBJECT INSTANCES
       ========================== */
    private BufferedImage image;
    private int curLevel = 1, maxLevel = 2;

    public List<Entity> entities;
    public List<BulletShoot> bullets;
    public List<Enemy> enemies;
    public List<KeyLevel> keys;

    public Spritesheet spritesheet;
    public World world;
    public Player player;
    public Random rand;
    public UI ui;

    /* =================
       🔹 STATE MACHINE
       ================= */
    public GameState gameState = GameState.NORMAL; 
    private boolean showMessageGameOver = true;
    private int framesGameOver = 0;
    
    /* =====================
       🔹 GAME CONSTRUCTOR
       ===================== */
    public Game() {
        rand = new Random();
        addKeyListener(this);
        setPreferredSize(new Dimension(WIDTH * SCALE, HEIGHT * SCALE));
        initFrame();

        // Inicializando os recursos da instância
        image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        entities = new ArrayList<>();
        bullets = new ArrayList<>();
        enemies = new ArrayList<>();
        keys = new ArrayList<>();
        spritesheet = new Spritesheet("/spritesheet.png");

        Entity.initSprites(this);
        Tile.initTiles(this);

        player = new Player(150, 1, 16, 16, spritesheet.getSprite(32, 0, 16, 16), this);
        entities.add(player);

        world = new World("/level1.png", this);
        
        ui = new UI(this);

        this.setFocusable(true);
        this.requestFocus();
    }

    public void initFrame() {
        frame = new JFrame("Game #1");
        frame.add(this);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    /* ==================
       🔹 THREAD CONTROL
       ================== */
    public synchronized void start() {
        thread = new Thread(this);
        isRunning = true;
        thread.start();
    }

    public synchronized void stop() {
        isRunning = false;
        try {
            thread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

    public static void main(String args[]) {
        Game game = new Game();
        game.start();
    }

    /* ===============
       🔹 GAME UPDATE
       =============== */
    public void tick() {
        switch (gameState) {
            case NORMAL:
                // Atualiza entidades
                for (int i = 0; i < entities.size(); i++) {
                    Entity e = entities.get(i);
                    e.tick();
                }

                // Atualiza balas
                for (int i = 0; i < bullets.size(); i++) {
                    bullets.get(i).tick();
                }

                if (keys.size() == 3) {
                    System.out.println("Todas as chaves pegas");
                }

                if (enemies.size() == 0) {
                    curLevel++;
                    if (curLevel > maxLevel) {
                        curLevel = 1;
                    }
                    String newWorld = "level" + curLevel + ".png";
                    // CONSERTADO: Passa a própria instância de game para o restart estático trabalhar
                    World.restartGame(newWorld, this);
                }
                break;

            case GAME_OVER:
                this.framesGameOver++;
                if (this.framesGameOver == 35) {
                    this.framesGameOver = 0;
                    this.showMessageGameOver = !this.showMessageGameOver;
                }
                break;
                
            case MENU:
                break;
        }
    }

    /* ====================
       🔹 GAME RENDERING
       ==================== */
    public void render() {
        BufferStrategy bs = this.getBufferStrategy();
        if (bs == null) {
            this.createBufferStrategy(3);
            return;
        }

        Graphics g = image.getGraphics();
        g.setColor(new Color(0, 0, 0));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // Renderiza elementos base do mundo
        world.render(g);
        for (int i = 0; i < entities.size(); i++) {
            entities.get(i).render(g);
        }

        for (int i = 0; i < bullets.size(); i++) {
            bullets.get(i).render(g);
        }

        ui.render(g);
        g.dispose();
        
        g = bs.getDrawGraphics();
        g.drawImage(image, 0, 0, WIDTH * SCALE, HEIGHT * SCALE, null);

        // Renderização de textos e telas estendidas
        g.setFont(new Font("arial", Font.BOLD, 17));
        g.setColor(Color.WHITE);
        g.drawString("Munição: " + player.ammo, 23, 55);
 
        // Renderização condicional por estado
        if (gameState == GameState.GAME_OVER) {
            Graphics2D g2 = (Graphics2D) g; 
            g2.setColor(new Color(0, 0, 0, 120)); 
            g2.fillRect(0, 0, WIDTH * SCALE, HEIGHT * SCALE);
            
            g.setFont(new Font("arial", Font.BOLD, 40));
            g.setColor(Color.WHITE);
            g.drawString("GAME OVER", (WIDTH * SCALE) / 2 - 115, (HEIGHT * SCALE) / 2 - 20);
            
            if (showMessageGameOver) {
                g.setFont(new Font("arial", Font.BOLD, 24));
                g.drawString("> Pressione ENTER para reiniciar <", (WIDTH * SCALE) / 2 - 205, (HEIGHT * SCALE) / 2 + 50);
            }
        }

        bs.show();
    }

    /* ==========================================================
       🔹 MAIN LOOP OF THE GAME
       ========================================================== */
    public void run() {
        long lastTime = System.nanoTime();
        double amountOfTicks = 60.0;
        double ns = 1000000000 / amountOfTicks;
        double delta = 0;
        int frames = 0;
        double timer = System.currentTimeMillis();
        requestFocus();

        while (isRunning) {
            long now = System.nanoTime();
            delta += (now - lastTime) / ns;
            lastTime = now;

            if (delta >= 1) {
                tick();
                render();
                frames++;
                delta--;
            }

            if (System.currentTimeMillis() - timer >= 1000) {
                System.out.println("FPS: " + frames);
                frames = 0;
                timer += 1000;
            }
        }
        stop();
    }

    /* =====================
       🔹 KEYBOARD CONTROL
       ===================== */
    public void keyPressed(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_D) {
            player.right = true;
        } else if (e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_A) {
            player.left = true;
        }

        if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_W) {
            player.up = true;
        } else if (e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_S) {
            player.down = true;
        }

        if (e.getKeyCode() == KeyEvent.VK_X) {
            player.shoot = true;
            System.out.println("X pressionado");
        }
        
        if (e.getKeyCode() == KeyEvent.VK_ENTER && gameState == GameState.GAME_OVER) {
            gameState = GameState.NORMAL;
            World.restartGame("level1.png", this);
        }
    }

    @Override
    public void keyReleased(KeyEvent e) {
        if (e.getKeyCode() == KeyEvent.VK_RIGHT || e.getKeyCode() == KeyEvent.VK_D) {
            player.right = false;
        } else if (e.getKeyCode() == KeyEvent.VK_LEFT || e.getKeyCode() == KeyEvent.VK_A) {
            player.left = false;
        }

        if (e.getKeyCode() == KeyEvent.VK_UP || e.getKeyCode() == KeyEvent.VK_W) {
            player.up = false;
        } else if (e.getKeyCode() == KeyEvent.VK_DOWN || e.getKeyCode() == KeyEvent.VK_S) {
            player.down = false;
        }
    }

    @Override
    public void keyTyped(KeyEvent e) {
        // Não implementado
    }

    /* =====================
       🔹 (GETTER E SETTER)
       ===================== */
    public GameState getGameState() {
        return this.gameState;
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }
}