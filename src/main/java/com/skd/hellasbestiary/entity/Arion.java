package com.skd.hellasbestiary.entity;

import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.animal.horse.Markings;
import net.minecraft.world.entity.animal.horse.Variant;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class Arion extends Horse {

    public static final TagKey<Item> FOOD = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "arion_food"));
    public static final TagKey<Item> TRIGGER = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(HellasBestiary.MOD_ID, "arion_trigger"));

    public Arion(EntityType<? extends Arion> type, Level worldIn) {
        super(type, worldIn);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return AbstractHorse.createBaseHorseAttributes()
                .add(Attributes.ARMOR, 2.0D)
                .add(Attributes.STEP_HEIGHT, 1.5D);
    }

    public static Arion spawnArion(final ServerLevel level, final Player player, final Horse horse) {
        Arion entity = HBRegistry.EntityReg.ARION.get().create(level);
        if (entity == null) {
            return null;
        }
        entity.copyPosition(horse);
        entity.yBodyRot = horse.yBodyRot;
        if (horse.hasCustomName()) {
            entity.setCustomName(horse.getCustomName());
            entity.setCustomNameVisible(horse.isCustomNameVisible());
        }
        entity.setOwnerUUID(horse.getOwnerUUID());
        entity.setTamed(horse.isTamed());
        entity.setPersistenceRequired();
        entity.setPortalCooldown();
        entity.setAge(horse.getAge());
        level.addFreshEntity(entity);
        entity.finalizeSpawn(level, level.getCurrentDifficultyAt(horse.blockPosition()), MobSpawnType.CONVERSION, null);

        // transfer saddle/armor to this horse if possible
        ItemStack horseArmor = horse.getBodyArmorItem();
        if (!horseArmor.isEmpty()) {
            entity.setBodyArmorItem(horseArmor.copy());
            horse.setBodyArmorItem(ItemStack.EMPTY);
        }
        horse.discard();
        entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60));
        entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60));
        entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60));
        level.playLocalSound(entity.getX(), entity.getY(), entity.getZ(), SoundEvents.PLAYER_LEVELUP, entity.getSoundSource(), 1.0F, 1.0F, false);
        return entity;
    }



    @Override
    public boolean canMate(Animal otherAnimal) {
        return false;
    }

    @Override
    public boolean canUseSlot(net.minecraft.world.entity.EquipmentSlot slot) {
        return slot == net.minecraft.world.entity.EquipmentSlot.BODY || super.canUseSlot(slot);
    }

    @Override
    public Variant getVariant() {
        return Variant.WHITE;
    }

    @Override
    public Markings getMarkings() {
        return Markings.NONE;
    }

    @Override
    public int getMaxTemper() {
        return 200;
    }

    @Override
    protected void randomizeAttributes(RandomSource random) {
        AttributeInstance health = this.getAttribute(Attributes.MAX_HEALTH);
        if (health != null) health.setBaseValue(15.0F + (float) random.nextInt(8) + (float) random.nextInt(9) + 30.0F);
        AttributeInstance jump = this.getAttribute(Attributes.JUMP_STRENGTH);
        if (jump != null) jump.setBaseValue(0.4D + random.nextDouble() * 0.2D + random.nextDouble() * 0.2D + random.nextDouble() * 0.2D + 0.25F);
        AttributeInstance speed = this.getAttribute(Attributes.MOVEMENT_SPEED);
        double spd = (0.45D + random.nextDouble() * 0.3D + random.nextDouble() * 0.3D + random.nextDouble() * 0.3D) * 0.25D + 0.21F;
        if (speed != null) speed.setBaseValue(spd);
    }

    @Override
    protected boolean handleEating(final Player player, final ItemStack stack) {
        if (stack.is(FOOD)) {
            return super.handleEating(player, stack);
        }
        return false;
    }

    @Override
    public boolean isFood(ItemStack stack) {
        return stack.is(FOOD);
    }

    
    @Override
    public InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (!this.isBaby()) {
            if (this.isTamed() && player.isSecondaryUseActive()) {
                this.openCustomInventoryScreen(player);
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }

            if (this.isVehicle()) {
                return super.mobInteract(player, hand);
            }
        }

        if (!itemstack.isEmpty()) {
            if (this.isFood(itemstack)) {
                return this.fedFood(player, itemstack);
            }

            InteractionResult actionresulttype = itemstack.interactLivingEntity(player, this, hand);
            if (actionresulttype.consumesAction()) {
                return actionresulttype;
            }

            if (!this.isTamed()) {
                this.makeMad();
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }

            boolean flag = !this.isBaby() && !this.isSaddled() && itemstack.is(Items.SADDLE);
            if (itemstack.getItem() instanceof net.minecraft.world.item.AnimalArmorItem || flag) {
                this.openCustomInventoryScreen(player);
                return InteractionResult.sidedSuccess(this.level().isClientSide);
            }
        }

        if (this.isTamed() && !this.isBaby()) {
            this.doPlayerRide(player);
            return InteractionResult.sidedSuccess(this.level().isClientSide);
        }
        return InteractionResult.PASS;
    }
}
