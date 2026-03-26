package com.example.dragons.game.entity;

import com.example.dragons.client.dragons.dto.mission.MessageDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class MissionTest {

    private Mission prepareForTest() {
        var dto = new MessageDto("ID",
                "Conquer the castle",
                BigDecimal.TEN,
                3,
                "Piece of cake");

        return new Mission(dto);
    }

    @Test
    void missionTypeTest() {
        var mission = prepareForTest();
        assertEquals(Mission.MissionType.FIGHT, mission.getType());
    }

    @Test
    void completableMissionTest() {
        var mission = prepareForTest();
        assertTrue(mission.isCompletable());
    }

    @Test
    void expiringMissionIncompletableTest() {
        var dto = new MessageDto("ID",
                "Conquer the castle",
                BigDecimal.TEN,
                1,
                "Piece of cake");
        var mission = new Mission(dto);
        assertFalse(mission.isCompletable());
    }

    @Test
    void unknownMissionIncompletableTest() {
        var dto = new MessageDto("ID",
                "hlsagdiwi",
                BigDecimal.TEN,
                3,
                "Piece of cake");
        var mission = new Mission(dto);
        assertFalse(mission.isCompletable());
    }

    @Test
    void scoreWithoutRiskTest() {
        var mission = prepareForTest();
        assertThrows(IllegalStateException.class, mission::getScore);
    }

    @Test
    void scoreTest() {
        var mission = prepareForTest();
        mission.setRiskLevel(2.0f);
        assertEquals(14.0f, mission.getScore());
    }

    @Test
    void highRiskMissionScoreTest() {
        var mission = prepareForTest();
        mission.setRiskLevel(5.0f);
        assertEquals(1.0f, mission.getScore());
    }

}