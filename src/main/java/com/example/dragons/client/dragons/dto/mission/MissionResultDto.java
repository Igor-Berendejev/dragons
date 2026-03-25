package com.example.dragons.client.dragons.dto.mission;

import java.math.BigDecimal;

public record MissionResultDto(boolean success, int lives, BigDecimal gold, float score, float highScore, int turn, String message) {
}
