package com.vermeho.entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import com.vermeho.main.Game;
import com.vermeho.main.GameState; 
import com.vermeho.world.Camera;
import com.vermeho.world.World;

public class Player extends Entity {

    public int maskx = 2, masky = 4, maskw = 12, maskh = 12;

    public boolean right, up, left, down;

    // DIREÇÕES
    public static final int up_dir = 0;
    public static final int down_dir = 1;
    public static final int right_dir = 2;
    public static final int left_dir = 3;

    public int dir = right_dir;
    public double speed = 1.4;

    private int frames = 0, maxframes = 5, index = 0, maxindex = 3;
    private boolean moved = false;

    private BufferedImage[] upPlayer, downPlayer, rightPlayer, leftPlayer;
    private BufferedImage playerDamage;

    private boolean hasGun = false;
    public boolean shoot = false;
    public int ammo = 0;
    public int keys = 0; 
    public boolean isDamaged = false;
    private int damageFrames = 0;
    public double life = 100, maxLife = 100;
    private Game game;

    // =====================
    //       CONSTRUTOR
    // =====================
    
    public Player(int x, int y, int width, int height, BufferedImage sprite, Game game) {
        super(x, y, width, height, sprite);
        this.game = game;

        upPlayer = new BufferedImage[4];
        downPlayer = new BufferedImage[4];
        rightPlayer = new BufferedImage[4];
        leftPlayer = new BufferedImage[4];

        playerDamage = game.spritesheet.getSprite(0, 16, 16, 16);

        for (int i = 0; i < 4; i++) {
            upPlayer[i] = game.spritesheet.getSprite(32 + (i * 16), 32, 16, 16);
            downPlayer[i] = game.spritesheet.getSprite(32 + (i * 16), 48, 16, 16);
            rightPlayer[i] = game.spritesheet.getSprite(32 + (i * 16), 0, 16, 16);
            leftPlayer[i] = game.spritesheet.getSprite(32 + (i * 16), 16, 16, 16);
        }
    }

    // ===============================
    //    ATUALIZAÇÃO A CADA FRAME
    // ===============================
    public void tick() {
        collectItems();
        movePlayer();
        animatePlayer();
        handleDamage();
        handleShooting();

        if (life <= 0) {
            // ALTERADO: Agora altera o estado do jogo usando o Enum seguro e não mais uma String estática
            game.setGameState(GameState.GAME_OVER);
        }

        updateCamera();
    }

    // ========================
    //    COLETA DE ITENS
    // ========================
    private void collectItems() {
        for (int i = 0; i < game.entities.size(); i++) {
            Entity e = game.entities.get(i);

            if (e instanceof Lifepack && Entity.isColidding(this, e)) {
                life += 10;
                if (life > maxLife) life = maxLife;
                game.entities.remove(i);
                break;
            }

            if (e instanceof Weapon && Entity.isColidding(this, e)) {
                hasGun = true;
                System.out.println("Pegou o Livro");
                game.entities.remove(i);
                break;
            }

            if (e instanceof Bullet && Entity.isColidding(this, e)) {
                ammo += 20;
                System.out.println("Munição atual: " + ammo);
                game.entities.remove(i); 
                shoot = false;
                break;
            }

            if (e instanceof KeyLevel && Entity.isColidding(this, e)) {
                keys++;
                System.out.println("Chaves total: " + keys);
                game.entities.remove(i);
                break;
            }
        }
    }

    // ======================
    //     MOVIMENTAÇÃO
    // ======================
    private void movePlayer() {
        moved = false;

        if (right && game.world.isFree((int) (x + speed), this.getY(), this)) {
            moved = true;
            dir = right_dir;
            x += speed;
        } else if (left && game.world.isFree((int) (x - speed), this.getY(), this)) {
            moved = true;
            dir = left_dir;
            x -= speed;
        }

        if (up && game.world.isFree(this.getX(), (int) (y - speed), this)) {
            moved = true;
            dir = up_dir;
            y -= speed;
        } else if (down && game.world.isFree(this.getX(), (int) (y + speed), this)) {
            moved = true;
            dir = down_dir;
            y += speed;
        }
    }

    // ================
    //     ANIMAÇÃO
    // ================
    private void animatePlayer() {
        if (moved) {
            frames++;
            if (frames == maxframes) {
                frames = 0;
                index++;
                if (index > maxindex) index = 0;
            }
        }
    }

    // =======================
    //     MANEJO DE DANO
    // =======================
    private void handleDamage() {
        if (isDamaged) {
            damageFrames++;
            if (damageFrames >= 5) {
                damageFrames = 0;
                isDamaged = false;
            }
        }
    }

    // ========================
    //     DISPARO DE BALAS
    // ========================
    private void handleShooting() {
        if (shoot && hasGun && ammo > 0) {
            ammo--;
            shoot = false;

            int dx = 0, dy = 0;
            int px = this.getX(), py = this.getY();

            switch (dir) {
                case up_dir: dy = -1; break;
                case down_dir: dy = 1; break;
                case right_dir: dx = 1; break;
                case left_dir: dx = -1; break;
            }

            if (dx != 0) px += dx * 8;
            if (dy != 0) py += dy * 8;

            // ALTERADO: O construtor da BulletShoot agora exige receber a instância 'game' no final
            BulletShoot bullet = new BulletShoot(px, py, 4, 4, dx, dy, 4.0, Entity.BULLET_EN, game);
            game.bullets.add(bullet); // ALTERADO: Adiciona na lista da instância ativa
            System.out.println("Atirando! Munição restante: " + ammo);
        }
    }

 // ===========================
    //     ATUALIZA CÂMERA
    // ========================
    private void updateCamera() {
        // ALTERADO: Removeu o static das variáveis de tamanho globais do Game (game.WIDTH e game.HEIGHT se não forem estáticas finais)
        // Nota: Mantido Game.WIDTH maiúsculo assumindo que são constantes 'public static final int' (o que é permitido e correto)
        Camera.x = Camera.clamp(this.getX() - (Game.WIDTH / 2), 0, World.WIDTH * 16 - Game.WIDTH);
        Camera.y = Camera.clamp(this.getY() - (Game.HEIGHT / 2), 0, World.HEIGHT * 16 - Game.HEIGHT);
    }

    // =====================
    //     RENDERIZAÇÃO
    // =====================
    public void render(Graphics g) {
        if (!isDamaged) {
            BufferedImage[] currentDir = null;
            switch (dir) {
                case right_dir: currentDir = rightPlayer; break;
                case left_dir: currentDir = leftPlayer; break;
                case up_dir: currentDir = upPlayer; break;
                case down_dir: currentDir = downPlayer; break;
            }
            g.drawImage(currentDir[index], this.getX() - Camera.x, this.getY() - Camera.y, null);

            if (hasGun) {
                switch (dir) {
                    case right_dir: g.drawImage(Entity.GUN_RIGHT, this.getX() + 14 - Camera.x, this.getY() - Camera.y, null); break;
                    case left_dir: g.drawImage(Entity.GUN_LEFT, this.getX() - 14 - Camera.x, this.getY() - Camera.y, null); break;
                    case up_dir: g.drawImage(Entity.GUN_UP, this.getX() - Camera.x, this.getY() - 14 - Camera.y, null); break;
                    case down_dir: g.drawImage(Entity.GUN_DONW, this.getX() - Camera.x, this.getY() + 17 - Camera.y, null); break;
                }
            }
        } else {
            g.drawImage(playerDamage, this.getX() - Camera.x, this.getY() - Camera.y, null);
        }
    }
}