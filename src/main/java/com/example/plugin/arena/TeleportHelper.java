package com.example.plugin.arena;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class TeleportHelper {
    public static boolean teleportPlayer(PlayerRef playerRef, Store<EntityStore> store, Ref<EntityStore> ref, double x, double y, double z) {
        try {
            Player player = (Player)store.getComponent(ref, Player.getComponentType());
            if (player != null) {
                player.moveTo(ref, x, y, z, store);
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return false;
    }

    public static boolean teleportPlayer(PlayerRef playerRef, Store<EntityStore> store, Ref<EntityStore> ref, Transform transform) {
        Vector3d pos = transform.getPosition();
        return teleportPlayer(playerRef, store, ref, pos.getX(), pos.getY(), pos.getZ());
    }
}
