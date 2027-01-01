package com.skd.hellasbestiary;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.skd.hellasbestiary.enchantment.HBEnchantments;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class HBSavedData extends SavedData {

    private static final String KEY_PLAYERS = "FlyingPlayers";

    public static final Codec<HBSavedData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.listOf().fieldOf(KEY_PLAYERS).forGetter(HBSavedData::playerIds)
    ).apply(instance, HBSavedData::new));

    public static final SavedDataType<HBSavedData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "saved_data"),
            HBSavedData::new, CODEC, DataFixTypes.SAVED_DATA_RAIDS
    );

    private final List<UUID> flyingPlayers = new ArrayList<>();

    private HBSavedData() {
    }

    private HBSavedData(final List<String> playerIds) {
        for (final String id : playerIds) {
            flyingPlayers.add(UUID.fromString(id));
        }
    }

    public static HBSavedData getOrCreate(final ServerLevel server) {
        return server.getServer().getLevel(Level.OVERWORLD).getDataStorage()
                .computeIfAbsent(TYPE);
    }

    public void addFlyingPlayer(final Player player) {
        flyingPlayers.add(player.getUUID());
        player.getAbilities().mayfly = true;
        player.onUpdateAbilities();
        setDirty();
    }

    public void removeFlyingPlayer(final Player player) {
        flyingPlayers.remove(player.getUUID());
        player.getAbilities().mayfly = false;
        player.getAbilities().flying = false;
        player.onUpdateAbilities();
        setDirty();
    }

    public boolean hasFlyingPlayer(final Player player) {
        return flyingPlayers.contains(player.getUUID());
    }

    public List<UUID> getFlyingPlayers() {
        return flyingPlayers;
    }

    private List<String> playerIds() {
        final List<String> ids = new ArrayList<>();
        for (final UUID uuid : flyingPlayers) {
            ids.add(uuid.toString());
        }
        return ids;
    }

    /**
     * @param player the player
     * @return true if the player is wearing enchanted Winged Sandals
     */
    public static boolean validatePlayer(final Player player) {
        final ItemStack feet = player.getItemBySlot(EquipmentSlot.FEET);
        return feet.is(HBRegistry.ItemReg.WINGED_SANDALS.get())
                && HBEnchantments.getLevel(feet, HBRegistry.EnchantmentReg.FLYING) > 0;
    }
}
