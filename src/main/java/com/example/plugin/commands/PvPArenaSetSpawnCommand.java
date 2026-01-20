package com.example.plugin.commands;

import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.math.vector.Vector3d;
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
import javax.annotation.Nonnull;

public class PvPArenaSetSpawnCommand extends AbstractPlayerCommand {
    private final RequiredArg<String> arenaNameArg;
    private final RequiredArg<Integer> spawnNumberArg;

    public PvPArenaSetSpawnCommand() {
        super("pvparena-setspawn", "Setzt einen Spawnpunkt für eine Arena", false);
        this.arenaNameArg = this.withRequiredArg("arenaname", "Name der Arena", ArgTypes.STRING);
        this.spawnNumberArg = this.withRequiredArg("spawnnumber", "Spawn-Nummer (1 oder 2)", ArgTypes.INTEGER);
    }

    protected void execute(@Nonnull CommandContext context, @Nonnull Store<EntityStore> store, @Nonnull Ref<EntityStore> ref, @Nonnull PlayerRef playerRef, @Nonnull World world) {
        String arenaName = (String)this.arenaNameArg.get(context);
        int spawnNumber = (Integer)this.spawnNumberArg.get(context);
        ArenaManager manager = ArenaManager.getInstance();
        if (spawnNumber != 1 && spawnNumber != 2) {
            playerRef.sendMessage(Message.raw("&c&l[PvP Arena] &cSpawn number must be 1 or 2!"));
        } else {
            Arena arena = manager.getArena(arenaName);
            if (arena == null) {
                playerRef.sendMessage(Message.raw("&c&l[PvP Arena] &cArena '" + arenaName + "' does not exist!"));
                playerRef.sendMessage(Message.raw("&eFirst create them with: §f/pvparena-create " + arenaName));
            } else {
                Transform transform = playerRef.getTransform();
                Vector3d position = transform.getPosition();
                double x = position.getX();
                double y = position.getY();
                double z = position.getZ();
                if (spawnNumber == 1) {
                    arena.setSpawn1(x, y, z);
                    playerRef.sendMessage(Message.raw("&a&l[PvP Arena] &aSpawn 1 For Arena '" + arenaName + "' has been set!"));
                    playerRef.sendMessage(Message.raw(String.format("&7Position: %.2f, %.2f, %.2f", x, y, z)));
                } else {
                    arena.setSpawn2(x, y, z);
                    playerRef.sendMessage(Message.raw("&a&l[PvP Arena] §aSpawn 2 For Arena '" + arenaName + "' has been set!"));
                    playerRef.sendMessage(Message.raw(String.format("&7Position: %.2f, %.2f, %.2f", x, y, z)));
                }

                if (arena.isConfigured()) {
                    playerRef.sendMessage(Message.raw("&6&l[PvP Arena] &6Arena '" + arenaName + "' is now fully configured!"));
                    playerRef.sendMessage(Message.raw("&ePlayers can now join with: &f/pvparena-join " + arenaName));
                } else {
                    int remaining = (arena.getSpawn1() == null ? 1 : 0) + (arena.getSpawn2() == null ? 1 : 0);
                    playerRef.sendMessage(Message.raw("&eStill " + remaining + " Spawn point(s) must be set.."));
                }

            }
        }
    }
}
