package com.vermeho.entities;

import java.awt.image.BufferedImage;
import java.awt.*;
import com.vermeho.main.Game;
import com.vermeho.world.Camera;

public class KeyLevel extends Entity {

    // =========================
    // 🔹 SPRITE EXCLUSIVO
    // =========================
    public BufferedImage keySprite;

    /* =========================
       🔹 CONSTRUTOR
       ========================= */
    
    

    public KeyLevel(int x, int y, int width, int height) {
    	  super(x,y,width,height,null); // não usamos sprite genérico
          this.keySprite = Game.spritesheet.getSprite(144,32,16,16);
          setMask(0,0,width,height); // máscara de colisão ativa
      }
	
   
    

	/* =========================
       🔹 RENDERIZAÇÃO
       ========================= */
    @Override
    public void render(Graphics g) {
        g.drawImage(
            keySprite,
            this.getX() - Camera.x,
            this.getY() - Camera.y,
            12, // NOVA LARGURA
            12, // NOVA ALTURA
            null
        );
    }




	

}
