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
import com.vermeho.world.World;

public class Game extends Canvas implements Runnable, java.awt.event.KeyListener {

    private static final long serialVersionUID = 1L;

    /* ============================
       🔹 MAIN ATTRIBUTES
       ============================ */
    public static JFrame frame;
    private Thread thread;
    private boolean isRunning = true;

    public static final int WIDTH = 320;
    public static final int HEIGHT = 240;

	private static final Graphics2D Graphics2D = null;
    public final int SCALE = 3;

    private BufferedImage image;
    private int CUR_LEVEL = 1, MAX_LEVEL = 2;

    public static List<Entity> entities;
    public static List<BulletShoot> bullets;
    public static List<Enemy> enemies;
    public static List<KeyLevel> key;

    public static Spritesheet spritesheet;
    public static World world;
    public static Player player;

    public static Random rand;
    public UI ui;

    public static String gameState = "NORMAL"; // sempre começa como NORMAL

    /* ============================
       🔹 MAIN ATTRIBUTES
       ============================ */
    public Game() {
        rand = new Random();
        addKeyListener(this);
        setPreferredSize(new Dimension(WIDTH * SCALE, HEIGHT * SCALE));
        initFrame();

        // Initializing resources
        ui = new UI();
        image = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        entities = new ArrayList<>();
        bullets = new ArrayList<>();
        enemies = new ArrayList<>();
        key = new ArrayList<>();
        spritesheet = new Spritesheet("/spritesheet.png");

        // Player creation
        player = new Player(150, 1, 16, 16, spritesheet.getSprite(32, 0, 16, 16));
        entities.add(player);

        // Carrying the world
        world = new World("/level1.png");

        this.setFocusable(true);
        this.requestFocus();
    }

    /* ============================
       🔹 WINDOW CONFIGURATION
       ============================ */
    public void initFrame() {
        frame = new JFrame("Game #1");
        frame.add(this);
        frame.setResizable(false);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }

    /* ============================
       🔹 THREAD CONTROL
       ============================ */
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

    /* ============================
       🔹 MAIN METHOD
       ============================ */
    public static void main(String args[]) {
        Game game = new Game();
        game.start();
    }

    /* ============================
       🔹 GAME UPDATE
       ============================ */
    public void tick() {
        if (gameState.equals("NORMAL")) {
            // Atualiza entidades
            for (int i = 0; i < entities.size(); i++) {
                Entity e = entities.get(i);
                e.tick();
            }

            // Atualiza balas
            for (int i = 0; i < bullets.size(); i++) {
                bullets.get(i).tick();
            }

            if (key.size() == 3) {
                System.out.println("Todas as chaves pegas");
            }

            if (enemies.size() == 0) {
                // Avançar de level
                CUR_LEVEL++;
                if (CUR_LEVEL > MAX_LEVEL) {
                    CUR_LEVEL = 1;
                }
                String newWorld = "level" + CUR_LEVEL + ".png";
                World.restartGame(newWorld);
            }

        } else if (gameState.equals("GAME_OVER")) {
            System.out.println("Game Over");
        }
    }

    /* ============================
       🔹 GAME RENDERING
       ============================ */
    public void render() {
        BufferStrategy bs = this.getBufferStrategy();
        if (bs == null) {
            this.createBufferStrategy(3);
            return;
        }

        Graphics g = image.getGraphics();
        g.setColor(new Color(0, 0, 0));
        g.fillRect(0, 0, WIDTH, HEIGHT);

        // Renderiza mundo e entidades
        world.render(g);
        for (int i = 0; i < entities.size(); i++) {
            Entity e = entities.get(i);
            e.render(g);
        }

        for (int i = 0; i < bullets.size(); i++) {
            bullets.get(i).render(g);
        }

        // Renderiza UI
        ui.render(g);
        /***/
        g.dispose();
        g = bs.getDrawGraphics();
        g.drawImage(image, 0, 0, WIDTH * SCALE, HEIGHT * SCALE, null);

        // Exibe munição do jogador
        g.setFont(new Font("arial", Font.BOLD, 17));
        g.setColor(Color.white);
        g.drawString("Munição: " + player.ammo, 23, 55);

        if (gameState.equals("GAME_OVER")) {
        	Graphics2D g2 = (Graphics2D) g; 
        		g2.setColor(new Color(0,0,0,100)) ; 
        		g2.fillRect(0, 0, WIDTH*SCALE , HEIGHT*SCALE );
            g.setFont(new Font("arial", Font.BOLD, 40));
            g.setColor(Color.WHITE);
            g.drawString("GAME OVER", WIDTH  + 35 , HEIGHT );
            g.drawString("Prescione ENTER para reiniciar", WIDTH  - 140 , HEIGHT + 70 );
        }

        bs.show();
    }

    /* ============================
       🔹 MAIN LOOP OF THE GAME
       ============================ */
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

    /* ============================
       🔹 CONTROLE DO TECLADO
       ============================ */
    @Override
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
}
