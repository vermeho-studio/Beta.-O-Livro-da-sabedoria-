package com.vermeho.entities;

import java.awt.image.BufferedImage;
import java.awt.Graphics;
import com.vermeho.main.Game;
import com.vermeho.world.Camera;

public class BulletShoot extends Entity {

    private int dx;
    private int dy;
    private double spd = 1;

    private int life = 10, curlife = 0;
    
    private int maxDistance = 300;
    private double traveled = 0;

    // Sprite da bala
    private BufferedImage bulletSprite;

    public BulletShoot(int x, int y, int width, int height, int dx, int dy, double spd, BufferedImage sprite) {
        super(x, y, width, height, sprite);
        this.dx = dx;
        this.dy = dy;

        // Define o sprite da bala
        this.bulletSprite = Game.spritesheet.getSprite(96, 16, 16, 16);

        
    }

    public void tick() {
        // Movimento da bala
        x += dx * spd;
        y += dy * spd;
        
        
        // Remove a bala se atingir distância máxima
        if (traveled >= maxDistance) {
            Game.entities.remove(this);
            return;
        }
    }
    public void render(Graphics g) {
        g.drawImage(bulletSprite, this.getX() - Camera.x, this.getY() - Camera.y, null);
    }

}
