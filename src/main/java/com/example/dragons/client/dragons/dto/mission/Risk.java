package com.example.dragons.client.dragons.dto.mission;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Risk {
    PIECE_OF_CAKE("Piece of cake", 1),
    SURE_THING("Sure thing", 1),
    WALK_IN_THE_PARK("Walk in the park", 1),
    LIKELY("Quite likely", 2),
    HMM("Hmmm....", 3),
    GAMBLE("Gamble", 3),
    DETRIMENTAL("Rather detrimental", 4),
    RISKY("Risky", 4),
    SUICIDE("Suicide mission", 5);

    private final String key;
    private final int level;

    public static int getLevel(String key) {
        for (var k : Risk.values()) {
            if (key.equalsIgnoreCase(k.key)) {
                return k.level;
            }
        }
        return 4;
    }
}
