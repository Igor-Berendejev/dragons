package com.example.dragons.client.dragons.dto.mission;

import java.math.BigDecimal;

public record MessageDto(String adId, String message, BigDecimal reward, int expiresIn, String probability) {
}
