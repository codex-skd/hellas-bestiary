package com.skd.hellasbestiary.network;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.Channel;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;

public final class HBNetwork {

    private static final int PROTOCOL_VERSION = 3;

    public static final SimpleChannel CHANNEL = ChannelBuilder
            .named(ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "channel"))
            .networkProtocolVersion(PROTOCOL_VERSION)
            .acceptedVersions(Channel.VersionTest.exact(PROTOCOL_VERSION))
            .clientAcceptedVersions(Channel.VersionTest.exact(PROTOCOL_VERSION))
            .serverAcceptedVersions(Channel.VersionTest.exact(PROTOCOL_VERSION))
            .optional()
            .simpleChannel();

    private HBNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(SSongPacket.class, id++)
                .direction(PacketFlow.CLIENTBOUND)
                .codec(SSongPacket.CODEC)
                .consumerMainThread(SSongPacket::handle)
                .add();
        CHANNEL.messageBuilder(SQuestPacket.class, id++)
                .direction(PacketFlow.CLIENTBOUND)
                .codec(SQuestPacket.CODEC)
                .consumerMainThread(SQuestPacket::handle)
                .add();
        CHANNEL.messageBuilder(SCurseOfCircePacket.class, id++)
                .direction(PacketFlow.CLIENTBOUND)
                .codec(SCurseOfCircePacket.CODEC)
                .consumerMainThread(SCurseOfCircePacket::handle)
                .add();
        CHANNEL.messageBuilder(CPlayNotePacket.class, id++)
                .direction(PacketFlow.SERVERBOUND)
                .codec(CPlayNotePacket.CODEC)
                .consumerMainThread(CPlayNotePacket::handle)
                .add();
    }

    public static <T> void send(final T message, final PacketDistributor.PacketTarget target) {
        CHANNEL.send(message, target);
    }
}
