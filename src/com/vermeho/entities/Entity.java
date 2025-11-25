package com.vermeho.entities;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import com.vermeho.main.Game;
import com.vermeho.world.Camera;

public class Entity {

    // ================= SPRITES =================
    public static BufferedImage LIFEPACK_EN = Game.spritesheet.getSprite(6 * 16, 0, 16, 16);
    public static BufferedImage WEAPON_EN   = Game.spritesheet.getSprite(7 * 16, 0, 16, 16);
    public static BufferedImage BULLET_EN   = Game.spritesheet.getSprite(6 * 16, 16, 16, 16);
    public static BufferedImage ENEMY_EN    = Game.spritesheet.getSprite(7 * 16, 16, 17, 16);
    public static BufferedImage ENEMY_UP    = Game.spritesheet.getSprite(128, 16, 17, 16);
    public static BufferedImage ENEMY_FEEDBACK = Game.spritesheet.getSprite(16, 16, 16, 16);
    public static BufferedImage GUN_RIGHT   = Game.spritesheet.getSprite(9 * 16, 0, 16, 16);
    public static BufferedImage GUN_LEFT    = Game.spritesheet.getSprite(9 * 16 ,0, 16, 16);
    public static BufferedImage GUN_UP    = Game.spritesheet.getSprite(8 * 16 ,0, 16, 16);
    public static BufferedImage GUN_DONW    = Game.spritesheet.getSprite(8 * 16 ,0, 16, 16);
    public static BufferedImage KEY_EN    = Game.spritesheet.getSprite(144 ,32, 16, 16);

    
    // ================= POSIÇÃO =================
    protected double x;
    protected double y;

    // ================= TAMANHO =================
    protected int width;
    protected int height;

    // ================= MÁSCARA DE COLISÃO =================
    protected int maskx = 0;
    protected int masky = 0;
    protected int maskw;
    protected int maskh;

    // ================= SPRITE =================
    private BufferedImage sprite;

    // ================= CONSTRUTOR =================
    public Entity(int x, int y, int width, int height, BufferedImage sprite) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.sprite = sprite;

        // Por padrão, a máscara tem o mesmo tamanho do sprite
        this.maskw = width;
        this.maskh = height;
    }

    // ================= DEFINIR MÁSCARA =================
    public void setMask(int maskx, int masky, int mwidth, int mheight) {
        this.maskx = maskx;
        this.masky = masky;
        this.maskw = mwidth;
        this.maskh = mheight;
    }

    // ================= GETTERS E SETTERS =================
    public void setX(int newX) {
        this.x = newX;
    }

    public void setY(int newY) {
        this.y = newY;
    }

    public int getX() {
        return (int) this.x;
    }

    public int getY() {
        return (int) this.y;
    }

    public int getWidth() {
        return this.width;
    }

    public int getHeight() {
        return this.height;
    }

    // ================= TICK (ATUALIZAÇÃO) =================
    public void tick() {
        // Vazio — subclasses definem comportamento
    }

    // ================= COLISÃO ENTRE ENTIDADES =================
    public static boolean isColidding(Entity e1, Entity e2) {
        Rectangle e1Mask = new Rectangle(e1.getX() + e1.maskx, e1.getY() + e1.masky, e1.maskw, e1.maskh);
        Rectangle e2Mask = new Rectangle(e2.getX() + e2.maskx, e2.getY() + e2.masky, e2.maskw, e2.maskh);

        return e1Mask.intersects(e2Mask);
    }

    // ================= RENDERIZAÇÃO =================
    public void render(Graphics g) {
        // Desenha o sprite
        g.drawImage(sprite, this.getX() - Camera.x, this.getY() - Camera.y, null);

        // Visualizar máscara — apenas para debug
        // g.setColor(Color.RED);
        // g.drawRect(this.getX() + maskx - Camera.x, this.getY() + masky - Camera.y, maskw, maskh);
    }
}