package com.example.dragons.game.entity;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DragonTest {

    @Test
    void healthTest() {
        var dragon = new Dragon(2, 1);
        assertTrue(dragon.isCollapsing());

        dragon.setLives(3);
        assertFalse(dragon.isCollapsing());
    }

}