package com.skd.hellasbestiary.network;

import com.mojang.serialization.Codec;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.util.Quest;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Map;

/**
 * Called when datapacks are (re)loaded.
 * Sent from the server to the client with a map of
 * Identifier IDs and Quests
 **/
public class SQuestPacket implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SQuestPacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "quest"));

    protected static final Codec<Map<Identifier, Quest>> QUEST_MAP_CODEC = Codec.unboundedMap(Identifier.CODEC, Quest.CODEC);

    public final Map<Identifier, Quest> data;

    /**
     * @param data the data map
     **/
    public SQuestPacket(final Map<Identifier, Quest> data) {
        this.data = data;
    }

    public static final StreamCodec<FriendlyByteBuf, SQuestPacket> CODEC = StreamCodec.of(
            (buf, msg) -> buf.writeJsonWithCodec(QUEST_MAP_CODEC, msg.data),
            buf -> new SQuestPacket(buf.readLenientJsonWithCodec(QUEST_MAP_CODEC))
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    /**
     * Handles the packet when it is received.
     *
     * @param message the SQuestPacket
     * @param context the IPayloadContext
     */
    public static void handle(final SQuestPacket message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            HellasBestiary.QUEST_MAP.clear();
            HellasBestiary.QUEST_MAP.putAll(message.data);
        });
    }
}
