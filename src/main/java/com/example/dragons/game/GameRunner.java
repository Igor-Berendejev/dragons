package com.example.dragons.game;

import com.example.dragons.client.dragons.MugloarDragonsClient;
import com.example.dragons.game.entity.Game;
import com.example.dragons.game.entity.Mission;
import com.example.dragons.game.service.MissionScorer;
import com.example.dragons.game.service.MissionService;
import com.example.dragons.game.service.ShopService;
import com.example.dragons.game.service.ShopStrategy;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class GameRunner implements CommandLineRunner {
    private final MugloarDragonsClient dragonsClient;
    private final MissionScorer missionScorer;
    private final MissionService missionService;
    private final ShopStrategy shopStrategy;
    private final ShopService shopService;

    private final ApplicationContext applicationContext;

    @Override
    public void run(String... args) throws Exception {
        var game = new Game(dragonsClient.startGame());
        log.info("Game {} started", game.getId());
        while (game.getDragon().getLives() > 0) {
            log.info("Status " + game);
            var nextMission = getNextMission(game);
            if (nextMission.isPresent()) {
                log.info("Picked {}", nextMission.get());
                shopService.buyRequiredArtifacts(game, nextMission.get());
                var missionResult = missionService.completeNextMission(game.getId(), nextMission.get().getId());
                log.info(missionResult.success() ? "Mission COMPLETED" : "Mission FAILED");
                game.update(missionResult);
                log.info("------------------------------------------------");
            }
            else {
                log.info("No more missions to complete");
                break;
            }
        }
        log.info("Game completed with score: {}", game.getScore());

        shutDown();
    }

    private Optional<Mission> getNextMission(Game game) {
        List<Mission> missions = missionScorer.getMissionsToComplete(game);
        shopStrategy.assignArtifacts(game, missions);
        return missions.stream().max(Comparator.comparing(Mission::getScore));
    }

    private void shutDown() {
        SpringApplication.exit(applicationContext, () -> 0);
    }
}