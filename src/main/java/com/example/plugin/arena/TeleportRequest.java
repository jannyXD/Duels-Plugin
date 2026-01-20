package com.example.plugin.arena;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.util.UUID;
import javax.annotation.Nullable;

public class TeleportRequest {
    private final UUID playerId;
    private final PlayerRef playerRef;
    private final double x;
    private final double y;
    private final double z;
    private final Transform originalPosition;

    public TeleportRequest(UUID playerId, PlayerRef playerRef, double x, double y, double z, Transform originalPosition) {
        this.playerId = playerId;
        this.playerRef = playerRef;
        this.x = x;
        this.y = y;
        this.z = z;
        this.originalPosition = originalPosition;
    }

    public UUID getPlayerId() {
        return this.playerId;
    }

    public PlayerRef getPlayerRef() {
        return this.playerRef;
    }

    public double getX() {
        return this.x;
    }

    public double getY() {
        return this.y;
    }

    public double getZ() {
        return this.z;
    }

    @Nullable
    public Transform getOriginalPosition() {
        return this.originalPosition;
    }

    public boolean execute(Store<EntityStore> store, Ref<EntityStore> ref) {
        return TeleportHelper.teleportPlayer(this.playerRef, store, ref, this.x, this.y, this.z);
    }
}
