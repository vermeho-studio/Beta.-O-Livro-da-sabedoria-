package com.vermeho.entities;

import java.awt.image.BufferedImage;

public class Bullet extends Entity {

    // === CONSTRUTOR PRINCIPAL ===
    // Responsável por criar uma bala no jogo.
    public Bullet(int x, int y, int width, int height, BufferedImage sprite) {
        super(x, y, width, height, sprite);
    }

	public static int size() {
		// TODO Auto-generated method stub
		return 0;
	}
}

