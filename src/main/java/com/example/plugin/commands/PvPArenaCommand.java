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
import java.util.Collection;
import javax.annotation.Nonnull;

public class PvPArenaCommand extends AbstractPlayerCommand {
    private final RequiredArg<String> subcommandArg;

    public PvPArenaCommand(String name, String description) {
        super(name, description, false);
        this.subcommandArg = this.withRequiredArg("subcommand", "Subcommand or arena name", ArgTypes.STRING);
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        String subcommand = (String)this.subcommandArg.get(context);
        if (subcommand == null) {
            this.sendHelp(playerRef);
        } else {
            ArenaManager manager = ArenaManager.getInstance();
            switch (subcommand.toLowerCase()) {
                case "create" -> this.handleCreate(context, playerRef, manager);
                case "setspawn" -> this.handleSetSpawn(context, playerRef, store, ref, manager);
                case "list" -> this.handleList(playerRef, manager);
                case "delete" -> this.handleDelete(context, playerRef, manager);
                case "help" -> this.sendHelp(playerRef);
                default -> this.handleJoinQueue(subcommand, playerRef, world, manager);
            }

        }
    }

    private void handleCreate(CommandContext context, PlayerRef playerRef, ArenaManager manager) {
        playerRef.sendMessage(Message.raw("&cThis command requires an arena name."));
        playerRef.sendMessage(Message.raw("&eUse: /pvparena --subcommand=create --arenaname=<name>"));
        playerRef.sendMessage(Message.raw("&eOr create separate commands for each subcommand."));
    }

    private void handleSetSpawn(CommandContext context, PlayerRef playerRef, Store<EntityStore> store, Ref<EntityStore> ref, ArenaManager manager) {
        playerRef.sendMessage(Message.raw("&cThis command requires the arena name and spawn number."));
        playerRef.sendMessage(Message.raw("&eUse: /pvparena --subcommand=setspawn --arenaname=<name> --spawnnum=<1|2>"));
    }

    private void handleList(PlayerRef playerRef, ArenaManager manager) {
        Collection<Arena> arenas = manager.getAllArenas();
        if (arenas.isEmpty()) {
            playerRef.sendMessage(Message.raw("&eThere are no arenas yet."));
        } else {
            playerRef.sendMessage(Message.raw("&6&l=== PvP Arenas ==="));

            for(Arena arena : arenas) {
                String status;
                if (!arena.isConfigured()) {
                    status = "&c[Not Configured]";
                } else if (arena.isOccupied()) {
                    status = "&e[Occupied]";
                } else if (arena.getQueueSize() > 0) {
                    status = "&a[Available - " + arena.getQueueSize() + " In Queue]";
                } else {
                    status = "&a[Available]";
                }

                String var10001 = arena.getName();
                playerRef.sendMessage(Message.raw("&f- " + var10001 + " " + status));
            }

        }
    }

    private void handleDelete(CommandContext context, PlayerRef playerRef, ArenaManager manager) {
        playerRef.sendMessage(Message.raw("&cThis command requires an arena name."));
        playerRef.sendMessage(Message.raw("&euse: /pvparena --subcommand=delete --arenaname=<name>"));
    }

    private void handleJoinQueue(String arenaName, PlayerRef playerRef, World world, ArenaManager manager) {
        Arena arena = manager.getArena(arenaName);
        if (arena == null) {
            playerRef.sendMessage(Message.raw("&cArena '" + arenaName + "' does not exist!"));
            playerRef.sendMessage(Message.raw("&Use '/pvparena list' to see all the arenas."));
        } else if (!arena.isConfigured()) {
            playerRef.sendMessage(Message.raw("&cArena '" + arenaName + "' It is not yet fully configured!"));
        } else if (arena.isPlayerInArena(playerRef.getUuid())) {
            playerRef.sendMessage(Message.raw("&cYou are already in this arena!"));
        } else if (arena.getQueue().contains(playerRef.getUuid())) {
            playerRef.sendMessage(Message.raw("&cYou are already in the queue!"));
        } else {
            manager.joinQueue(playerRef, arenaName, world);
            playerRef.sendMessage(Message.raw("&aYou have been added to the queue of '" + arenaName + "' added!"));
        }
    }

    private void sendHelp(PlayerRef playerRef) {
        playerRef.sendMessage(Message.raw("&6&l=== PvP Arena Help ==="));
        playerRef.sendMessage(Message.raw("&e/pvparena <arenaname> &f- Join the queue"));
        playerRef.sendMessage(Message.raw("&e/pvparena list &f- Shows everyone Arenas"));
        playerRef.sendMessage(Message.raw("&c--- Use the following commands Named Arguments: ---"));
        playerRef.sendMessage(Message.raw("&e/pvparena --subcommand=create --arenaname=<name>"));
        playerRef.sendMessage(Message.raw("&e/pvparena --subcommand=setspawn --arenaname=<name> --spawnnum=<1|2>"));
        playerRef.sendMessage(Message.raw("&e/pvparena --subcommand=delete --arenaname=<name>"));
    }
}
