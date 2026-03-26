package com.example.dragons.game.service;

import com.example.dragons.client.dragons.MugloarDragonsClient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class MissionServiceTest {
    @Mock
    private MugloarDragonsClient dragonsClient;
    @InjectMocks
    private MissionService missionService;

    @Test
    void resultRetrievedFromClientTest() {
        missionService.completeNextMission("GAME_ID", "MISSION_ID");

        verify(dragonsClient).solveMessage("GAME_ID", "MISSION_ID");
    }

}