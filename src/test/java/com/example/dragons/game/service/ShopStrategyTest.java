package com.example.dragons.game.service;

import com.example.dragons.client.dragons.MugloarDragonsClient;
import com.example.dragons.client.dragons.dto.artifact.ArtifactDto;
import com.example.dragons.client.dragons.dto.game.GameDto;
import com.example.dragons.client.dragons.dto.mission.MessageDto;
import com.example.dragons.client.dragons.dto.mission.Risk;
import com.example.dragons.game.entity.Artifact;
import com.example.dragons.game.entity.Game;
import com.example.dragons.game.entity.Mission;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ShopStrategyTest {
    private static final String GAME_ID = "GAME_ID";
    @Mock
    private MugloarDragonsClient dragonsClient;
    @InjectMocks
    private ShopStrategy shopStrategy;

    @Test
    void notEnoughGoldTest() {
        var game = prepareGame(GAME_ID, BigDecimal.valueOf(49), 3);

        shopStrategy.assignArtifacts(game, Collections.emptyList());

        verifyNoInteractions(dragonsClient);
    }

    @Test
    void noAffordableArtifactsTest() {
        var game = prepareGame(GAME_ID, BigDecimal.valueOf(70), 3);
        var mission = prepareMission("Deliver", BigDecimal.TEN, Risk.RISKY, 6);

        when(dragonsClient.getAvailableArtifacts(anyString()))
                .thenReturn(new ArtifactDto[]{prepareArtifact("Wings", BigDecimal.valueOf(100))});

        shopStrategy.assignArtifacts(game, List.of(mission));

        assertTrue(mission.getRequiredArtifacts().isEmpty());
    }

    @Test
    void tooOldMissionTest() {
        var game = prepareGame(GAME_ID, BigDecimal.valueOf(70), 3);
        var mission = prepareMission("Deliver", BigDecimal.TEN, Risk.RISKY, 2);

        when(dragonsClient.getAvailableArtifacts(anyString()))
                .thenReturn(new ArtifactDto[]{prepareArtifact("Wings", BigDecimal.valueOf(50))});

        shopStrategy.assignArtifacts(game, List.of(mission));

        assertTrue(mission.getRequiredArtifacts().isEmpty());
    }

    @Test
    void dragonHealedTest() {
        var game = prepareGame(GAME_ID, BigDecimal.valueOf(70), 2);
        var mission = prepareMission("Deliver", BigDecimal.TEN, Risk.RISKY, 3);

        when(dragonsClient.getAvailableArtifacts(anyString()))
                .thenReturn(new ArtifactDto[]{prepareArtifact("Healing liquid ;)", BigDecimal.valueOf(50))});

        shopStrategy.assignArtifacts(game, List.of(mission));

        assertEquals(1, mission.getRequiredArtifacts().size());
        assertTrue(mission.getRequiredArtifacts().get(0).isMedic());
    }

    @Test
    void artifactNotTakenForNotProfitableLowRiskMission() {
        var game = prepareGame(GAME_ID, BigDecimal.valueOf(70), 3);
        var mission = prepareMission("Deliver", BigDecimal.TEN, Risk.SURE_THING, 3);

        when(dragonsClient.getAvailableArtifacts(anyString()))
                .thenReturn(new ArtifactDto[]{prepareArtifact("Wings", BigDecimal.valueOf(50))});

        shopStrategy.assignArtifacts(game, List.of(mission));

        assertTrue(mission.getRequiredArtifacts().isEmpty());
    }

    @Test
    void matchingArtifactPickedTest() {
        var game = prepareGame(GAME_ID, BigDecimal.valueOf(70), 3);
        var mission = prepareMission("Deliver", BigDecimal.valueOf(70), Risk.SURE_THING, 3);

        when(dragonsClient.getAvailableArtifacts(anyString()))
                .thenReturn(new ArtifactDto[]{prepareArtifact("Wings", BigDecimal.valueOf(50))});

        shopStrategy.assignArtifacts(game, List.of(mission));

        assertEquals(1, mission.getRequiredArtifacts().size());
        assertTrue(mission.getRequiredArtifacts().get(0).isTransport());
    }

    @Test
    void mostHelpfulArtifactPickedTest() {
        var game = prepareGame(GAME_ID, BigDecimal.valueOf(400), 3);
        var mission = prepareMission("Deliver", BigDecimal.valueOf(70), Risk.RISKY, 3);

        when(dragonsClient.getAvailableArtifacts(anyString()))
                .thenReturn(new ArtifactDto[]{prepareArtifact("Good Wings", BigDecimal.valueOf(70)),
                        prepareArtifact("Better Wings", BigDecimal.valueOf(90))});

        shopStrategy.assignArtifacts(game, List.of(mission));

        assertEquals(1, mission.getRequiredArtifacts().size());
        assertTrue(mission.getRequiredArtifacts().get(0).isTransport());
        assertEquals(BigDecimal.valueOf(90), mission.getRequiredArtifacts().get(0).getCost());
    }

    @Test
    void allPossibleArtifactsPickedForDangerousMissionsTest() {
        var game = prepareGame(GAME_ID, BigDecimal.valueOf(400), 3);
        var mission = prepareMission("Defend castle", BigDecimal.valueOf(70), Risk.SUICIDE, 5);

        when(dragonsClient.getAvailableArtifacts(anyString()))
                .thenReturn(new ArtifactDto[]{prepareArtifact("Iron Plating", BigDecimal.valueOf(70)),
                        prepareArtifact("Sharp claws", BigDecimal.valueOf(90))});

        shopStrategy.assignArtifacts(game, List.of(mission));

        assertEquals(2, mission.getRequiredArtifacts().size());
        assertTrue(mission.getRequiredArtifacts().stream().allMatch(Artifact::isFighting));

    }

    private Game prepareGame(String id, BigDecimal gold, int dragonLives) {
        var gameDto = new GameDto(id, dragonLives, gold, 0, 0, 0, 0);
        return new Game(gameDto);
    }

    private Mission prepareMission(String description, BigDecimal reward, Risk risk, int expiresIn) {
        var messageDto = new MessageDto("MESSAGE_ID", description, reward, expiresIn, risk.getKey());
        var mission = new Mission(messageDto);
        mission.setRiskLevel(risk.getLevel());
        return mission;
    }

    private ArtifactDto prepareArtifact(String name, BigDecimal cost) {
        return new ArtifactDto("ARTIFACT_ID", name, cost);
    }

}