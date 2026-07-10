package com.vermeho.entities;

import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import com.vermeho.main.Game;
import com.vermeho.main.GameState; // IMPORTANTE: Importar o Enum do GameState
import com.vermeho.world.Camera;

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
    private int damageFrames = 10; 

    private Game game;

    // === CONSTRUTOR ===
    public Enemy(int x, int y, int width, int height, BufferedImage sprite, Game game) {
        super(x, y, width, height, null);
        this.game = game;
        this.setMask(4, 4, 8, 8);
        sprites = new BufferedImage[3];
        sprites[0] = game.spritesheet.getSprite(112, 16, 16, 16);       
        sprites[1] = game.spritesheet.getSprite(112 + 16, 16, 16, 16);  
        sprites[2] = game.spritesheet.getSprite(112 + 32, 16, 16, 16);  
    }

    // === ATUALIZAÇÃO DO INIMIGO ===
    public void tick() {
        if (!this.isColiddingWithPlayer()) {

            // --- MOVIMENTO EM DIREÇÃO AO JOGADOR ---

        	if (x < game.player.getX() && game.world.isFree((int) (x + speed), getY(), game.player)
                    && !isColidding((int) (x + speed), this.getY())) {
                x += speed;

            } else if (x > game.player.getX() && game.world.isFree((int) (x - speed), getY(), game.player)
                    && !isColidding((int) (x - speed), this.getY())) {
                x -= speed;
            }

            if (y < game.player.getY() && game.world.isFree(getX(), (int) (y + speed), game.player)
                    && !isColidding(this.getX(), (int) (y + speed))) {
                y += speed;

            } else if (y > game.player.getY() && game.world.isFree(getX(), (int) (y - speed), game.player)
                    && !isColidding(this.getX(), (int) (y - speed))) {
                y -= speed;
            }

        } else {
            // --- DANO AO JOGADOR ---
            if (game.rand.nextInt(100) < 10) {
                game.player.life -= game.rand.nextInt(3);
                game.player.isDamaged = true;
                if (game.player.life <= 0) {
                    game.setGameState(GameState.GAME_OVER);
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

        collidingBullet();

        if (getLife() <= 0) {
            destroySelf();
            return;
        }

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
        game.entities.remove(this);
        game.enemies.remove(this);
    }

    public void collidingBullet() {
        for (int i = 0; i < game.bullets.size(); i++) {
            Entity e = game.bullets.get(i);
            if (Entity.isColidding(this, e)) {
                isDamaged = true; 
                setLife(getLife() - 1);
                game.bullets.remove(i);
                return;
            }
        }
    }

    // === VERIFICA COLISÃO COM O JOGADOR ===
    public boolean isColiddingWithPlayer() {
        Rectangle enemyCurrent = new Rectangle(this.getX() + maskx, this.getY() + masky, maskw, maskh);
        Rectangle player = new Rectangle(game.player.getX(), game.player.getY(), 16, 16);
        return enemyCurrent.intersects(player);
    }

 // === VERIFICA COLISÃO ENTRE INIMIGOS ===
    public boolean isColidding(int xnext, int ynext) {
        Rectangle enemyCurrent = new Rectangle(xnext + maskx, ynext + masky, maskw, maskh);
        for (int i = 0; i < game.enemies.size(); i++) {
            Enemy e = game.enemies.get(i);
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
            spriteAtual = Entity.ENEMY_FEEDBACK;
        } else if (game.player.getY() < this.getY()) { spriteAtual = sprites[2];
        } else {spriteAtual = sprites[index];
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

