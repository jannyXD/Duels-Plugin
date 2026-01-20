package com.example.plugin.arena;

import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import javax.annotation.Nullable;

public class ArenaManager {
    private static ArenaManager instance;
    private final Map<String, Arena> arenas = new HashMap();
    private final Map<UUID, Transform> originalPositions = new HashMap();
    private final Map<UUID, String> playerToArena = new HashMap();
    private final Map<UUID, PlayerRef> activePlayers = new HashMap();
    private final Queue<TeleportRequest> pendingTeleports = new LinkedList();

    private ArenaManager() {
    }

    public static ArenaManager getInstance() {
        if (instance == null) {
            instance = new ArenaManager();
        }

        return instance;
    }

    public List<TeleportRequest> getPendingTeleports() {
        List<TeleportRequest> requests = new ArrayList(this.pendingTeleports);
        this.pendingTeleports.clear();
        return requests;
    }

    public boolean createArena(String name) {
        if (this.arenas.containsKey(name.toLowerCase())) {
            return false;
        } else {
            this.arenas.put(name.toLowerCase(), new Arena(name));
            return true;
        }
    }

    public boolean deleteArena(String name) {
        Arena arena = (Arena)this.arenas.get(name.toLowerCase());
        if (arena == null) {
            return false;
        } else if (arena.isOccupied()) {
            return false;
        } else {
            this.arenas.remove(name.toLowerCase());
            return true;
        }
    }

    @Nullable
    public Arena getArena(String name) {
        return (Arena)this.arenas.get(name.toLowerCase());
    }

    public Collection<Arena> getAllArenas() {
        return this.arenas.values();
    }

    public void joinQueue(PlayerRef playerRef, String arenaName, World world) {
        Arena arena = (Arena)this.arenas.get(arenaName.toLowerCase());
        if (arena != null) {
            if (arena.isConfigured()) {
                UUID playerId = playerRef.getUuid();
                if (!arena.isPlayerInArena(playerId)) {
                    if (!arena.getQueue().contains(playerId)) {
                        arena.addToQueue(playerId);
                        this.activePlayers.put(playerId, playerRef);
                        this.tryStartMatch(arena);
                    }
                }
            }
        }
    }

    private void tryStartMatch(Arena arena) {
        if (arena.getQueue().size() >= 2 && !arena.isOccupied()) {
            UUID player1Id = (UUID)arena.getQueue().poll();
            UUID player2Id = (UUID)arena.getQueue().poll();
            if (player1Id != null && player2Id != null) {
                this.startMatch(arena, player1Id, player2Id);
            }
        }

    }

    private void startMatch(Arena arena, UUID player1Id, UUID player2Id) {
        PlayerRef player1Ref = (PlayerRef)this.activePlayers.get(player1Id);
        PlayerRef player2Ref = (PlayerRef)this.activePlayers.get(player2Id);
        if (player1Ref != null && player2Ref != null) {
            Transform pos1 = player1Ref.getTransform();
            Transform pos2 = player2Ref.getTransform();
            this.originalPositions.put(player1Id, pos1);
            this.originalPositions.put(player2Id, pos2);
            arena.setPlayersInArena(player1Id, player2Id);
            this.playerToArena.put(player1Id, arena.getName().toLowerCase());
            this.playerToArena.put(player2Id, arena.getName().toLowerCase());
            player1Ref.sendMessage(Message.raw("§a§l[PvP Arena] §eThe battle begins! Fight your opponent!!"));
            player2Ref.sendMessage(Message.raw("§a§l[PvP Arena] §eThe battle begins! Fight your opponent!"));
            double[] spawn1 = arena.getSpawn1();
            double[] spawn2 = arena.getSpawn2();
            if (spawn1 != null && spawn2 != null) {
                this.pendingTeleports.add(new TeleportRequest(player1Id, player1Ref, spawn1[0], spawn1[1], spawn1[2], pos1));
                this.pendingTeleports.add(new TeleportRequest(player2Id, player2Ref, spawn2[0], spawn2[1], spawn2[2], pos2));
                player1Ref.sendMessage(Message.raw(String.format("§7Teleport for Spawn 1: %.1f, %.1f, %.1f", spawn1[0], spawn1[1], spawn1[2])));
                player2Ref.sendMessage(Message.raw(String.format("§7Teleport for Spawn 2: %.1f, %.1f, %.1f", spawn2[0], spawn2[1], spawn2[2])));
            }

        }
    }

    public void endMatch(UUID deadPlayerId, World world) {
        String arenaName = (String)this.playerToArena.get(deadPlayerId);
        if (arenaName != null) {
            Arena arena = (Arena)this.arenas.get(arenaName);
            if (arena != null) {
                UUID player1Id = arena.getPlayer1InArena();
                UUID player2Id = arena.getPlayer2InArena();
                if (player1Id != null && player2Id != null) {
                    UUID winnerId = deadPlayerId.equals(player1Id) ? player2Id : player1Id;
                    PlayerRef player1Ref = (PlayerRef)this.activePlayers.get(player1Id);
                    PlayerRef player2Ref = (PlayerRef)this.activePlayers.get(player2Id);
                    PlayerRef winnerRef = (PlayerRef)this.activePlayers.get(winnerId);
                    PlayerRef loserRef = (PlayerRef)this.activePlayers.get(deadPlayerId);
                    Transform pos1 = (Transform)this.originalPositions.get(player1Id);
                    Transform pos2 = (Transform)this.originalPositions.get(player2Id);
                    if (player1Ref != null && pos1 != null) {
                        this.pendingTeleports.add(new TeleportRequest(player1Id, player1Ref, pos1.getPosition().getX(), pos1.getPosition().getY(), pos1.getPosition().getZ(), (Transform)null));
                    }

                    if (player2Ref != null && pos2 != null) {
                        this.pendingTeleports.add(new TeleportRequest(player2Id, player2Ref, pos2.getPosition().getX(), pos2.getPosition().getY(), pos2.getPosition().getZ(), (Transform)null));
                    }

                    if (player1Ref != null) {
                        player1Ref.sendMessage(Message.raw("&a&l[PvP Arena] &eThe fight is over!"));
                    }

                    if (player2Ref != null) {
                        player2Ref.sendMessage(Message.raw("&a&l[PvP Arena] &eThe fight is over!"));
                    }

                    if (winnerRef != null) {
                        winnerRef.sendMessage(Message.raw("&6&Congratulations! &aYou won the fight!"));
                    }

                    if (loserRef != null) {
                        loserRef.sendMessage(Message.raw("&c&lDefeat! &eYou have been defeated!"));
                    }

                    this.originalPositions.remove(player1Id);
                    this.originalPositions.remove(player2Id);
                    this.playerToArena.remove(player1Id);
                    this.playerToArena.remove(player2Id);
                    this.activePlayers.remove(player1Id);
                    this.activePlayers.remove(player2Id);
                    arena.clearArena();
                    this.tryStartMatch(arena);
                }
            }
        }
    }

    public boolean isPlayerInArena(UUID playerId) {
        return this.playerToArena.containsKey(playerId);
    }

    @Nullable
    public String getPlayerArena(UUID playerId) {
        return (String)this.playerToArena.get(playerId);
    }
}
