package com.tailormade.tailor.client;

import com.tailormade.tailor.client.renderer.PlacedArmorTextures;
import dev.architectury.event.events.client.ClientPlayerEvent;

public class ClientEvents {
    public static void register() {
        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> {
            if (player != null) {
                PlacedArmorTextures.clear();
            }
        });
    }
}
