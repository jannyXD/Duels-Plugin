package com.example.plugin;

import com.hypixel.hytale.server.core.event.events.player.PlayerInteractEvent;
import com.hypixel.hytale.server.core.event.events.player.PlayerReadyEvent;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.example.plugin.commands.ExampleCommand;
import com.example.plugin.commands.PvPArenaCreateCommand;
import com.example.plugin.commands.PvPArenaDeleteCommand;
import com.example.plugin.commands.PvPArenaJoinCommand;
import com.example.plugin.commands.PvPArenaLeaveCommand;
import com.example.plugin.commands.PvPArenaListCommand;
import com.example.plugin.commands.PvPArenaSetSpawnCommand;
import com.example.plugin.events.ArenaDeathHandler;
import com.example.plugin.events.ExampleEvent;
import javax.annotation.Nonnull;

public class ExamplePlugin extends JavaPlugin {
    public ExamplePlugin(@Nonnull JavaPluginInit init) {
        super(init);
    }

    protected void setup() {
        //this.getCommandRegistry().registerCommand(new ExampleCommand("example", "An example command"));
        this.getCommandRegistry().registerCommand(new PvPArenaCreateCommand());
        this.getCommandRegistry().registerCommand(new PvPArenaSetSpawnCommand());
        this.getCommandRegistry().registerCommand(new PvPArenaListCommand());
        this.getCommandRegistry().registerCommand(new PvPArenaDeleteCommand());
        this.getCommandRegistry().registerCommand(new PvPArenaJoinCommand());
        this.getCommandRegistry().registerCommand(new PvPArenaLeaveCommand());
        this.getEventRegistry().registerGlobal(PlayerReadyEvent.class, ExampleEvent::onPlayerReady);
        this.getEventRegistry().registerGlobal(PlayerInteractEvent.class, ArenaDeathHandler::onPlayerInteract);
    }
}
