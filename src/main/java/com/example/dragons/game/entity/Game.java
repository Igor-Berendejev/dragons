package com.example.dragons.game.entity;

import com.example.dragons.client.dragons.dto.artifact.PurchaseResultDto;
import com.example.dragons.client.dragons.dto.game.GameDto;
import com.example.dragons.client.dragons.dto.mission.MissionResultDto;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class Game {
    private final String id;
    private BigDecimal gold;
    private float score;
    private float highScore;
    private int turn;
    private Dragon dragon;

    public Game(GameDto dto) {
        this.id = dto.gameId();
        this.gold = dto.gold();
        this.score = dto.score();
        this.highScore = dto.highScore();
        this.turn = dto.turn();
        this.dragon = new Dragon(dto.lives(), dto.level());
    }

    public void update(PurchaseResultDto dto) {
        this.gold = dto.gold();
        this.turn = dto.turn();
        this.dragon.setLevel(dto.level());
        this.dragon.setLives(dto.lives());
    }
    public void update(MissionResultDto dto) {
        this.gold = dto.gold();
        this.turn = dto.turn();
        this.score = dto.score();
        this.highScore = dto.highScore();
        this.dragon.setLives(dto.lives());
    }

    @Override
    public String toString() {
        return "GAME: " + id +
                " | gold: " + gold +
                " | score: " + score +
                " | lives: " + dragon.getLives();
    }
}
