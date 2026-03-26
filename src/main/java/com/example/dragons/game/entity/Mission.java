package com.example.dragons.game.entity;

import com.example.dragons.client.dragons.dto.mission.MessageDto;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

import static com.example.dragons.game.entity.Mission.MissionType.UNKNOWN;
import static org.springframework.util.StringUtils.hasLength;

@Getter
public class Mission {

    private static final String[] TRANSPORT_MISSION_KEYS = {"transport", "deliver", "escort"};
    private static final String[] AD_MISSION_KEYS = {"advertise", "promote", "agree", "sell"};
    private static final String[] FIGHT_MISSION_KEYS = {"fight", "defend", "conquer", "protect", "rescue"};
    private static final BigDecimal COST_BASE = BigDecimal.valueOf(300);

    @Getter
    private final String id;
    private final BigDecimal reward;
    private final int expiresIn;
    private final String message;
    @Getter
    private final MissionType type;
    @Setter
    @Getter
    private float riskLevel;
    @Setter
    @Getter
    private List<Artifact> requiredArtifacts = new ArrayList<>();


    public Mission(MessageDto messageDto) {
        this.id = messageDto.adId();
        this.reward = messageDto.reward();
        this.expiresIn = messageDto.expiresIn();
        this.message = messageDto.message().toLowerCase();
        this.type = assignType();
    }

    public float getScore() {
        if (riskLevel == 0.0f) {
            throw new IllegalStateException("Risk level not defined for score calculation");
        }
        float score = (reward.floatValue() / riskLevel) - urgencyCoeficiente() + costCoeficiente();
        if (riskLevel > 2.9f && requiredArtifacts.isEmpty()) {
            score -= 10;
        }
        return score;
    }

    public void addArtifactIfPossible(Artifact artifact) {
        if (artifact != null && expiresIn > 2) {
            this.requiredArtifacts.add(artifact);
        }
    }

    private MissionType assignType() {
        if (!hasLength(this.message)) {
            return UNKNOWN;
        }

        if (containsAny(this.message, TRANSPORT_MISSION_KEYS)) {
            return MissionType.TRANSPORT;
        }
        if (containsAny(this.message, AD_MISSION_KEYS)) {
            return MissionType.AD;
        }
        if (containsAny(this.message, FIGHT_MISSION_KEYS)) {
            return MissionType.FIGHT;
        }

        return UNKNOWN;
    }

    public boolean isCompletable() {
        return expiresIn > 1 && !UNKNOWN.equals(getType());
    }

    private float urgencyCoeficiente() {
        return (float) (expiresIn / 3);
    }

    private float costCoeficiente() {
        var totalCost = requiredArtifacts.stream()
                .map(Artifact::getCost)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return COST_BASE.divide(totalCost.equals(BigDecimal.ZERO) ? BigDecimal.valueOf(30) : totalCost, 2, RoundingMode.FLOOR).floatValue();
    }

    private boolean containsAny(String value, String... keywords) {
        for (String keyword : keywords) {
            if (value.contains(keyword)) {
                return true;
            }
        }
        return false;
    }

    public enum MissionType {
        TRANSPORT, AD, MAGIC, FIGHT, UNKNOWN
    }

    @Override
    public String toString() {
        StringBuilder b = new StringBuilder("MISSION: ")
                .append(id)
                .append(" | reward: ")
                .append(reward)
                .append(". ARTIFACTS:[");
        requiredArtifacts.forEach(a -> b.append(a).append(";"));
        b.append("]");
        return b.toString();
    }
}