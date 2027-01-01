package com.skd.hellasbestiary.network;

import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Sent from the client to the server when an instrument note is played.
 * The server forwards the sound and particles to nearby players.
 **/
public class CPlayNotePacket implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<CPlayNotePacket> TYPE =
            new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "play_note"));

    protected final int entity;
    protected final int note;
    protected final SoundEvent sound;
    protected final float volume;

    public CPlayNotePacket(final int entity, final int note, final SoundEvent sound, final float volume) {
        this.entity = entity;
        this.note = note;
        this.sound = sound;
        this.volume = volume;
    }

    public static final StreamCodec<FriendlyByteBuf, CPlayNotePacket> CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeInt(msg.entity);
                buf.writeInt(msg.note);
                buf.writeIdentifier(msg.sound.location());
                buf.writeFloat(msg.volume);
            },
            buf -> {
                final int entity = buf.readInt();
                final int note = buf.readInt();
                final Identifier soundId = buf.readIdentifier();
                final Holder.Reference<SoundEvent> soundHolder = BuiltInRegistries.SOUND_EVENT.get(soundId).orElse(null);
                final SoundEvent sound = soundHolder == null ? SoundEvents.NOTE_BLOCK_HARP.value() : soundHolder.value();
                final float volume = buf.readFloat();
                return new CPlayNotePacket(entity, note, sound, volume);
            }
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final CPlayNotePacket message, final IPayloadContext context) {
        context.enqueueWork(() -> {
            final ServerPlayer player = (ServerPlayer) context.player();
            if (player == null) {
                return;
            }
            final ServerLevel level = player.level();
            Entity entity = level.getEntity(message.entity);
            if (entity == null) {
                entity = player;
            }
            final int note = Mth.clamp(message.note, 0, 25);
            final float volume = Mth.clamp(message.volume, 0.0F, 3.0F);
            final float pitch = (float) Math.pow(2.0D, (double) (note - 12) / 12.0D);
            final double noteData = Math.pow(2.0D, (double) note / 24.0D);
            level.sendParticles(player, ParticleTypes.NOTE, true, false,
                    entity.getX(), entity.getEyeY(), entity.getZ(),
                    0, 1.0F, 0, 0, noteData);
            level.playSound(null, entity, message.sound, SoundSource.PLAYERS, volume, pitch);
        });
    }
}
