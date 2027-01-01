package com.skd.hellasbestiary.network;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraftforge.event.network.CustomPayloadEvent;

/**
 * Sent from the server to the client to ensure that an entity
 * with the Curse of Circe potion effect is correctly rendered as a pig.
 **/
public class SCurseOfCircePacket {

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

    public static void handle(final SCurseOfCircePacket message, final CustomPayloadEvent.Context context) {
        if (context.isClientSide()) {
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
        context.setPacketHandled(true);
    }
}
