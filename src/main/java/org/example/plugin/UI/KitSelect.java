package org.example.plugin.UI;

import com.hypixel.hytale.codec.Codec;
import com.hypixel.hytale.codec.KeyedCodec;
import com.hypixel.hytale.codec.builder.BuilderCodec;
import com.hypixel.hytale.component.Ref;
import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.protocol.packets.interface_.CustomPageLifetime;
import com.hypixel.hytale.protocol.packets.interface_.CustomUIEventBindingType;
import com.hypixel.hytale.server.core.entity.entities.player.pages.InteractiveCustomUIPage;
import com.hypixel.hytale.server.core.ui.builder.EventData;
import com.hypixel.hytale.server.core.ui.builder.UICommandBuilder;
import com.hypixel.hytale.server.core.ui.builder.UIEventBuilder;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import com.hypixel.hytale.server.core.util.NotificationUtil;
import com.hypixel.hytale.protocol.packets.interface_.NotificationStyle;
import com.hypixel.hytale.server.core.Message;

import java.util.List;

import javax.annotation.Nonnull;

import org.example.plugin.Megawalls.PlayerData;
import org.example.plugin.Megawalls.Repository;
import org.example.plugin.Megawalls.Classes.IMWClass;

public class KitSelect extends InteractiveCustomUIPage<KitSelect.KitEventData> {
    
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();


     // Path relative to Common/UI/Custom/
    public static final String LAYOUT = "Megawalls/KitSelect/General.ui";
    private List<IMWClass> megawallsClasses;
    private final PlayerRef playerRef;
    private PlayerData playerData;
    private Repository dataRepository;

    public KitSelect(
        @Nonnull PlayerRef playerRef, 
        List<IMWClass> megawallsClasses,
        Repository repository
    ) {
        super(playerRef, CustomPageLifetime.CanDismiss, KitEventData.CODEC);
        this.playerRef = playerRef;
        this.megawallsClasses = megawallsClasses;
        this.dataRepository = repository;

        this.playerData = repository.getPlayerData(playerRef.getUuid());
    }

    @Override
    public void build(
            @Nonnull Ref<EntityStore> ref,
            @Nonnull UICommandBuilder cmd,
            @Nonnull UIEventBuilder evt,
            @Nonnull Store<EntityStore> store
    ) {
        // Load the layout
        cmd.append(LAYOUT);


        String barIdentifier = "#ClassBar";
        for (int i = 0; i < this.megawallsClasses.size(); i++) {
            cmd.append(barIdentifier, "Megawalls/KitSelect/ClassBarTemplate.ui");

            String kitIdentifier = barIdentifier + "[" + i + "]";
            IMWClass megawallsClass = this.megawallsClasses.get(i);

            String textColor = (
                this.playerData.getSelectedClass().equals(megawallsClass.getClassName())
                ? "#00ff0d" 
                : "#ffffff"
            );
            // Set class thumbnail
            String classTextButton = """
            Group {
                Anchor: (Width: 120, Height: 120);
                Background: #000000;
                LayoutMode: Center;
                Padding: 20;

                TextButton {
                    @ClassThumbnailPath = "Megawalls/%s";
                    Text: "%s";
                    Anchor: (Width: 100, Height: 100);
                    Style: TextButtonStyle(
                        Default: (
                            Background: PatchStyle(TexturePath: @ClassThumbnailPath),
                            LabelStyle: (
                                FontSize: 16,
                                TextColor: %s,
                                FontName: "Secondary",
                                HorizontalAlignment: Center,
                                VerticalAlignment: Center
                            )
                        ),
                        Hovered: (
                            Background: PatchStyle(TexturePath: @ClassThumbnailPath),
                            LabelStyle: (
                                RenderBold: true,
                                FontSize: 20,
                                TextColor: #000000,
                                FontName: "Secondary",
                                HorizontalAlignment: Center,
                                VerticalAlignment: Center
                            )
                        )
                    );
                }
            }
            """.formatted(
                megawallsClass.getClassThumbnail(), 
                megawallsClass.getClassName(),
                textColor
            );

            cmd.appendInline(kitIdentifier, classTextButton);

            // Bind button click event
            evt.addEventBinding(
                CustomUIEventBindingType.Activating,
                kitIdentifier + "[0][0]",
                new EventData().append("Action", "kitselectbar." + megawallsClass.getClassName()),
                false
            );

        }
    }

    @Override
    public void handleDataEvent(
            @Nonnull Ref<EntityStore> ref,
            @Nonnull Store<EntityStore> store,
            @Nonnull KitEventData data
    ) {
        String[] data_str = data.action.split("\\.");
        switch (data_str[0]) {
            case "kitselectbar":
                NotificationUtil.sendNotification(
                    playerRef.getPacketHandler(),
                    Message.raw("You chose the " + data_str[1] + " class!"),
                    NotificationStyle.Success
                );

                this.playerData.setSelectedClass(data_str[1]);
                this.dataRepository.savePlayerData(this.playerData);

                this.rebuild();
        }
    }

    // Event data class with codec
    public static class KitEventData {
        public static final BuilderCodec<KitEventData> CODEC = BuilderCodec.builder(
                KitEventData.class, KitEventData::new
        )
        .append(new KeyedCodec<>("Action", Codec.STRING), (e, v) -> e.action = v, e -> e.action)
        .add()
        .build();

        private String action;

        public KitEventData() {}
    }
}
