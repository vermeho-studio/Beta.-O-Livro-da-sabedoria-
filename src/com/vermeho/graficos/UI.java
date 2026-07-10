package com.vermeho.graficos;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

import com.vermeho.main.Game;

public class UI {

    private Game game;
    public UI(Game game) {
        this.game = game;
    }

    public void render(Graphics g) {
        g.setColor(Color.red);
        g.fillRect(8, 4, 50, 8);
        
        g.setColor(Color.GREEN);
        g.fillRect(8, 4, (int)((game.player.life / game.player.maxLife) * 50), 8);
        
        g.setColor(Color.white);
        g.setFont(new Font("arial", Font.BOLD, 8));
        g.drawString((int) game.player.life + "/" + (int) game.player.maxLife, 8, 12);
    }
    
}