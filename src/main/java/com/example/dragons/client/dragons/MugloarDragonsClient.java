package com.example.dragons.client.dragons;

import com.example.dragons.client.dragons.dto.artifact.ArtifactDto;
import com.example.dragons.client.dragons.dto.artifact.PurchaseResultDto;
import com.example.dragons.client.dragons.dto.game.GameDto;
import com.example.dragons.client.dragons.dto.mission.MessageDto;
import com.example.dragons.client.dragons.dto.mission.MissionResultDto;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
@RequiredArgsConstructor
public class MugloarDragonsClient {
    private final RestTemplate dragonsApiRestTemplate;

    @Value("${mugloar.dragons.api.path.game.start}")
    private String startGamePath;
    @Value("${mugloar.dragons.api.path.investigate}")
    private String investigatePath;
    @Value("${mugloar.dragons.api.path.message.getall}")
    private String getMessagesPath;
    @Value("${mugloar.dragons.api.path.message.solve}")
    private String solveMessagePath;
    @Value("${mugloar.dragons.api.path.shop.items}")
    private String getItemsPath;
    @Value("${mugloar.dragons.api.path.shop.buy}")
    private String buyItemPath;

    public GameDto startGame() {
        return dragonsApiRestTemplate.postForObject(startGamePath, null, GameDto.class);
    }

    public MessageDto[] getAllMessages(String gameId) {
        return dragonsApiRestTemplate.getForObject(getMessagesPath, MessageDto[].class, gameId);
    }

    public MissionResultDto solveMessage(String gameId, String messageId) {
        return dragonsApiRestTemplate.postForObject(solveMessagePath, null, MissionResultDto.class, gameId, messageId);
    }

    public ArtifactDto[] getAvailableArtifacts(String gameId) {
        return dragonsApiRestTemplate.getForObject(getItemsPath, ArtifactDto[].class, gameId);
    }

    public PurchaseResultDto purchaseArtifact(String gameId, String itemId) {
        return dragonsApiRestTemplate.postForObject(buyItemPath, null, PurchaseResultDto.class, gameId, itemId);
    }
}
