package com.example.dragons.client.dragons.dto.game;

import java.math.BigDecimal;

public record GameDto(String gameId, int lives, BigDecimal gold, int level, float score, float highScore, int turn) {
}
