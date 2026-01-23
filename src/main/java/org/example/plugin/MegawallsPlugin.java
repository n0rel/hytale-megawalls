package org.example.plugin;

import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;

import org.hibernate.jpa.HibernatePersistenceProvider;

import java.util.List;
import java.util.function.Consumer;

import javax.annotation.Nonnull;

import org.example.plugin.Commands.KitSelectCommand;
import org.example.plugin.Megawalls.Classes.IMWClass;
import org.example.plugin.Megawalls.PlayerData;
import org.example.plugin.Megawalls.Repository;
import org.example.plugin.Megawalls.Classes.EndermanClass;
import org.example.plugin.Megawalls.Classes.HunterClass;

import com.hypixel.hytale.server.core.event.events.player.PlayerConnectEvent;



public class MegawallsPlugin extends JavaPlugin {

    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public MegawallsPlugin(@Nonnull JavaPluginInit init) {
        super(init);
        LOGGER.atInfo().log("Hello from " + this.getName() + " version " + this.getManifest().getVersion().toString());
    }

    /// Main plugin bootstrap function
    @Override
    protected void setup() {
        LOGGER.atInfo().log("Setting up plugin " + this.getName());

        // Directly use Hibernate provider instead of relying on ServiceLoader discovery
        HibernatePersistenceProvider provider = new HibernatePersistenceProvider();
        Repository dataRepository = new Repository(
            provider.createEntityManagerFactory("megawalls", null).createEntityManager()
        );

        // Create Megawalls Classes
        List<IMWClass> megawallsClasses = List.of(
            new EndermanClass(),
            new HunterClass()
        );

        // Create login event
        Consumer<PlayerConnectEvent> playerConnectEvent = (event) -> {

            // Add player if he doesn't exist
            PlayerData data = dataRepository.getPlayerData(event.getPlayerRef().getUuid());
            if (data == null) {
                dataRepository.savePlayerData(new PlayerData(
                    event.getPlayerRef().getUuid(),
                    megawallsClasses.get(0).getClassName()
                ));
            }

        };
        this.getEventRegistry().register(PlayerConnectEvent.class, playerConnectEvent);

        // Register commands
        this.getCommandRegistry().registerCommand(
            new KitSelectCommand(megawallsClasses, dataRepository)
        );
    }
}