package com.skd.hellasbestiary.network;

import com.mojang.serialization.Codec;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.util.Song;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.network.CustomPayloadEvent;

import java.util.Map;

/**
 * Called when datapacks are (re)loaded.
 * Sent from the server to the client with a map of
 * ResourceLocation IDs and Songs
 **/
public class SSongPacket {

    protected static final Codec<Map<ResourceLocation, Song>> SONG_MAP_CODEC = Codec.unboundedMap(ResourceLocation.CODEC, Song.CODEC);

    public final Map<ResourceLocation, Song> data;

    /**
     * @param data the data map
     **/
    public SSongPacket(final Map<ResourceLocation, Song> data) {
        this.data = data;
    }

    public static final StreamCodec<FriendlyByteBuf, SSongPacket> CODEC = StreamCodec.of(
            (buf, msg) -> buf.writeJsonWithCodec(SONG_MAP_CODEC, msg.data),
            buf -> new SSongPacket(buf.readJsonWithCodec(SONG_MAP_CODEC))
    );

    /**
     * Handles the packet when it is received.
     *
     * @param message the SSongPacket
     * @param context the NetworkEvent.Context
     */
    public static void handle(final SSongPacket message, final CustomPayloadEvent.Context context) {
        if (context.isClientSide()) {
            context.enqueueWork(() -> {
                HellasBestiary.SONG_MAP.clear();
                HellasBestiary.SONG_MAP.putAll(message.data);
            });
        }
        context.setPacketHandled(true);
    }
}
