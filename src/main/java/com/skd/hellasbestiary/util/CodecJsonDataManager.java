/*
The MIT License (MIT)

Copyright (c) 2020 Joseph Bettendorff a.k.a. "Commoble"
 */

package com.skd.hellasbestiary.util;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Codec-based data manager for loading data.
 * Ported for 1.21.1 / Forge 52.
 *
 * @param <T> The type of the objects that the codec is parsing jsons as
 */
public class CodecJsonDataManager<T> extends SimpleJsonResourceReloadListener {

    private static final Gson STANDARD_GSON = new Gson();
    private static final Logger LOGGER = LogManager.getLogger();

    private final Codec<T> codec;
    private final String folderName;
    protected Map<ResourceLocation, T> data = new HashMap<>();
    private Consumer<Map<ResourceLocation, T>> onLoad = loaded -> {};

    public CodecJsonDataManager(String folderName, Codec<T> codec) {
        this(folderName, codec, STANDARD_GSON);
    }

    public CodecJsonDataManager(String folderName, Codec<T> codec, Gson gson) {
        super(gson, folderName);
        this.folderName = folderName;
        this.codec = codec;
    }

    public Map<ResourceLocation, T> getData() {
        return this.data;
    }

    public CodecJsonDataManager<T> onLoad(final Consumer<Map<ResourceLocation, T>> listener) {
        this.onLoad = listener;
        return this;
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> jsons, ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<ResourceLocation, T> newMap = new HashMap<>();

        for (Entry<ResourceLocation, JsonElement> entry : jsons.entrySet()) {
            ResourceLocation key = entry.getKey();
            JsonElement element = entry.getValue();
            this.codec.decode(JsonOps.INSTANCE, element)
                    .resultOrPartial(partial -> LOGGER.error("Failed to parse data json for {} due to: {}", key, partial))
                    .ifPresent(result -> newMap.put(key, result.getFirst()));
        }

        this.data = newMap;
        this.onLoad.accept(this.data);
        LOGGER.info("Data loader for {} loaded {} jsons", this.folderName, this.data.size());
    }

    /**
     * This should be called at most once, during construction of your mod (static init of your main mod class is fine)
     * Calling this method automatically subscribes a packet-sender to {@link OnDatapackSyncEvent}.
     * @param <PACKET> the packet type that will be sent
     * @param packetFactory  A packet constructor or factory method that converts the given map to a packet object to send
     * @return this manager object
     */
    public <PACKET extends CustomPacketPayload> CodecJsonDataManager<T> subscribeAsSyncable(
            final Function<Map<ResourceLocation, T>, PACKET> packetFactory) {
        NeoForge.EVENT_BUS.addListener(this.getDatapackSyncListener(packetFactory));
        return this;
    }

    /** Generate an event listener function for the on-datapack-sync event **/
    private <PACKET extends CustomPacketPayload> Consumer<OnDatapackSyncEvent> getDatapackSyncListener(
            final Function<Map<ResourceLocation, T>, PACKET> packetFactory) {
        return event -> {
            final CustomPacketPayload packet = packetFactory.apply(this.data);
            event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, packet));
        };
    }
}
