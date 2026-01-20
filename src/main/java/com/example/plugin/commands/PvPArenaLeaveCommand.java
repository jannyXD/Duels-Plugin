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
import javax.annotation.Nonnull;

public class PvPArenaLeaveCommand extends AbstractPlayerCommand {
    public PvPArenaLeaveCommand() {
        super("pvparena-leave", "Verlasse die Arena-Warteschlange", false);
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        ArenaManager manager = ArenaManager.getInstance();
        if (manager.isPlayerInArena(playerRef.getUuid())) {
            playerRef.sendMessage(Message.raw("&c&l[PvP Arena] &cYou cannot leave the queue while fighting.!"));
        } else {
            boolean removed = false;

            for(Arena arena : manager.getAllArenas()) {
                if (arena.getQueue().remove(playerRef.getUuid())) {
                    removed = true;
                    playerRef.sendMessage(Message.raw("&a&l[PvP Arena] &aYou have joined the queue for '" + arena.getName() + "' leave."));
                    break;
                }
            }

            if (!removed) {
                playerRef.sendMessage(Message.raw("&c&l[PvP Arena] &cYou are not in any queue!"));
            }

        }
    }
}
