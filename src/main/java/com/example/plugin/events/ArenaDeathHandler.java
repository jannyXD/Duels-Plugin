package com.example.plugin.events;

import com.hypixel.hytale.protocol.InteractionType;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.event.events.player.PlayerInteractEvent;
import com.hypixel.hytale.server.core.universe.world.World;
import com.example.plugin.arena.ArenaManager;
import java.util.UUID;

public class ArenaDeathHandler {
    public static void onPlayerInteract(PlayerInteractEvent event) {
        if (event.getActionType() == InteractionType.Death) {
            Player player = event.getPlayer();
            if (player != null) {
                UUID playerId = player.getUuid();
                ArenaManager manager = ArenaManager.getInstance();
                if (manager.isPlayerInArena(playerId)) {
                    manager.endMatch(playerId, (World)null);
                }
            }
        }
    }
}
