package com.skd.hellasbestiary;

import com.mojang.logging.LogUtils;
import com.skd.hellasbestiary.capability.IFriendlyGuardian;
import com.skd.hellasbestiary.client.HBClientEvents;
import com.skd.hellasbestiary.network.HBNetwork;
import com.skd.hellasbestiary.network.SQuestPacket;
import com.skd.hellasbestiary.network.SSongPacket;
import com.skd.hellasbestiary.util.CodecJsonDataManager;
import com.skd.hellasbestiary.util.Quest;
import com.skd.hellasbestiary.util.Song;
import com.skd.hellasbestiary.worldgen.maze.WeightedTemplateList;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.common.capabilities.CapabilityToken;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import org.slf4j.Logger;

import java.util.HashMap;
import java.util.Map;

@Mod(HellasBestiary.MOD_ID)
public class HellasBestiary {
    public static final String MOD_ID = "hellas_bestiary";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final Capability<IFriendlyGuardian> FRIENDLY_GUARDIAN_CAP = CapabilityManager.get(new CapabilityToken<>() {
    });

    private static boolean isRpgGodsLoaded;

    private static final CodecJsonDataManager<WeightedTemplateList> MAZE_PIECE_JSON_MANAGER =
            new CodecJsonDataManager<>("worldgen/maze_piece", WeightedTemplateList.CODEC);

    public static final Map<ResourceLocation, Quest> QUEST_MAP = new HashMap<>();
    private static final CodecJsonDataManager<Quest> QUEST_JSON_MANAGER =
            new CodecJsonDataManager<>("quests", Quest.CODEC).onLoad(data -> {
                QUEST_MAP.clear();
                QUEST_MAP.putAll(data);
            });

    public static final Map<ResourceLocation, Song> SONG_MAP = new HashMap<>();
    private static final CodecJsonDataManager<Song> SONG_JSON_MANAGER =
            new CodecJsonDataManager<>("songs", Song.CODEC).onLoad(data -> {
                SONG_MAP.clear();
                SONG_MAP.putAll(data);
            });

    public HellasBestiary(final FMLJavaModLoadingContext context) {
        final IEventBus modBus = context.getModEventBus();
        HBRegistry.register(modBus);
        HBNetwork.register();
        // datapack sync: send quest data to players (map is refreshed on load)
        QUEST_JSON_MANAGER.subscribeAsSyncable(HBNetwork.CHANNEL, SQuestPacket::new);
        // datapack sync: send song data to players (map is refreshed on load)
        SONG_JSON_MANAGER.subscribeAsSyncable(HBNetwork.CHANNEL, SSongPacket::new);
        context.registerConfig(ModConfig.Type.COMMON, HBConfig.SPEC);
        modBus.addListener(HellasBestiary::loadConfig);
        modBus.addListener(HellasBestiary::reloadConfig);
        modBus.addListener(HellasBestiary::commonSetup);
        modBus.register(HBEvents.ModHandler.class);
        MinecraftForge.EVENT_BUS.register(HBEvents.ForgeHandler.class);
        MinecraftForge.EVENT_BUS.addListener(HellasBestiary::addReloadListeners);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.register(HBClientEvents.ForgeHandler.class);
        }
        LOGGER.info("Hellas Bestiary is loading");
    }

    public static void commonSetup(final FMLCommonSetupEvent event) {
        isRpgGodsLoaded = ModList.get().isLoaded("rpggods");
    }

    public static void addReloadListeners(final AddReloadListenerEvent event) {
        event.addListener(QUEST_JSON_MANAGER);
        event.addListener(MAZE_PIECE_JSON_MANAGER);
        event.addListener(SONG_JSON_MANAGER);
    }

    public static WeightedTemplateList getMazePiece(final ResourceLocation id) {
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
