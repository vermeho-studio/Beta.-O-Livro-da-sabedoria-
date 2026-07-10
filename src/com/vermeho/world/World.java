package com.vermeho.world;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.ArrayList;

import javax.imageio.ImageIO;

import com.vermeho.entities.Bullet;
import com.vermeho.entities.Enemy;
import com.vermeho.entities.Entity;
import com.vermeho.entities.KeyLevel;
import com.vermeho.entities.Lifepack;
import com.vermeho.entities.Player;
import com.vermeho.entities.Weapon;
import com.vermeho.graficos.Spritesheet;
import com.vermeho.main.Game;

public class World {

    public int heightConst = 0;
    public Tile[] tiles;
    public static int WIDTH, HEIGHT; 
    public static final int TILE_SIZE = 16;

    // ALTERADO: Guardar a instância local do Game
    private Game game;

    // ==================
    //     CONSTRUTOR
    // ==================
    
    public World(String path, Game game) {
        this.game = game;
        try {
            BufferedImage map = ImageIO.read(getClass().getResource(path));
            int[] pixels = new int[map.getWidth() * map.getHeight()];
            WIDTH = map.getWidth();
            HEIGHT = map.getHeight();
            tiles = new Tile[map.getWidth() * map.getHeight()];

            map.getRGB(0, 0, map.getWidth(), map.getHeight(), pixels, 0, map.getWidth());

            for (int xx = 0; xx < map.getWidth(); xx++) {
                for (int yy = 0; yy < map.getHeight(); yy++) {

                    int pixelAtual = pixels[xx + (yy * map.getWidth())];
                    tiles[xx + (yy * WIDTH)] = new FloorTile(xx * 16, yy * 16, Tile.TILE_FLOOR);

                    // Floor
                    if (pixelAtual == 0xFF000000) {
                        tiles[xx + (yy * WIDTH)] = new FloorTile(xx * 16, yy * 16, Tile.TILE_FLOOR);

                    // Parede
                    } else if (pixelAtual == 0xffffffff) {
                        tiles[xx + (yy * WIDTH)] = new WallTile(xx * 16, yy * 16, Tile.TILE_WALL);

                    // Player
                    } else if (pixelAtual == 0xFF7F0000) {
                        game.player.setX(xx * 16);
                        game.player.setY(yy * 16);

                    // Enemy
                    } else if (pixelAtual == 0XFF00FF21) {
                        Enemy en = new Enemy(xx * 16, yy * 16, 16, 16, Entity.ENEMY_EN, game);
                        game.entities.add(en);
                        game.enemies.add(en);

                    // Weapon
                    } else if (pixelAtual == 0xFF008080) {
                        game.entities.add(new Weapon(xx * 16, yy * 16, 16, 16, Entity.WEAPON_EN));

                    // Lifepack
                    } else if (pixelAtual == 0xFFFF00DC) {
                        Lifepack pack = new Lifepack(xx * 16, yy * 16, 16, 16, Entity.LIFEPACK_EN);
                        game.entities.add(pack);

                    // Bullet
                    } else if (pixelAtual == 0xFF00137F) {
                        game.entities.add(new Bullet(xx * 16, yy * 16, 16, 16, Entity.BULLET_EN));
                        
                    // KeyLevel
                    } else if (pixelAtual == 0xFFFFFF2F) {
                        game.entities.add(new KeyLevel(xx * 16, yy * 16, 16, 16));
                    }
                }
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // =======================================
    //     VERIFICA SE A POSIÇÃO ESTÁ LIVRE 
    // =======================================

    public boolean isFree(int nextX, int nextY, Player player) {
        int x1 = (nextX + player.maskx) / 16;
        int y1 = (nextY + player.masky) / 16;

        int x2 = (nextX + player.maskx + player.maskw - 1) / 16;
        int y2 = (nextY + player.masky) / 16;

        int x3 = (nextX + player.maskx) / 16;
        int y3 = (nextY + player.masky + player.maskh - 1) / 16;

        int x4 = (nextX + player.maskx + player.maskw - 1) / 16;
        int y4 = (nextY + player.masky + player.maskh - 1) / 16;

        // Proteção contra saída dos limites do mapa
        if (x1 < 0 || x2 >= WIDTH || y1 < 0 || y4 >= HEIGHT) return false;

        return !(tiles[x1 + y1 * WIDTH] instanceof WallTile ||
                 tiles[x2 + y2 * WIDTH] instanceof WallTile ||
                 tiles[x3 + y3 * WIDTH] instanceof WallTile ||
                 tiles[x4 + y4 * WIDTH] instanceof WallTile);
    }
  
    public boolean isPlaceFree(int nextX, int nextY) {
        int tileX = nextX / 16;
        int tileY = nextY / 16;
        if (tileX < 0 || tileX >= WIDTH || tileY < 0 || tileY >= HEIGHT) {
            return false;
        }
                return !(tiles[tileX + (tileY * WIDTH)] instanceof WallTile);
    }

    // =======================
    //    REINICIAR O JOGO
    // =======================

    public static void restartGame(String level, Game game) {
        game.entities.clear();
        game.enemies.clear();
        game.bullets.clear();
        game.entities = new ArrayList<Entity>();
        game.enemies = new ArrayList<Enemy>();
        game.spritesheet = new Spritesheet("/spritesheet.png");
        game.player = new Player(0, 0, 16, 16, game.spritesheet.getSprite(32, 0, 16, 16), game);
        game.entities.add(game.player);
        game.world = new World("/" + level, game);
    }

    // ===============
    //     RENDER
    // ===============
    public void render(Graphics g) {
        int xstart = Camera.x >> 4;
        int ystart = Camera.y >> 4;

        int xfinal = xstart + (Game.WIDTH >> 4);
        int yfinal = ystart + (Game.HEIGHT >> 4);

        for (int xx = xstart; xx <= xfinal; xx++) {
            for (int yy = ystart; yy <= yfinal; yy++) {
                if (xx < 0 || yy < 0 || xx >= WIDTH || yy >= HEIGHT) continue;

                Tile tile = tiles[xx + (yy * WIDTH)];
                tile.render(g);
            }
        }
    }
}