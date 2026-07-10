package com.vermeho.entities;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import com.vermeho.main.Game;
import com.vermeho.world.Camera;

public class KeyLevel extends Entity {

    public KeyLevel(int x, int y, int width, int height) {
       super(x, y, width, height, Entity.KEY_EN); 
        
        setMask(0, 0, width, height);
    }
    @Override
    
    public void render(Graphics g) {
     g.drawImage( Entity.KEY_EN, this.getX() - Camera.x, this.getY() - Camera.y, 12, 12, null );
    }
    
}