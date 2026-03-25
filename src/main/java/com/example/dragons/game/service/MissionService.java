package com.example.dragons.game.service;

import com.example.dragons.client.dragons.MugloarDragonsClient;
import com.example.dragons.client.dragons.dto.mission.MissionResultDto;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MissionService {
    private final MugloarDragonsClient dragonsClient;

    public MissionResultDto completeNextMission(String gameId, String missionId) {
        return dragonsClient.solveMessage(gameId, missionId);
    }
}
