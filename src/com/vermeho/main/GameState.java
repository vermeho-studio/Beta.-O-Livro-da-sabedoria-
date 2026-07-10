package com.vermeho.main;

/**
 * Define os estados possíveis e válidos do fluxo da aplicação.
 * Impede strings erradas e agiliza a verificação de tipo em tempo de compilação.
 */
public enum GameState {
    MENU,
    NORMAL,
    GAME_OVER
}