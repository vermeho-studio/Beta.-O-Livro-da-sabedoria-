package com.vermeho.entities;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import com.vermeho.main.Game;
import com.vermeho.world.Camera;
import com.vermeho.world.World;

public class Enemy extends Entity {

    // === ÁREA DE COLISÃO DO INIMIGO ===
    public int maskx = 8;
    public int masky = 8;
    public int maskw = 10;
    public int maskh = 10;

    private double speed = 0.6;

    private int frames = 0, maxframes = 20, index = 0, maxindex = 1;
    private BufferedImage[] sprites;

    public int Life = 10;
    public boolean isDead = false;

    // === CONTROLE DE DANO ===
    private boolean isDamaged = false;
    private int damageCurrent = 0;
    private int damageFrames = 10; // tempo do feedback

    // === CONSTRUTOR ===
    public Enemy(int x, int y, int width, int height, BufferedImage sprite) {
        super(x, y, width, height, null);
        this.setMask(4, 4, 8, 8);

        // Sprites normais do inimigo (2 frames + 1 costas)
        sprites = new BufferedImage[3];
        sprites[0] = Game.spritesheet.getSprite(112, 16, 16, 16);       // Frame 1
        sprites[1] = Game.spritesheet.getSprite(112 + 16, 16, 16, 16);  // Frame 2
        sprites[2] = Game.spritesheet.getSprite(112 + 32, 16, 16, 16);  // Sprite costas
    }

    // === ATUALIZAÇÃO DO INIMIGO ===
    public void tick() {
        if (!this.isColiddingWithPlayer()) {

            // --- MOVIMENTO EM DIREÇÃO AO JOGADOR ---
            if (x < Game.player.getX() && World.isFree((int) (x + speed), getY())
                    && !isColidding((int) (x + speed), this.getY())) {
                x += speed;

            } else if (x > Game.player.getX() && World.isFree((int) (x - speed), getY())
                    && !isColidding((int) (x - speed), this.getY())) {
                x -= speed;
            }

            if (y < Game.player.getY() && World.isFree(getX(), (int) (y + speed))
                    && !isColidding(this.getX(), (int) (y + speed))) {
                y += speed;

            } else if (y > Game.player.getY() && World.isFree(getX(), (int) (y - speed))
                    && !isColidding(this.getX(), (int) (y - speed))) {
                y -= speed;
            }

        } else {
            // --- DANO AO JOGADOR ---
            if (Game.rand.nextInt(100) < 10) {
                Game.player.life -= Game.rand.nextInt(3);
                Game.player.isDamaged = true;
                if (Game.player.life <= 0) {
                    // Game over!
                }
            }
        }

        // --- ANIMAÇÃO ---
        frames++;
        if (frames == maxframes) {
            frames = 0;
            index++;
            if (index > maxindex)
                index = 0;
        }

        // Verifica colisão com balas
        collidingBullet();

        // Se a vida zerou, remove o inimigo
        if (getLife() <= 0) {
            destroySelf();
            return;
        }

        // Controle do feedback visual de dano
        if (isDamaged) {
            damageCurrent++;
            if (damageCurrent >= damageFrames) {
                damageCurrent = 0;
                isDamaged = false;
            }
        }
    }

    public boolean isDead() {
        return getLife() <= 0;
    }

    public void destroySelf() {
        Game.entities.remove(this);
        Game.enemies.remove(this);
    }

    public void collidingBullet() {
        for (int i = 0; i < Game.bullets.size(); i++) {
            Entity e = Game.bullets.get(i);
            if (Entity.isColidding(this, e)) {
                isDamaged = true; // ativa o feedback visual
                setLife(getLife() - 1);
                Game.bullets.remove(i);
                return;
            }
        }
    }

    // === VERIFICA COLISÃO COM O JOGADOR ===
    public boolean isColiddingWithPlayer() {
        Rectangle enemyCurrent = new Rectangle(this.getX() + maskx, this.getY() + masky, maskw, maskh);
        Rectangle player = new Rectangle(Game.player.getX(), Game.player.getY(), 16, 16);
        return enemyCurrent.intersects(player);
    }

    // === VERIFICA COLISÃO ENTRE INIMIGOS ===
    public boolean isColidding(int xnext, int ynext) {
        Rectangle enemyCurrent = new Rectangle(xnext + maskx, ynext + masky, maskw, maskh);
        for (int i = 0; i < Game.enemies.size(); i++) {
            Enemy e = Game.enemies.get(i);
            if (e == this)
                continue;

            Rectangle targetEnemy = new Rectangle(e.getX() + e.maskx, e.getY() + e.masky, e.maskw, e.maskh);
            if (enemyCurrent.intersects(targetEnemy)) {
                return true;
            }
        }
        return false;
    }

    // === DESENHA O INIMIGO NA TELA ===
    @Override
    public void render(Graphics g) {
        BufferedImage spriteAtual;

        if (isDamaged) {
            // Quando o inimigo leva dano, desenha sprite de feedback
            spriteAtual = Entity.ENEMY_FEEDBACK;
        } else if (Game.player.getY() < this.getY()) {
            // Se o jogador está acima, inimigo de costas
            spriteAtual = sprites[2];
        } else {
            // Caso contrário, animação normal
            spriteAtual = sprites[index];
        }

        g.drawImage(spriteAtual, this.getX() - Camera.x, this.getY() - Camera.y, null);
    }

    public int getLife() {
        return Life;
    }

    public void setLife(int life) {
        Life = life;
    }
}
