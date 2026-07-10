package com.vermeho.world;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.vermeho.main.Game;

public class Tile {

    public static BufferedImage TILE_FLOOR;
    public static BufferedImage TILE_WALL;
    
    private BufferedImage sprite;
    private int x, y;
    
    public Tile(int x, int y, BufferedImage sprite) {
        this.x = x;
        this.y = y;
        this.sprite = sprite;
    }
    
    public static void initTiles(Game game) {
        TILE_FLOOR = game.spritesheet.getSprite(0, 0, 16, 16);
        TILE_WALL  = game.spritesheet.getSprite(16, 0, 16, 16);
    }
    
    public void render(Graphics g) {
        g.drawImage(sprite, x - Camera.x, y - Camera.y, null);
    }
}