package com.game.logistics.controller;

public interface GameEventListener {
    void onGameStateUpdated();
    void onGameOver();
}
