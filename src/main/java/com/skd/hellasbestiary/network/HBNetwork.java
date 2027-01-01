package com.skd.hellasbestiary.network;

import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class HBNetwork {

    private HBNetwork() {
    }

    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("3").optional();
        registrar.playToClient(SSongPacket.TYPE, SSongPacket.CODEC, SSongPacket::handle);
        registrar.playToClient(SQuestPacket.TYPE, SQuestPacket.CODEC, SQuestPacket::handle);
        registrar.playToClient(SCurseOfCircePacket.TYPE, SCurseOfCircePacket.CODEC, SCurseOfCircePacket::handle);
        registrar.playToServer(CPlayNotePacket.TYPE, CPlayNotePacket.CODEC, CPlayNotePacket::handle);
    }
}
