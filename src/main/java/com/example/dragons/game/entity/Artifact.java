package com.example.dragons.game.entity;

import com.example.dragons.client.dragons.dto.artifact.ArtifactDto;
import lombok.Getter;

import java.math.BigDecimal;

@Getter
public class Artifact {
    private String id;
    private String name;
    private BigDecimal cost;

    public Artifact(ArtifactDto dto) {
        this.id = dto.id();
        this.name = dto.name().toLowerCase();
        this.cost = dto.cost();
    }

    public boolean isFighting() {
        return this.name.contains("plating") || this.name.contains("claw");
    }

    public boolean isTransport() {
        return this.name.contains("wings") || this.name.contains("gasoline") || this.name.contains("fuel");
    }

    public boolean isMagic() {
        return this.name.contains("trick");
    }

    public boolean isMedic() {
        return this.name.contains("heal");
    }

    @Override
    public String toString() {
        return "ARTIFACT: " + name + " | cost: " + cost;
    }
}
