package com.skd.hellasbestiary.util;

import com.skd.hellasbestiary.HellasBestiary;
import com.skd.hellasbestiary.item.InstrumentItem;
import com.skd.hellasbestiary.network.CPlayNotePacket;
import com.skd.hellasbestiary.network.HBNetwork;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.PacketDistributor;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;
import java.util.Optional;

public final class SongManager {

    private SongManager() {
    }

    /**
     * Play part of the given song at the position of the given entity
     *
     * @param entity     the entity
     * @param instrument the instrument being used
     * @param songName   the resource location of the song
     * @param worldTime  the amount of time the song has been playing,
     *                   or the world time for universally synchronized songs
     * @param volume     the song volume for the treble
     * @param volumeBass the song volume for the bass
     * @return if the note was successfully played
     **/
    public static boolean playMusic(final LivingEntity entity, final InstrumentItem instrument, final ResourceLocation songName,
                                    final long worldTime, final float volume, final float volumeBass) {
        final Optional<Song> song = Optional.ofNullable(HellasBestiary.SONG_MAP.get(songName));
        if (song.isPresent() && song.get().shouldPlayNote(worldTime)) {
            final List<Integer> treble = song.get().getTrebleNotes(worldTime);
            final List<Integer> bass = song.get().getBassNotes(worldTime);
            for (final Integer note : treble) {
                playNoteAt(entity, instrument, note, volume);
            }
            for (final Integer note : bass) {
                playNoteAt(entity, instrument, note, volumeBass);
            }
            return !treble.isEmpty() || !bass.isEmpty();
        }
        return false;
    }

    public static void playNoteAt(final LivingEntity entity, final InstrumentItem instrument, final int note, final float volume) {
        HBNetwork.send(new CPlayNotePacket(entity.getId(), note, instrument.getSound(), volume), PacketDistributor.SERVER.noArg());
    }
}
