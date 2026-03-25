package com.example.dragons.game.entity;

import com.example.dragons.client.dragons.dto.artifact.ArtifactDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class ArtifactTest {
    @Test
    void typeTest() {
        var artifact = new Artifact(new ArtifactDto("ID", "Healing Plating claW with wings full of GasoliNE and fuELEd with magic tricks", BigDecimal.TEN));

        assertTrue(artifact.isFighting());
        assertTrue(artifact.isTransport());
        assertTrue(artifact.isMagic());
        assertTrue(artifact.isMedic());
    }

}