package com.skd.hellasbestiary;

import com.mojang.logging.LogUtils;
import com.skd.hellasbestiary.capability.HBAttachments;
import com.skd.hellasbestiary.client.HBClientEvents;
import com.skd.hellasbestiary.network.HBNetwork;
import com.skd.hellasbestiary.network.SQuestPacket;
import com.skd.hellasbestiary.network.SSongPacket;
import com.skd.hellasbestiary.util.CodecJsonDataManager;
import com.skd.hellasbestiary.util.Quest;
import com.skd.hellasbestiary.util.Song;
import com.skd.hellasbestiary.worldgen.maze.WeightedTemplateList;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.config.ModConfigEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddServerReloadListenersEvent;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;

@Mod(HellasBestiary.MOD_ID)
public class HellasBestiary {
    public static final String MOD_ID = "hellas_bestiary";
    public static final Logger LOGGER = LogUtils.getLogger();

    private static boolean isRpgGodsLoaded;

    private static final CodecJsonDataManager<WeightedTemplateList> MAZE_PIECE_JSON_MANAGER =
            new CodecJsonDataManager<>("worldgen/maze_piece", WeightedTemplateList.CODEC);

    public static final Map<Identifier, Quest> QUEST_MAP = new HashMap<>();
    private static final CodecJsonDataManager<Quest> QUEST_JSON_MANAGER =
            new CodecJsonDataManager<>("quests", Quest.CODEC).onLoad(data -> {
                QUEST_MAP.clear();
                QUEST_MAP.putAll(data);
            });

    public static final Map<Identifier, Song> SONG_MAP = new HashMap<>();
    private static final CodecJsonDataManager<Song> SONG_JSON_MANAGER =
            new CodecJsonDataManager<>("songs", Song.CODEC).onLoad(data -> {
                SONG_MAP.clear();
                SONG_MAP.putAll(data);
            });

    public HellasBestiary(final IEventBus modBus, final ModContainer container) {
        HBRegistry.register(modBus);
        HBAttachments.register(modBus);
        modBus.addListener(HBNetwork::register);
        // datapack sync: send quest data to players (map is refreshed on load)
        QUEST_JSON_MANAGER.subscribeAsSyncable(SQuestPacket::new);
        // datapack sync: send song data to players (map is refreshed on load)
        SONG_JSON_MANAGER.subscribeAsSyncable(SSongPacket::new);
        container.registerConfig(ModConfig.Type.COMMON, HBConfig.SPEC);
        modBus.addListener(HellasBestiary::loadConfig);
        modBus.addListener(HellasBestiary::reloadConfig);
        modBus.addListener(HellasBestiary::commonSetup);
        modBus.register(HBEvents.ModHandler.class);
        NeoForge.EVENT_BUS.register(HBEvents.ForgeHandler.class);
        NeoForge.EVENT_BUS.addListener(HellasBestiary::addReloadListeners);
        if (FMLEnvironment.getDist() == Dist.CLIENT) {
            NeoForge.EVENT_BUS.register(HBClientEvents.ForgeHandler.class);
        }
        LOGGER.info("Hellas Bestiary is loading");
    }

    public static void commonSetup(final FMLCommonSetupEvent event) {
        isRpgGodsLoaded = ModList.get().isLoaded("rpggods");
    }

    public static void addReloadListeners(final AddServerReloadListenersEvent event) {
        event.addListener(QUEST_JSON_MANAGER.getKey(), QUEST_JSON_MANAGER);
        event.addListener(MAZE_PIECE_JSON_MANAGER.getKey(), MAZE_PIECE_JSON_MANAGER);
        event.addListener(SONG_JSON_MANAGER.getKey(), SONG_JSON_MANAGER);
    }

    public static WeightedTemplateList getMazePiece(final Identifier id) {
        return MAZE_PIECE_JSON_MANAGER.getData().getOrDefault(id, WeightedTemplateList.EMPTY);
    }

    public static boolean isRpgGodsLoaded() {
        return isRpgGodsLoaded;
    }

    public static void loadConfig(final ModConfigEvent.Loading event) {
        HBConfig.CONFIG.bake();
    }

    public static void reloadConfig(final ModConfigEvent.Reloading event) {
        HBConfig.CONFIG.bake();
    }
}
