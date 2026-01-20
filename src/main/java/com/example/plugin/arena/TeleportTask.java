package com.example.plugin.arena;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.List;

public class TeleportTask implements Runnable {
    private final Store<EntityStore> store;

    public TeleportTask(Store<EntityStore> store) {
        this.store = store;
    }

    public void run() {
        try {
            ArenaManager manager = ArenaManager.getInstance();
            List<TeleportRequest> teleports = manager.getPendingTeleports();
            if (teleports.isEmpty()) {
                return;
            }

            for(TeleportRequest teleport : teleports) {
                try {
                    Ref<EntityStore> ref = teleport.getPlayerRef().getReference();
                    teleport.execute(this.store, ref);
                } catch (Exception e) {
                    System.err.println("Error executing teleport for player " + String.valueOf(teleport.getPlayerId()));
                    e.printStackTrace();
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }
}
