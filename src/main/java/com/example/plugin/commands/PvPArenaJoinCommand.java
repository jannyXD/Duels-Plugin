package com.example.plugin.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.arguments.system.RequiredArg;
import com.hypixel.hytale.server.core.command.system.arguments.types.ArgTypes;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.example.plugin.arena.Arena;
import com.example.plugin.arena.ArenaManager;
import com.example.plugin.arena.TeleportRequest;
import javax.annotation.Nonnull;

public class PvPArenaJoinCommand extends AbstractPlayerCommand {
    private final RequiredArg<String> arenaNameArg;

    public PvPArenaJoinCommand() {
        super("pvparena-join", "Join the queue for an arena", false);
        this.arenaNameArg = this.withRequiredArg("arenaname", "Name der Arena", ArgTypes.STRING);
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        String arenaName = (String)this.arenaNameArg.get(context);
        ArenaManager manager = ArenaManager.getInstance();
        Arena arena = manager.getArena(arenaName);
        if (arena == null) {
            playerRef.sendMessage(Message.raw("&c&l[PvP Arena] &cArena '" + arenaName + "' does not exist!"));
            playerRef.sendMessage(Message.raw("&eUse §f/pvparena-list &eto see all the arenas."));
        } else if (!arena.isConfigured()) {
            playerRef.sendMessage(Message.raw("&c&l[PvP Arena] &cArena '" + arenaName + "' is not yet fully configured!"));
        } else if (arena.isPlayerInArena(playerRef.getUuid())) {
            playerRef.sendMessage(Message.raw("&c&l[PvP Arena] &cYou are already in this arena!"));
        } else if (arena.getQueue().contains(playerRef.getUuid())) {
            playerRef.sendMessage(Message.raw("&c&l[PvP Arena] &cYou are already in the queue!"));
        } else {
            manager.joinQueue(playerRef, arenaName, world);
            int queueSize = arena.getQueueSize();
            playerRef.sendMessage(Message.raw("&a&l[PvP Arena] &aYou have been added to the queue!"));
            playerRef.sendMessage(Message.raw("&7Arena: &f" + arenaName));
            playerRef.sendMessage(Message.raw("&7Waiting players: &f" + queueSize));
            if (queueSize == 1) {
                playerRef.sendMessage(Message.raw("&eWait for an opponent..."));
            } else {
                playerRef.sendMessage(Message.raw("&6The fight is about to begin!"));
            }

            for(TeleportRequest teleport : manager.getPendingTeleports()) {
                teleport.execute(store, teleport.getPlayerRef().getReference());
            }

        }
    }
}
