package com.skd.hellasbestiary;

import com.skd.hellasbestiary.enchantment.HBEnchantments;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class HBSavedData extends SavedData {

    private static final String KEY_PLAYERS = "FlyingPlayers";

    private final List<UUID> flyingPlayers = new ArrayList<>();

    private HBSavedData() {
    }

    public static HBSavedData getOrCreate(final ServerLevel server) {
        return server.getServer().getLevel(Level.OVERWORLD).getDataStorage()
                .computeIfAbsent(new Factory<>(HBSavedData::new, HBSavedData::load, DataFixTypes.SAVED_DATA_RAIDS),
                        HellasBestiary.MOD_ID + "_saved_data");
    }

    public static HBSavedData load(final CompoundTag nbt, final HolderLookup.Provider provider) {
        final HBSavedData data = new HBSavedData();
        if (nbt.contains(KEY_PLAYERS, Tag.TAG_LIST)) {
            final ListTag playerList = nbt.getList(KEY_PLAYERS, Tag.TAG_STRING);
            for (int i = 0, il = playerList.size(); i < il; i++) {
                data.flyingPlayers.add(UUID.fromString(playerList.getString(i)));
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(final CompoundTag compound, final HolderLookup.Provider provider) {
        final ListTag flyingPlayerList = new ListTag();
        for (final UUID uuid : flyingPlayers) {
            flyingPlayerList.add(StringTag.valueOf(uuid.toString()));
        }
        compound.put(KEY_PLAYERS, flyingPlayerList);
        return compound;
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
