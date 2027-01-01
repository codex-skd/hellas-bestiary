package com.skd.hellasbestiary.network;

import com.mojang.serialization.Codec;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.util.Song;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;

/**
 * Called when datapacks are (re)loaded.
 * Sent from the server to the client with a map of
 * Identifier IDs and Songs
 **/
public class SSongPacket implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SSongPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "song"));

    protected static final Codec<Map<Identifier, Song>> SONG_MAP_CODEC = Codec.unboundedMap(Identifier.CODEC, Song.CODEC);

    public final Map<Identifier, Song> data;

    /**
     * @param data the data map
     **/
    public SSongPacket(final Map<Identifier, Song> data) {
        this.data = data;
    }

    public static final StreamCodec<FriendlyByteBuf, SSongPacket> CODEC = StreamCodec.of(
            (buf, msg) -> buf.writeJsonWithCodec(SONG_MAP_CODEC, msg.data),
            buf -> new SSongPacket(buf.readLenientJsonWithCodec(SONG_MAP_CODEC))
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /**
     * Handles the packet when it is received.
     *
     * @param message the SSongPacket
     * @param context the IPayloadContext
     */
    public static void handle(final SSongPacket message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            HellasBestiary.SONG_MAP.clear();
            HellasBestiary.SONG_MAP.putAll(message.data);
        });
    }
}
