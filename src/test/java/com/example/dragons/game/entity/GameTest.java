package com.example.dragons.game.entity;

import com.example.dragons.client.dragons.dto.artifact.PurchaseResultDto;
import com.example.dragons.client.dragons.dto.game.GameDto;
import com.example.dragons.client.dragons.dto.mission.MissionResultDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class GameTest {

    private Game prepareForTest() {
        var dto = new GameDto("ID",
                2,
                BigDecimal.ZERO,
                1,
                1.0f,
                1.0f,
                1);

        return new Game(dto);
    }

    @Test
    void purchaseUpdateTest() {
        var purchase = new PurchaseResultDto(true, BigDecimal.TEN, 2, 2, 2);
        var game = prepareForTest();
        game.update(purchase);

        assertEquals(purchase.gold(), game.getGold());
        assertEquals(purchase.turn(), game.getTurn());
        assertEquals(purchase.level(), game.getDragon().getLevel());
        assertEquals(purchase.lives(), game.getDragon().getLives());
    }

    @Test
    void missionsUpdateTest() {
        var mission = new MissionResultDto(true, 2, BigDecimal.TEN, 50.0f, 50.0f, 3, "Completed");
        var game = prepareForTest();
        game.update(mission);

        assertEquals(mission.gold(), game.getGold());
        assertEquals(mission.turn(), game.getTurn());
        assertEquals(mission.score(), game.getScore());
        assertEquals(mission.highScore(), game.getHighScore());
        assertEquals(mission.lives(), game.getDragon().getLives());
    }

}