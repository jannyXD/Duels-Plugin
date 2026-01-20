package com.example.plugin.arena;


import java.util.LinkedList;
import java.util.Queue;
import java.util.UUID;
import javax.annotation.Nullable;

public class Arena {
    private final String name;
    private double[] spawn1;
    private double[] spawn2;
    private UUID player1InArena;
    private UUID player2InArena;
    private final Queue<UUID> queue;

    public Arena(String name) {
        this.name = name;
        this.queue = new LinkedList();
    }

    public String getName() {
        return this.name;
    }

    @Nullable
    public double[] getSpawn1() {
        return this.spawn1;
    }

    public void setSpawn1(double x, double y, double z) {
        this.spawn1 = new double[]{x, y, z};
    }

    @Nullable
    public double[] getSpawn2() {
        return this.spawn2;
    }

    public void setSpawn2(double x, double y, double z) {
        this.spawn2 = new double[]{x, y, z};
    }

    public boolean isConfigured() {
        return this.spawn1 != null && this.spawn2 != null;
    }

    public boolean isOccupied() {
        return this.player1InArena != null || this.player2InArena != null;
    }

    public Queue<UUID> getQueue() {
        return this.queue;
    }

    public void addToQueue(UUID playerId) {
        if (!this.queue.contains(playerId) && !this.isPlayerInArena(playerId)) {
            this.queue.add(playerId);
        }

    }

    public void removeFromQueue(UUID playerId) {
        this.queue.remove(playerId);
    }

    public boolean isPlayerInArena(UUID playerId) {
        if (playerId == null) {
            return false;
        } else {
            return this.player1InArena != null && this.player1InArena.equals(playerId) || this.player2InArena != null && this.player2InArena.equals(playerId);
        }
    }

    public void setPlayersInArena(UUID player1, UUID player2) {
        this.player1InArena = player1;
        this.player2InArena = player2;
    }

    @Nullable
    public UUID getPlayer1InArena() {
        return this.player1InArena;
    }

    @Nullable
    public UUID getPlayer2InArena() {
        return this.player2InArena;
    }

    public void clearArena() {
        this.player1InArena = null;
        this.player2InArena = null;
    }

    public int getQueueSize() {
        return this.queue.size();
    }
}
