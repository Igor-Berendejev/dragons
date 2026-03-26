package com.example.dragons.game.service;

import com.example.dragons.client.dragons.MugloarDragonsClient;
import com.example.dragons.client.dragons.dto.artifact.ArtifactDto;
import com.example.dragons.client.dragons.dto.artifact.PurchaseResultDto;
import com.example.dragons.client.dragons.dto.game.GameDto;
import com.example.dragons.client.dragons.dto.mission.MessageDto;
import com.example.dragons.game.entity.Artifact;
import com.example.dragons.game.entity.Game;
import com.example.dragons.game.entity.Mission;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShopServiceTest {
    @Mock
    private MugloarDragonsClient dragonsClient;
    @InjectMocks
    private ShopService shopService;

    @Test
    void artifactsBoughtTest() {
        var game = prepareGame();
        var mission = prepareMission();
        mission.addArtifactIfPossible(prepareArtifact("ARTIFACT_1", "Sword", BigDecimal.ONE));
        mission.addArtifactIfPossible(prepareArtifact("ARTIFACT_2", "Armor", BigDecimal.TEN));

        when(dragonsClient.purchaseArtifact(anyString(), anyString()))
                .thenReturn(prepareResult(2, 1, 1))
                .thenReturn(prepareResult(5, 3, 100));

        shopService.buyRequiredArtifacts(game, mission);

        assertEquals(BigDecimal.TEN, game.getGold());
        assertEquals(100, game.getTurn());
        assertEquals(5, game.getDragon().getLives());
        assertEquals(3, game.getDragon().getLevel());
    }

    private Artifact prepareArtifact(String id, String name, BigDecimal cost) {
        return new Artifact(new ArtifactDto(id, name, cost));
    }

    private Mission prepareMission() {
        return new Mission(new MessageDto("MESSAGE_ID", "Do soething", BigDecimal.ONE, 4, "Likely"));
    }

    private Game prepareGame() {
        return new Game(new GameDto("GAME_ID", 3, BigDecimal.ZERO, 0, 0, 0, 0));
    }

    private PurchaseResultDto prepareResult(int lives, int level, int turn) {
        return new PurchaseResultDto(true, BigDecimal.TEN, lives, level, turn);
    }

}