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
    private BufferedImage bulletSprite;
    private Game game;

    public BulletShoot(int x, int y, int width, int height, int dx, int dy, double spd, BufferedImage sprite, Game game) {
        super(x, y, width, height, sprite);
        this.dx = dx;
        this.dy = dy;
        this.game = game;
        this.bulletSprite = game.spritesheet.getSprite(96, 16, 16, 16);
    }

    public void tick() {
        int nextX = (int) (x + dx * spd);
        int nextY = (int) (y + dy * spd);
        
        if (game.world.isPlaceFree(nextX, nextY)) {
            x = nextX;
            y = nextY;
            traveled += Math.sqrt((dx * spd) * (dx * spd) + (dy * spd) * (dy * spd));
            
            if (traveled >= maxDistance) {
                destroyBullet();
                return;
            }
        } else {
            destroyBullet();
            return;
        }
    }
    
    private void destroyBullet() {
        game.entities.remove(this);
        game.bullets.remove(this);
    }
    
    public void render(Graphics g) {
        g.drawImage(bulletSprite, this.getX() - Camera.x, this.getY() - Camera.y, null);
    }
}