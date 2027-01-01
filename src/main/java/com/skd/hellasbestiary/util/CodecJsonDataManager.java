/*
The MIT License (MIT)

Copyright (c) 2020 Joseph Bettendorff a.k.a. "Commoble"
*/

package com.skd.hellasbestiary.util;

import com.mojang.serialization.Codec;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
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
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Codec-based data manager for loading data.
 * Ported for 1.21.1 / Forge 52.
 *
 * @param <T> The type of the objects that the codec is parsing jsons as
 */
public class CodecJsonDataManager<T> extends SimpleJsonResourceReloadListener<T> {

    private static final Logger LOGGER = LogManager.getLogger();

    private final Codec<T> codec;
    private final String folderName;
    private final Identifier key;
    protected Map<Identifier, T> data = new HashMap<>();
    private Consumer<Map<Identifier, T>> onLoad = loaded -> {};

    public CodecJsonDataManager(String folderName, Codec<T> codec) {
        super(codec, FileToIdConverter.json(folderName));
        this.folderName = folderName;
        this.key = Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, folderName);
        this.codec = codec;
    }

    public Identifier getKey() {
        return this.key;
    }

    public Map<Identifier, T> getData() {
        return this.data;
    }

    public CodecJsonDataManager<T> onLoad(final Consumer<Map<Identifier, T>> listener) {
        this.onLoad = listener;
        return this;
    }

    @Override
    protected void apply(Map<Identifier, T> preparations, ResourceManager resourceManager, ProfilerFiller profiler) {
        this.data = preparations;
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
            final Function<Map<Identifier, T>, PACKET> packetFactory) {
        NeoForge.EVENT_BUS.addListener(this.getDatapackSyncListener(packetFactory));
        return this;
    }

    /** Generate an event listener function for the on-datapack-sync event **/
    private <PACKET extends CustomPacketPayload> Consumer<OnDatapackSyncEvent> getDatapackSyncListener(
            final Function<Map<Identifier, T>, PACKET> packetFactory) {
        return event -> {
            final CustomPacketPayload packet = packetFactory.apply(this.data);
            event.getRelevantPlayers().forEach(player -> PacketDistributor.sendToPlayer(player, packet));
        };
    }
}
