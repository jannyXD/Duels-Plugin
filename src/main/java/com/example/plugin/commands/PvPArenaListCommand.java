package com.example.plugin.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.example.plugin.arena.Arena;
import com.example.plugin.arena.ArenaManager;
import com.example.plugin.arena.TeleportRequest;
import java.util.Collection;
import javax.annotation.Nonnull;

public class PvPArenaListCommand extends AbstractPlayerCommand {
    public PvPArenaListCommand() {
        super("pvparena-list", "Zeigt alle PvP Arenas an", false);
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        ArenaManager manager = ArenaManager.getInstance();
        Collection<Arena> arenas = manager.getAllArenas();
        if (arenas.isEmpty()) {
            playerRef.sendMessage(Message.raw("&e&l[PvP Arena] &eThere are no arenas yet.."));
            playerRef.sendMessage(Message.raw("&7Create one with: §f/pvparena-create <name>"));
        } else {
            playerRef.sendMessage(Message.raw("&6&l=== PvP Arenas ==="));

            for(Arena arena : arenas) {
                String status;
                if (!arena.isConfigured()) {
                    status = "&c[Not configured]";
                } else if (arena.isOccupied()) {
                    status = "§e[Occupied]";
                } else if (arena.getQueueSize() > 0) {
                    status = "§a[Available - " + arena.getQueueSize() + " in Queue]";
                } else {
                    status = "§a[Available]";
                }

                String var10001 = arena.getName();
                playerRef.sendMessage(Message.raw("§f  - " + var10001 + " " + status));
            }

            playerRef.sendMessage(Message.raw("&7Join an arena with: &f/pvparena-join <name>"));
        }

        this.executePendingTeleports(store, manager);
    }

    private void executePendingTeleports(Store<EntityStore> store, ArenaManager manager) {
        for(TeleportRequest teleport : manager.getPendingTeleports()) {
            try {
                Ref<EntityStore> teleportRef = teleport.getPlayerRef().getReference();
                teleport.execute(store, teleportRef);
            } catch (Exception var7) {
            }
        }

    }
}
