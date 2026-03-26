package com.example.dragons.game.service;

import com.example.dragons.client.dragons.MugloarDragonsClient;
import com.example.dragons.client.dragons.dto.game.GameDto;
import com.example.dragons.client.dragons.dto.mission.MessageDto;
import com.example.dragons.game.entity.Game;
import com.example.dragons.game.entity.Mission;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MissionScorerTest {
    @Mock
    private MugloarDragonsClient dragonsClient;
    @InjectMocks
    private MissionScorer missionScorer;

    @Test
    void missionsReturnedTest() {
        var message1 = prepareMessage("ID1", 3, "Piece of cake");
        var message2 = prepareMessage("ID2", 4, "Piece of cake");

        when(dragonsClient.getAllMessages(anyString())).thenReturn(new MessageDto[]{message1, message2});

        List<Mission> missions = missionScorer.getMissionsToComplete(prepareGame());

        assertEquals(2, missions.size());
        assertTrue(missions.stream().allMatch(m -> m.getRiskLevel() == 1.0));
    }

    @Test
    void incompletableMissionsFilteredOutTest() {
        var message1 = prepareMessage("ID1", 1, "Piece of cake");
        var message2 = prepareMessage("ID2", 4, "Piece of cake");

        when(dragonsClient.getAllMessages(anyString())).thenReturn(new MessageDto[]{message1, message2});

        List<Mission> missions = missionScorer.getMissionsToComplete(prepareGame());

        assertEquals(1, missions.size());
    }

    private MessageDto prepareMessage(String id, int expirestIn, String probability) {
        return new MessageDto(id, "Fight with orcs", BigDecimal.TEN, expirestIn, probability);
    }

    private Game prepareGame() {
        var dto = new GameDto("GAME_ID", 3, BigDecimal.ZERO, 0, 0, 0, 0);

        return new Game(dto);
    }
}