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
import com.example.plugin.arena.ArenaManager;
import javax.annotation.Nonnull;

public class PvPArenaCreateCommand extends AbstractPlayerCommand {
    private final RequiredArg<String> arenaNameArg;

    public PvPArenaCreateCommand() {
        super("pvparena-create", "Create a new PvP arena", false);
        this.arenaNameArg = this.withRequiredArg("name", "Name der Arena", ArgTypes.STRING);
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        String arenaName = (String)this.arenaNameArg.get(context);
        ArenaManager manager = ArenaManager.getInstance();
        if (manager.createArena(arenaName)) {
            playerRef.sendMessage(Message.raw("&a&l[PvP Arena] &eArena '" + arenaName + "' was created!"));
            playerRef.sendMessage(Message.raw("&eNow set the spawn points with:"));
            playerRef.sendMessage(Message.raw("&e  /pvparena-setspawn " + arenaName + " 1"));
            playerRef.sendMessage(Message.raw("&e  /pvparena-setspawn " + arenaName + " 2"));
        } else {
            playerRef.sendMessage(Message.raw("&c&l[PvP Arena] &cArena '" + arenaName + "' already exists!"));
        }

    }
}
