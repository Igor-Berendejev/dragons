package com.example.dragons.client.dragons.dto.artifact;

import java.math.BigDecimal;

public record PurchaseResultDto(boolean shoppingSuccess, BigDecimal gold, int lives, int level, int turn) {
}
