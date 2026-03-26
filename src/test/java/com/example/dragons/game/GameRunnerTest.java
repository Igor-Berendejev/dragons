package com.example.dragons.game;

import com.example.dragons.client.dragons.MugloarDragonsClient;
import com.example.dragons.client.dragons.dto.game.GameDto;
import com.example.dragons.client.dragons.dto.mission.MessageDto;
import com.example.dragons.client.dragons.dto.mission.MissionResultDto;
import com.example.dragons.client.dragons.dto.mission.Risk;
import com.example.dragons.game.entity.Game;
import com.example.dragons.game.entity.Mission;
import com.example.dragons.game.service.MissionScorer;
import com.example.dragons.game.service.MissionService;
import com.example.dragons.game.service.ShopService;
import com.example.dragons.game.service.ShopStrategy;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.context.ApplicationContext;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class GameRunnerTest {
    @Mock
    private MugloarDragonsClient dragonsClient;
    @Mock
    private MissionScorer missionScorer;
    @Mock
    private MissionService missionService;
    @Mock
    private ShopStrategy shopStrategy;
    @Mock
    private ShopService shopService;
    @Mock
    private ApplicationContext applicationContext;
    @InjectMocks
    private GameRunner gameRunner;

    @Test
    void outOfLivesTest() throws Exception {
        var gameDto = new GameDto("GAME_ID", 3, BigDecimal.ZERO, 0, 0, 0, 0);
        var mission = new Mission(new MessageDto("MISSION_ID", "Do smth", BigDecimal.TEN, 4, Risk.SURE_THING.getKey()));

        when(dragonsClient.startGame()).thenReturn(gameDto);
        when(missionScorer.getMissionsToComplete(any(Game.class))).thenReturn(List.of(mission));
        when(missionService.completeNextMission(anyString(), anyString()))
                .thenReturn(new MissionResultDto(false, 2, BigDecimal.TEN, 10, 10, 1, "fail"))
                .thenReturn(new MissionResultDto(false, 1, BigDecimal.TEN, 20, 20, 2, "fail"))
                .thenReturn(new MissionResultDto(false, 0, BigDecimal.valueOf(50), 60, 10, 3, "fail"));

        gameRunner.run();

        verify(dragonsClient, times(1)).startGame();
        verify(missionScorer, times(3)).getMissionsToComplete(any(Game.class));
        verify(shopStrategy, times(3)).assignArtifacts(any(Game.class), anyList());
        verify(shopService, times(3)).buyRequiredArtifacts(any(Game.class), any(Mission.class));
        verify(missionService, times(3)).completeNextMission(anyString(), anyString());
    }

    @Test
    void outOfMissionsTest() throws Exception {
        var gameDto = new GameDto("GAME_ID", 3, BigDecimal.ZERO, 0, 0, 0, 0);
        var mission = new Mission(new MessageDto("MISSION_ID", "Do smth", BigDecimal.TEN, 4, Risk.SURE_THING.getKey()));

        when(dragonsClient.startGame()).thenReturn(gameDto);
        when(missionScorer.getMissionsToComplete(any(Game.class)))
                .thenReturn(List.of(mission))
                .thenReturn(Collections.emptyList());
        when(missionService.completeNextMission(anyString(), anyString()))
                .thenReturn(new MissionResultDto(false, 2, BigDecimal.TEN, 10, 10, 1, "fail"));

        gameRunner.run();
        verify(dragonsClient, times(1)).startGame();
        verify(missionScorer, times(2)).getMissionsToComplete(any(Game.class));
        verify(shopStrategy, times(2)).assignArtifacts(any(Game.class), anyList());
        verify(shopService, times(1)).buyRequiredArtifacts(any(Game.class), any(Mission.class));
        verify(missionService, times(1)).completeNextMission(anyString(), anyString());
    }
}