package com.example.dragons.game.service;

import com.example.dragons.client.dragons.MugloarDragonsClient;
import com.example.dragons.game.entity.Game;
import com.example.dragons.game.entity.Mission;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ShopService {
    private final MugloarDragonsClient dragonsClient;

    public void buyRequiredArtifacts(Game game, Mission mission) {
        for (var artifact : mission.getRequiredArtifacts()) {
            var result = dragonsClient.purchaseArtifact(game.getId(), artifact.getId());
            game.update(result);
        }
    }
}
