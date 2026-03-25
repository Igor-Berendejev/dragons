package com.example.dragons.game.service;

import com.example.dragons.client.dragons.MugloarDragonsClient;
import com.example.dragons.client.dragons.dto.mission.MessageDto;
import com.example.dragons.client.dragons.dto.mission.Risk;
import com.example.dragons.game.entity.Game;
import com.example.dragons.game.entity.Mission;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MissionScorer {
    private final MugloarDragonsClient dragonsClient;

    public List<Mission> getMissionsToComplete(Game game) {
        return Arrays.stream(dragonsClient.getAllMessages(game.getId()))
                .map(this::mapMission)
                .filter(Mission::isCompletable)
                .collect(Collectors.toList());
    }

    private Mission mapMission(MessageDto messageDto) {
        var mission = new Mission(messageDto);
        mission.setRiskLevel(computeRisk(messageDto));
        return mission;
    }

    private float computeRisk(MessageDto messageDto) {
        return Risk.getLevel(messageDto.probability());
    }

}
