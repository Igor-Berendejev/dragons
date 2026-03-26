package com.example.dragons.game.service;

import com.example.dragons.client.dragons.MugloarDragonsClient;
import com.example.dragons.game.entity.Artifact;
import com.example.dragons.game.entity.Game;
import com.example.dragons.game.entity.Mission;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ShopStrategy {
    private static final BigDecimal MIN_GOLD_TO_BUY = BigDecimal.valueOf(50);
    private static final BigDecimal MAX_COST_RISK_1_TO_3 = BigDecimal.valueOf(100);
    private static final BigDecimal MAX_COST_RISK_4 = BigDecimal.valueOf(300);
    private final MugloarDragonsClient dragonsClient;

    public void assignArtifacts(Game game, List<Mission> missions) {
        if (game.getGold().compareTo(MIN_GOLD_TO_BUY) < 0) {
            return;
        }

        List<Artifact> available = Arrays.stream(dragonsClient.getAvailableArtifacts(game.getId()))
                .map(Artifact::new)
                .filter(a -> a.getCost().compareTo(game.getGold()) < 0)
                .toList();

        if (available.isEmpty()) {
            return;
        }

        for (var mission : missions) {
            if (mission.getExpiresIn() < 2) {
                continue;
            }

            var risk = mission.getRiskLevel();
            var remainingGold = game.getGold();

            remainingGold = healDragonIfNeeded(game, mission, available);

            List<Artifact> matching = available.stream()
                    .filter(artifact -> matchesMissionType(artifact, mission.getType()))
                    .sorted(Comparator.comparing(Artifact::getCost))
                    .toList();

            if (matching.isEmpty() || !mission.isCompletable()) {
                continue;
            }

            if (risk < 2.0f) {
                List<Artifact> profitable = matching.stream()
                        .filter(a -> mission.getReward().compareTo(a.getCost()) >= 0)
                        .collect(Collectors.toList());
                mission.addArtifactIfPossible(pickArtifact(profitable, remainingGold, MAX_COST_RISK_1_TO_3));

            } else if (risk < 4.0f) {
                mission.addArtifactIfPossible(pickArtifact(matching, remainingGold, MAX_COST_RISK_1_TO_3));

            } else if (risk < 5.0f) {
                mission.addArtifactIfPossible(pickArtifact(matching, remainingGold, MAX_COST_RISK_4));

            } else {
                for (var i = matching.size() - 1; i >= 0; i--) {
                    var artifact = matching.get(i);
                    if (mission.getExpiresIn() - mission.getRequiredArtifacts().size() <= 1) {
                        break;
                    }
                    if (artifact.getCost().compareTo(remainingGold) <= 0) {
                        mission.addArtifactIfPossible(artifact);
                        remainingGold = remainingGold.subtract(artifact.getCost());
                    }
                }
            }
        }
    }

    private BigDecimal healDragonIfNeeded(Game game, Mission mission, List<Artifact> artifacts) {
        if (game.getDragon().isCollapsing()) {
            List<Artifact> healing = artifacts.stream()
                    .filter(Artifact::isMedic)
                    .sorted(Comparator.comparing(Artifact::getCost))
                    .collect(Collectors.toList());

            var artifact = pickArtifact(healing, game.getGold(), MAX_COST_RISK_4);

            if (artifact != null) {
                mission.addArtifactIfPossible(artifact);
                return game.getGold().subtract(artifact.getCost());
            }
        }

        return game.getGold();
    }

    private Artifact pickArtifact(List<Artifact> artifacts, BigDecimal availableGold, BigDecimal maxCost) {
        Artifact best = null;
        for (Artifact artifact : artifacts) {
            BigDecimal cost = artifact.getCost();

            boolean withinLimits =
                    cost.compareTo(availableGold) <= 0 &&
                            cost.compareTo(maxCost) <= 0;

            if (!withinLimits) {
                continue;
            }

            if (best == null || cost.compareTo(best.getCost()) > 0) {
                best = artifact;
            }
        }

        return best;
    }

    private boolean matchesMissionType(Artifact artifact, Mission.MissionType missionType) {
        return switch (missionType) {
            case TRANSPORT -> artifact.isTransport();
            case FIGHT -> artifact.isFighting();
            case AD, MAGIC, UNKNOWN -> artifact.isMagic();
        };
    }
}