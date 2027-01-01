package com.skd.hellasbestiary.network;

import com.mojang.serialization.Codec;
import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.util.Quest;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.network.CustomPayloadEvent;

import java.util.Map;

/**
 * Called when datapacks are (re)loaded.
 * Sent from the server to the client with a map of
 * ResourceLocation IDs and Quests
 **/
public class SQuestPacket {

    protected static final Codec<Map<ResourceLocation, Quest>> QUEST_MAP_CODEC = Codec.unboundedMap(ResourceLocation.CODEC, Quest.CODEC);

    public final Map<ResourceLocation, Quest> data;

    /**
     * @param data the data map
     **/
    public SQuestPacket(final Map<ResourceLocation, Quest> data) {
        this.data = data;
    }

    public static final StreamCodec<FriendlyByteBuf, SQuestPacket> CODEC = StreamCodec.of(
            (buf, msg) -> buf.writeJsonWithCodec(QUEST_MAP_CODEC, msg.data),
            buf -> new SQuestPacket(buf.readJsonWithCodec(QUEST_MAP_CODEC))
    );

    /**
     * Handles the packet when it is received.
     *
     * @param message the SQuestPacket
     * @param context the NetworkEvent.Context
     */
    public static void handle(final SQuestPacket message, final CustomPayloadEvent.Context context) {
        if (context.isClientSide()) {
            context.enqueueWork(() -> {
                HellasBestiary.QUEST_MAP.clear();
                HellasBestiary.QUEST_MAP.putAll(message.data);
            });
        }
        context.setPacketHandled(true);
    }
}
