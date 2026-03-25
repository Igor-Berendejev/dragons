package com.example.dragons.game.entity;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Dragon {
    private int lives;
    private int level;

    public boolean isCollapsing() {
        return lives < 3;
    }
}
