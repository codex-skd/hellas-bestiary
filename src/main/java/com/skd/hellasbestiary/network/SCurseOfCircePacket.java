package com.skd.hellasbestiary.network;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sent from the server to the client to ensure that an entity
 * with the Curse of Circe potion effect is correctly rendered as a pig.
 **/
public class SCurseOfCircePacket implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<SCurseOfCircePacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "curse_of_circe"));

    public final int entityId;
    public final int duration;

    private SCurseOfCircePacket(final int entityId, final int duration) {
        this.entityId = entityId;
        this.duration = duration;
    }

    public static SCurseOfCircePacket addEffect(final int entityId, final int duration) {
        return new SCurseOfCircePacket(entityId, duration);
    }

    public static SCurseOfCircePacket removeEffect(final int entityId) {
        return new SCurseOfCircePacket(entityId, -1);
    }

    public static final StreamCodec<FriendlyByteBuf, SCurseOfCircePacket> CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeInt(msg.entityId);
                buf.writeInt(msg.duration);
            },
            buf -> new SCurseOfCircePacket(buf.readInt(), buf.readInt())
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final SCurseOfCircePacket message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            try {
                Class.forName("com.skd.hellasbestiary.client.CurseOfCirceClientHandler")
                        .getMethod("handle", SCurseOfCircePacket.class)
                        .invoke(null, message);
            } catch (final Exception e) {
                HellasBestiary.LOGGER.error("Failed to handle Curse of Circe packet on client", e);
            }
        });
    }
}
