package com.skd.hellasbestiary.capability;

import com.mojang.serialization.Codec;
import com.skd.hellasbestiary.HellasBestiary;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

public final class HBAttachments {

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, HellasBestiary.MOD_ID);

    public static final Supplier<AttachmentType<FriendlyGuardian>> FRIENDLY_GUARDIAN =
            ATTACHMENTS.register("friendly_guardian", () -> AttachmentType.builder(() -> new FriendlyGuardian(false))
                    .serialize(Codec.BOOL.fieldOf("enabled").xmap(FriendlyGuardian::new, FriendlyGuardian::isEnabled))
                    .build());

    public static void register(final IEventBus modBus) {
        ATTACHMENTS.register(modBus);
    }
}
