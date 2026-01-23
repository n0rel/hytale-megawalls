package org.example.plugin.Commands;


import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

import java.util.List;

import javax.annotation.Nonnull;

import org.example.plugin.Megawalls.Repository;
import org.example.plugin.Megawalls.Classes.IMWClass;
import org.example.plugin.UI.KitSelect;

public class KitSelectCommand extends AbstractPlayerCommand {

    private List<IMWClass> megawallsClasses;
    private Repository dataRepository;

    public KitSelectCommand(List<IMWClass> megawallsClasses, Repository dataRepository) {
        super("kits", "Opens Kit Select");
        this.megawallsClasses = megawallsClasses;
        this.dataRepository = dataRepository;
    }

    @Override
    protected boolean canGeneratePermission() {
        return false;
    }

    @Override
    protected void execute(
            @Nonnull CommandContext context,
            @Nonnull Store<EntityStore> store,
            @Nonnull Ref<EntityStore> ref,
            @Nonnull PlayerRef playerRef,
            @Nonnull World world
    ) {
        Player player = store.getComponent(ref, Player.getComponentType());
        if (player == null) {
            context.sendMessage(Message.raw("Error: Could not get player"));
            return;
        }

        KitSelect page = new KitSelect(playerRef, this.megawallsClasses, this.dataRepository);
        player.getPageManager().openCustomPage(ref, store, page);
    }
}
