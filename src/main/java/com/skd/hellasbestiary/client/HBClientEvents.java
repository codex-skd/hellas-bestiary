package com.skd.hellasbestiary.client;

import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.client.armor.HellenicArmorModel;
import com.skd.hellasbestiary.client.armor.NemeanArmorModel;
import com.skd.hellasbestiary.client.armor.WingedSandalsModel;
import com.skd.hellasbestiary.client.blockentity.CerberusHeadBlockEntityRenderer;
import com.skd.hellasbestiary.client.blockentity.GiganteHeadBlockEntityRenderer;
import com.skd.hellasbestiary.client.blockentity.HeadItemRenderers;
import com.skd.hellasbestiary.client.blockentity.OrthusHeadBlockEntityRenderer;
import com.skd.hellasbestiary.client.blockentity.VaseBlockEntityRenderer;
import com.skd.hellasbestiary.client.blockentity.model.CerberusHeadModel;
import com.skd.hellasbestiary.client.blockentity.model.GiganteHeadModel;
import com.skd.hellasbestiary.client.blockentity.model.OrthusHeadModel;
import com.skd.hellasbestiary.client.entity.layer.NemeanLionHideLayer;
import com.skd.hellasbestiary.client.entity.DragonToothHookRenderer;
import com.skd.hellasbestiary.client.entity.FakePigRenderer;
import com.skd.hellasbestiary.client.entity.PalladiumRenderer;
import com.skd.hellasbestiary.client.entity.SpearRenderer;
import com.skd.hellasbestiary.client.entity.SpellRenderer;
import com.skd.hellasbestiary.client.entity.WhirlRenderer;
import com.skd.hellasbestiary.client.entity.AraRenderer;
import com.skd.hellasbestiary.client.entity.AutomatonRenderer;
import com.skd.hellasbestiary.client.entity.BabySpiderRenderer;
import com.skd.hellasbestiary.client.entity.CerastesRenderer;
import com.skd.hellasbestiary.client.entity.CirceRenderer;
import com.skd.hellasbestiary.client.entity.CentaurRenderer;
import com.skd.hellasbestiary.client.entity.CyclopsRenderer;
import com.skd.hellasbestiary.client.entity.DrakainaRenderer;
import com.skd.hellasbestiary.client.entity.DryadRenderer;
import com.skd.hellasbestiary.client.entity.ElpisRenderer;
import com.skd.hellasbestiary.client.entity.EmpusaRenderer;
import com.skd.hellasbestiary.client.entity.FakePigRenderer;
import com.skd.hellasbestiary.client.entity.FuryRenderer;
import com.skd.hellasbestiary.client.entity.GorgonRenderer;
import com.skd.hellasbestiary.client.entity.GiganteRenderer;
import com.skd.hellasbestiary.client.entity.HarpyRenderer;
import com.skd.hellasbestiary.client.entity.LampadRenderer;
import com.skd.hellasbestiary.client.entity.MadCowRenderer;
import com.skd.hellasbestiary.client.entity.MakhaiRenderer;
import com.skd.hellasbestiary.client.entity.MinotaurRenderer;
import com.skd.hellasbestiary.client.entity.NaiadRenderer;
import com.skd.hellasbestiary.client.entity.SatyrRenderer;
import com.skd.hellasbestiary.client.entity.ShadeRenderer;
import com.skd.hellasbestiary.client.entity.SirenRenderer;
import com.skd.hellasbestiary.client.entity.SpartiRenderer;
import com.skd.hellasbestiary.client.entity.StymphalianRenderer;
import com.skd.hellasbestiary.client.entity.TritonRenderer;
import com.skd.hellasbestiary.client.entity.ArionRenderer;
import com.skd.hellasbestiary.client.entity.GoldenRamRenderer;
import com.skd.hellasbestiary.client.entity.OrthusRenderer;
import com.skd.hellasbestiary.client.entity.PegasusRenderer;
import com.skd.hellasbestiary.client.entity.UnicornRenderer;
import com.skd.hellasbestiary.client.entity.ArachneRenderer;
import com.skd.hellasbestiary.client.entity.BronzeBullRenderer;
import com.skd.hellasbestiary.client.entity.CerberusRenderer;
import com.skd.hellasbestiary.client.entity.CretanMinotaurRenderer;
import com.skd.hellasbestiary.client.entity.GiantBoarRenderer;
import com.skd.hellasbestiary.client.entity.HydraHeadRenderer;
import com.skd.hellasbestiary.client.entity.HydraRenderer;
import com.skd.hellasbestiary.client.entity.NemeanLionRenderer;
import com.skd.hellasbestiary.client.entity.PythonRenderer;
import com.skd.hellasbestiary.client.entity.ScyllaRenderer;
import com.skd.hellasbestiary.client.entity.CharybdisRenderer;
import com.skd.hellasbestiary.client.entity.GeryonRenderer;
import com.skd.hellasbestiary.client.entity.TalosRenderer;
import com.skd.hellasbestiary.client.entity.model.ArachneModel;
import com.skd.hellasbestiary.client.entity.model.BronzeBullModel;
import com.skd.hellasbestiary.client.entity.model.CerberusModel;
import com.skd.hellasbestiary.client.entity.model.GiantBoarModel;
import com.skd.hellasbestiary.client.entity.model.HydraBodyModel;
import com.skd.hellasbestiary.client.entity.model.HydraHeadModel;
import com.skd.hellasbestiary.client.entity.model.NemeanLionModel;
import com.skd.hellasbestiary.client.entity.model.PythonModel;
import com.skd.hellasbestiary.client.entity.model.ScyllaModel;
import com.skd.hellasbestiary.client.entity.model.CharybdisModel;
import com.skd.hellasbestiary.client.entity.model.GeryonModel;
import com.skd.hellasbestiary.client.entity.model.AraModel;
import com.skd.hellasbestiary.client.entity.model.AutomatonModel;
import com.skd.hellasbestiary.client.entity.model.BabySpiderModel;
import com.skd.hellasbestiary.client.entity.model.CerastesModel;
import com.skd.hellasbestiary.client.entity.model.CentaurModel;
import com.skd.hellasbestiary.client.entity.model.HalfHorseModel;
import com.skd.hellasbestiary.client.entity.model.CirceModel;
import com.skd.hellasbestiary.client.entity.model.CyclopsModel;
import com.skd.hellasbestiary.client.entity.model.CyprianModel;
import com.skd.hellasbestiary.client.entity.model.DrakainaModel;
import com.skd.hellasbestiary.client.entity.model.ElpisModel;
import com.skd.hellasbestiary.client.entity.model.EmpusaModel;
import com.skd.hellasbestiary.client.entity.model.FuryModel;
import com.skd.hellasbestiary.client.entity.model.GorgonModel;
import com.skd.hellasbestiary.client.entity.model.GiganteModel;
import com.skd.hellasbestiary.client.entity.model.HarpyModel;
import com.skd.hellasbestiary.client.entity.model.MakhaiModel;
import com.skd.hellasbestiary.client.entity.model.MinotaurModel;
import com.skd.hellasbestiary.client.entity.model.NymphModel;
import com.skd.hellasbestiary.client.entity.model.PalladiumModel;
import com.skd.hellasbestiary.client.entity.model.SatyrModel;
import com.skd.hellasbestiary.client.entity.model.ShadeModel;
import com.skd.hellasbestiary.client.entity.model.SirenModel;
import com.skd.hellasbestiary.client.entity.model.StymphalianModel;
import com.skd.hellasbestiary.client.entity.model.TritonModel;
import com.skd.hellasbestiary.client.entity.model.GoldenRamModel;
import com.skd.hellasbestiary.client.entity.model.OrthusModel;
import com.skd.hellasbestiary.client.entity.model.PegasusModel;
import com.skd.hellasbestiary.client.entity.model.UnicornModel;
import com.skd.hellasbestiary.client.entity.model.SpearModel;
import com.skd.hellasbestiary.client.entity.model.SpellModel;
import com.skd.hellasbestiary.enchantment.HBEnchantments;
import com.skd.hellasbestiary.item.WingedSandalsItem;
import com.skd.hellasbestiary.client.item.SpearItemRenderer;
import com.skd.hellasbestiary.client.particle.GorgonParticle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.TridentModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;

/**
 * Client-only events for Hellas Bestiary.
 *
 * <p>The olive and golden leaves textures are greyscale and rely on a fixed
 * tint, matching the original Greek Fantasy colour handlers.</p>
 */
@EventBusSubscriber(modid = com.skd.hellasbestiary.HellasBestiary.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class HBClientEvents {

    private static final int OLIVE_LEAVES_COLOR = 0xD8E3D0;
    private static final int GOLDEN_LEAVES_COLOR = 0x80F66B;

    private HBClientEvents() {
    }

    public static final class ForgeHandler {

        private static FakePigRenderer<LivingEntity> pigRenderer;

        private static final Field AUTO_JUMP_FIELD;

        static {
            Field field = null;
            try {
                field = LocalPlayer.class.getDeclaredField("autoJumpEnabled");
                field.setAccessible(true);
            } catch (final NoSuchFieldException e) {
                com.skd.hellasbestiary.HellasBestiary.LOGGER.warn("Could not access LocalPlayer.autoJumpEnabled", e);
            }
            AUTO_JUMP_FIELD = field;
        }

        private static void setAutoJump(final LocalPlayer player, final boolean value) {
            if (AUTO_JUMP_FIELD != null) {
                try {
                    AUTO_JUMP_FIELD.setBoolean(player, value);
                } catch (final IllegalAccessException e) {
                    com.skd.hellasbestiary.HellasBestiary.LOGGER.warn("Could not set LocalPlayer.autoJumpEnabled", e);
                }
            }
        }

        /**
         * Hides the third-person view of an entity wearing the Helm of Darkness
         * and renders entities under the Curse of Circe as a pig.
         */
        @SubscribeEvent(priority = EventPriority.HIGH)
        public static void onRenderLiving(final RenderLivingEvent.Pre<?, ?> event) {
            final LivingEntity entity = event.getEntity();
            if (HBConfig.CONFIG.helmHidesArmor() && entity.getItemBySlot(EquipmentSlot.HEAD).is(HBRegistry.ItemReg.HELM_OF_DARKNESS.get())) {
                event.setCanceled(true);
                return;
            }
            if (HBConfig.CONFIG.isCurseOfCirceEnabled()
                    && entity.hasEffect(HBRegistry.MobEffectReg.CURSE_OF_CIRCE)) {
                if (pigRenderer == null) {
                    final Minecraft mc = Minecraft.getInstance();
                    final net.minecraft.client.renderer.entity.EntityRendererProvider.Context context =
                            new net.minecraft.client.renderer.entity.EntityRendererProvider.Context(
                                    mc.getEntityRenderDispatcher(), mc.getItemRenderer(), mc.getBlockRenderer(),
                                    mc.gameRenderer.itemInHandRenderer, mc.getResourceManager(), mc.getEntityModels(), mc.font);
                    pigRenderer = new FakePigRenderer<>(context);
                }
                pigRenderer.render(entity, entity.getXRot(), event.getPartialTick(), event.getPoseStack(),
                        event.getMultiBufferSource(), pigRenderer.getPackedLightCoords(entity, event.getPartialTick()));
                event.setCanceled(true);
            }
        }

        /**
         * Hides the first-person held item view when wearing the Helm of Darkness
         * or under the Curse of Circe.
         */
        @SubscribeEvent(priority = EventPriority.HIGH)
        public static void onRenderHand(final RenderHandEvent event) {
            final Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) {
                return;
            }
            if (HBConfig.CONFIG.helmHidesArmor() && mc.player.getItemBySlot(EquipmentSlot.HEAD).is(HBRegistry.ItemReg.HELM_OF_DARKNESS.get())) {
                event.setCanceled(true);
                return;
            }
            if (HBConfig.CONFIG.isCurseOfCirceEnabled()
                    && mc.player.hasEffect(HBRegistry.MobEffectReg.CURSE_OF_CIRCE)) {
                event.setCanceled(true);
            }
        }

        /**
         * Disables auto-jump while wearing an item with Overstep.
         */
        @SubscribeEvent(priority = EventPriority.HIGH)
        public static void onPlayerTick(final PlayerTickEvent.Pre event) {
            final Minecraft mc = Minecraft.getInstance();
            if (!(mc.player instanceof LocalPlayer player)) {
                return;
            }
            if (!HBConfig.CONFIG.isOverstepEnabled()) {
                return;
            }
            final ItemStack feet = player.getItemBySlot(EquipmentSlot.FEET);
            final boolean hasOverstep = !feet.isEmpty()
                    && feet.isDamageableItem()
                    && feet.getMaxDamage() - feet.getDamageValue() > WingedSandalsItem.BROKEN
                    && HBEnchantments.getLevel(feet, HBEnchantments.OVERSTEP) > 0;
            if (hasOverstep && !player.isCrouching() && player.isAutoJumpEnabled()) {
                setAutoJump(player, false);
            } else {
                setAutoJump(player, mc.options.autoJump().get());
            }
        }
    }

    @SubscribeEvent
    public static void registerLayerDefinitions(final EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(SpearModel.SPEAR_MODEL_RESOURCE, TridentModel::createLayer);
        event.registerLayerDefinition(SpellModel.SPELL_MODEL_RESOURCE, SpellModel::createLayer);
        event.registerLayerDefinition(PalladiumModel.PALLADIUM_MODEL_RESOURCE, PalladiumModel::createBodyLayer);
        event.registerLayerDefinition(AraModel.ARA_MODEL_RESOURCE, AraModel::createBodyLayer);
        event.registerLayerDefinition(BabySpiderModel.BABY_SPIDER_MODEL_RESOURCE, BabySpiderModel::createBodyLayer);
        event.registerLayerDefinition(CirceModel.CIRCE_MODEL_RESOURCE, CirceModel::createBodyLayer);
        event.registerLayerDefinition(CyclopsModel.CYCLOPS_MODEL_RESOURCE, CyclopsModel::createBodyLayer);
        event.registerLayerDefinition(CentaurModel.CENTAUR_MODEL_RESOURCE, CentaurModel::createBodyLayer);
        event.registerLayerDefinition(HalfHorseModel.HALF_HORSE_MODEL_RESOURCE, HalfHorseModel::createBodyLayer);
        event.registerLayerDefinition(CyprianModel.CYPRIAN_MODEL_RESOURCE, CyprianModel::createBodyLayer);
        event.registerLayerDefinition(DrakainaModel.DRAKAINA_MODEL_RESOURCE, DrakainaModel::createBodyLayer);
        event.registerLayerDefinition(EmpusaModel.EMPUSA_MODEL_RESOURCE, EmpusaModel::createBodyLayer);
        event.registerLayerDefinition(FuryModel.FURY_MODEL_RESOURCE, FuryModel::createBodyLayer);
        event.registerLayerDefinition(HarpyModel.HARPY_MODEL_RESOURCE, HarpyModel::createBodyLayer);
        event.registerLayerDefinition(SirenModel.SIREN_MODEL_RESOURCE, SirenModel::createBodyLayer);
        event.registerLayerDefinition(StymphalianModel.STYMPHALIAN_MODEL_RESOURCE, StymphalianModel::createBodyLayer);
        event.registerLayerDefinition(NymphModel.NYMPH_LAYER_LOCATION, NymphModel::createBodyLayer);
        event.registerLayerDefinition(SatyrModel.SATYR_MODEL_RESOURCE, () -> SatyrModel.createBodyLayer(net.minecraft.client.model.geom.builders.CubeDeformation.NONE));
        event.registerLayerDefinition(SatyrModel.SATYR_INNER_ARMOR_MODEL_RESOURCE, () -> SatyrModel.createBodyLayer(new net.minecraft.client.model.geom.builders.CubeDeformation(0.25F)));
        event.registerLayerDefinition(TritonModel.TRITON_MODEL_RESOURCE, TritonModel::createBodyLayer);
        event.registerLayerDefinition(ElpisModel.ELPIS_MODEL_RESOURCE, ElpisModel::createBodyLayer);
        event.registerLayerDefinition(MakhaiModel.MAKHAI_MODEL_RESOURCE, MakhaiModel::createBodyLayer);
        event.registerLayerDefinition(GorgonModel.GORGON_MODEL_RESOURCE, GorgonModel::createBodyLayer);
        event.registerLayerDefinition(MinotaurModel.MINOTAUR_MODEL_RESOURCE, MinotaurModel::createBodyLayer);
        event.registerLayerDefinition(ShadeModel.SHADE_MODEL_RESOURCE, ShadeModel::createBodyLayer);
        event.registerLayerDefinition(CerastesModel.CERASTES_LAYER_LOCATION, CerastesModel::createBodyLayer);
        event.registerLayerDefinition(AutomatonModel.AUTOMATON_MODEL_RESOURCE, AutomatonModel::createBodyLayer);
        event.registerLayerDefinition(GoldenRamModel.RAM_MODEL_RESOURCE, GoldenRamModel::createBodyLayer);
        event.registerLayerDefinition(GoldenRamModel.WOOL_MODEL_RESOURCE, GoldenRamModel::createWoolLayer);
        event.registerLayerDefinition(PegasusModel.PEGASUS_MODEL_RESOURCE, PegasusModel::createBodyLayer);
        event.registerLayerDefinition(PegasusModel.PEGASUS_MARKINGS_MODEL_RESOURCE, PegasusModel::createBodyLayer);
        event.registerLayerDefinition(UnicornModel.UNICORN_MODEL_RESOURCE, UnicornModel::createBodyLayer);
        event.registerLayerDefinition(GiganteModel.GIGANTE_MODEL_RESOURCE, GiganteModel::createBodyLayer);
        event.registerLayerDefinition(OrthusModel.ORTHUS_MODEL_RESOURCE, OrthusModel::createBodyLayer);
        event.registerLayerDefinition(ArachneModel.ARACHNE_MODEL_RESOURCE, ArachneModel::createBodyLayer);
        event.registerLayerDefinition(CerberusModel.CERBERUS_MODEL_RESOURCE, CerberusModel::createBodyLayer);
        event.registerLayerDefinition(BronzeBullModel.BULL_MODEL_RESOURCE, BronzeBullModel::createBodyLayer);
        event.registerLayerDefinition(ScyllaModel.SCYLLA_MODEL_RESOURCE, ScyllaModel::createBodyLayer);
        event.registerLayerDefinition(CharybdisModel.CHARYBDIS_MODEL_RESOURCE, CharybdisModel::createBodyLayer);
        event.registerLayerDefinition(GeryonModel.GERYON_MODEL_RESOURCE, () -> GeryonModel.createBodyLayer(net.minecraft.client.model.geom.builders.CubeDeformation.NONE));
        event.registerLayerDefinition(GeryonModel.GERYON_ARMOR_MODEL_RESOURCE, () -> GeryonModel.createBodyLayer(new net.minecraft.client.model.geom.builders.CubeDeformation(0.25F)));
        event.registerLayerDefinition(PythonModel.PYTHON_MODEL_RESOURCE, PythonModel::createBodyLayer);
        event.registerLayerDefinition(NemeanLionModel.NEMEAN_LION_MODEL_RESOURCE, NemeanLionModel::createBodyLayer);
        event.registerLayerDefinition(HydraBodyModel.HYDRA_BODY_MODEL_RESOURCE, HydraBodyModel::createBodyLayer);
        event.registerLayerDefinition(HydraHeadModel.HYDRA_HEAD_MODEL_RESOURCE, HydraHeadModel::createBodyLayer);
        event.registerLayerDefinition(HellenicArmorModel.HELLENIC_ARMOR_MODEL_RESOURCE, HellenicArmorModel::createBodyLayer);
        event.registerLayerDefinition(WingedSandalsModel.WINGED_SANDALS_MODEL_RESOURCE, WingedSandalsModel::createBodyLayer);
        event.registerLayerDefinition(NemeanArmorModel.NEMEAN_ARMOR_MODEL_RESOURCE, NemeanArmorModel::createBodyLayer);
        event.registerLayerDefinition(CerberusHeadModel.CERBERUS_HEAD_MODEL_RESOURCE, CerberusHeadModel::createLayer);
        event.registerLayerDefinition(GiganteHeadModel.GIGANTE_HEAD_MODEL_RESOURCE, GiganteHeadModel::createLayer);
        event.registerLayerDefinition(OrthusHeadModel.ORTHUS_HEAD_MODEL_RESOURCE, OrthusHeadModel::createLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(final EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(HBRegistry.BlockEntityReg.VASE.get(), VaseBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(HBRegistry.BlockEntityReg.CERBERUS_HEAD.get(), CerberusHeadBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(HBRegistry.BlockEntityReg.GIGANTE_HEAD.get(), GiganteHeadBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(HBRegistry.BlockEntityReg.ORTHUS_HEAD.get(), OrthusHeadBlockEntityRenderer::new);

        event.registerEntityRenderer(HBRegistry.EntityReg.WHIRL.get(), WhirlRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.ARA.get(), AraRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.BABY_SPIDER.get(), BabySpiderRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.CIRCE.get(), CirceRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.CYCLOPS.get(), CyclopsRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.CENTAUR.get(), CentaurRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.CYPRIAN.get(), com.skd.hellasbestiary.client.entity.CyprianRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.DRAKAINA.get(), DrakainaRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.EMPUSA.get(), EmpusaRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.FURY.get(), FuryRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.HARPY.get(), HarpyRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.MAD_COW.get(), MadCowRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.SIREN.get(), SirenRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.STYMPHALIAN.get(), StymphalianRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.DRYAD.get(), DryadRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.ELPIS.get(), ElpisRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.LAMPAD.get(), LampadRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.MAKHAI.get(), MakhaiRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.NAIAD.get(), NaiadRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.SATYR.get(), SatyrRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.SPARTI.get(), SpartiRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.TRITON.get(), TritonRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.GORGON.get(), GorgonRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.MINOTAUR.get(), MinotaurRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.SHADE.get(), ShadeRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.CERASTES.get(), CerastesRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.AUTOMATON.get(), AutomatonRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.ARION.get(), ArionRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.PEGASUS.get(), PegasusRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.UNICORN.get(), UnicornRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.GOLDEN_RAM.get(), GoldenRamRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.GIGANTE.get(), GiganteRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.ORTHUS.get(), OrthusRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.CRETAN_MINOTAUR.get(), CretanMinotaurRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.ARACHNE.get(), ArachneRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.TALOS.get(), TalosRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.CERBERUS.get(), CerberusRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.BRONZE_BULL.get(), BronzeBullRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.SCYLLA.get(), ScyllaRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.CHARYBDIS.get(), CharybdisRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.GERYON.get(), GeryonRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.GIANT_BOAR.get(), GiantBoarRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.PYTHON.get(), PythonRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.NEMEAN_LION.get(), NemeanLionRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.HYDRA.get(), HydraRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.HYDRA_HEAD.get(), HydraHeadRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.BRONZE_FEATHER.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.CURSE.get(), SpellRenderer.CurseRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.CURSE_OF_CIRCE.get(), SpellRenderer.CurseOfCirceRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.DISCUS.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.DRAGON_TOOTH.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.DRAGON_TOOTH_HOOK.get(), DragonToothHookRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.GREEK_FIRE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.HEALING_SPELL.get(), SpellRenderer.HealingSpellRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.PALLADIUM.get(), PalladiumRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.POISON_SPIT.get(), SpellRenderer.PoisonSpitRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.SPEAR.get(), SpearRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.THROWING_AXE.get(), ThrownItemRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.WATER_SPELL.get(), SpellRenderer.WaterSpellRenderer::new);
        event.registerEntityRenderer(HBRegistry.EntityReg.WEB_BALL.get(), ThrownItemRenderer::new);
    }

    @SubscribeEvent
    public static void registerPlayerLayers(final EntityRenderersEvent.AddLayers event) {
        // add layer renders to default model
        if (event.getSkin(PlayerSkin.Model.WIDE) instanceof PlayerRenderer playerRenderer) {
            playerRenderer.addLayer(new NemeanLionHideLayer<>(playerRenderer,
                    new NemeanArmorModel<AbstractClientPlayer>(event.getEntityModels().bakeLayer(NemeanArmorModel.NEMEAN_ARMOR_MODEL_RESOURCE)),
                    new NemeanArmorModel<AbstractClientPlayer>(event.getEntityModels().bakeLayer(NemeanArmorModel.NEMEAN_ARMOR_MODEL_RESOURCE)),
                    Minecraft.getInstance().getModelManager()));
        }
        // add layer renders to slim model
        if (event.getSkin(PlayerSkin.Model.SLIM) instanceof PlayerRenderer playerRenderer) {
            playerRenderer.addLayer(new NemeanLionHideLayer<>(playerRenderer,
                    new NemeanArmorModel<AbstractClientPlayer>(event.getEntityModels().bakeLayer(NemeanArmorModel.NEMEAN_ARMOR_MODEL_RESOURCE)),
                    new NemeanArmorModel<AbstractClientPlayer>(event.getEntityModels().bakeLayer(NemeanArmorModel.NEMEAN_ARMOR_MODEL_RESOURCE)),
                    Minecraft.getInstance().getModelManager()));
        }
    }

    @SubscribeEvent
    public static void registerClientExtensions(final RegisterClientExtensionsEvent event) {
        event.registerItem(hellenicArmorExtensions(), HBRegistry.ItemReg.HELLENIC_HELMET.get());
        event.registerItem(hellenicArmorExtensions(), HBRegistry.ItemReg.HELLENIC_CHESTPLATE.get());
        event.registerItem(hellenicArmorExtensions(), HBRegistry.ItemReg.HELLENIC_LEGGINGS.get());
        event.registerItem(hellenicArmorExtensions(), HBRegistry.ItemReg.HELLENIC_BOOTS.get());
        event.registerItem(new IClientItemExtensions() {
            private NemeanArmorModel<LivingEntity> model;

            @Nullable
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entityLiving, ItemStack itemStack, EquipmentSlot armorSlot, HumanoidModel<?> _default) {
                if (null == model) {
                    model = new NemeanArmorModel<LivingEntity>(
                            Minecraft.getInstance().getEntityModels().bakeLayer(NemeanArmorModel.NEMEAN_ARMOR_MODEL_RESOURCE));
                }
                model.copyRotations(_default);
                return model;
            }
        }, HBRegistry.ItemReg.NEMEAN_LION_HIDE.get());
        event.registerItem(new IClientItemExtensions() {
            private WingedSandalsModel model;

            @Nullable
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entityLiving, ItemStack itemStack, EquipmentSlot armorSlot, HumanoidModel<?> _default) {
                if (null == model) {
                    model = new WingedSandalsModel(
                            Minecraft.getInstance().getEntityModels().bakeLayer(WingedSandalsModel.WINGED_SANDALS_MODEL_RESOURCE));
                }
                model.setupWingsAnim(entityLiving);
                return model;
            }
        }, HBRegistry.ItemReg.WINGED_SANDALS.get());
        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return HeadItemRenderers.getCerberusHead();
            }
        }, HBRegistry.ItemReg.CERBERUS_HEAD.get());
        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return HeadItemRenderers.getGiganteHead();
            }
        }, HBRegistry.ItemReg.GIGANTE_HEAD.get());
        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return HeadItemRenderers.getOrthusHead();
            }
        }, HBRegistry.ItemReg.ORTHUS_HEAD.get());
        event.registerItem(new IClientItemExtensions() {
            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                return SpearItemRenderer.getInstance();
            }
        }, HBRegistry.ItemReg.BIDENT.get(), HBRegistry.ItemReg.WOODEN_SPEAR.get(), HBRegistry.ItemReg.FLINT_SPEAR.get(), HBRegistry.ItemReg.STONE_SPEAR.get(),
                HBRegistry.ItemReg.GOLDEN_SPEAR.get(), HBRegistry.ItemReg.IRON_SPEAR.get(), HBRegistry.ItemReg.DIAMOND_SPEAR.get(), HBRegistry.ItemReg.NETHERITE_SPEAR.get());
    }

    private static IClientItemExtensions hellenicArmorExtensions() {
        return new IClientItemExtensions() {
            private HellenicArmorModel<LivingEntity> model;

            @Nullable
            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entityLiving, ItemStack itemStack, EquipmentSlot armorSlot, HumanoidModel<?> _default) {
                // lazy-load model
                if (null == model) {
                    model = new HellenicArmorModel<LivingEntity>(
                            Minecraft.getInstance().getEntityModels().bakeLayer(HellenicArmorModel.HELLENIC_ARMOR_MODEL_RESOURCE));
                }
                // use custom model for head
                if (armorSlot == EquipmentSlot.HEAD) {
                    return model;
                }
                // use default model for other slots
                return _default;
            }
        };
    }

    @SubscribeEvent
    public static void registerParticleProviders(final RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(HBRegistry.ParticleReg.GORGON.get(), spriteSet -> (type, level, x, y, z, xSpeed, ySpeed, zSpeed) -> new GorgonParticle(level, x, y, z, xSpeed, ySpeed, zSpeed));
    }

    @SubscribeEvent
    public static void registerBlockColors(final net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Block event) {
        final net.minecraft.client.color.block.BlockColor olive = (state, level, pos, tintIndex) -> OLIVE_LEAVES_COLOR;
        final net.minecraft.client.color.block.BlockColor golden = (state, level, pos, tintIndex) -> GOLDEN_LEAVES_COLOR;
        event.register(olive, HBRegistry.BlockReg.OLIVE_LEAVES.get());
        event.register(golden, HBRegistry.BlockReg.GOLDEN_LEAVES.get());
    }

    @SubscribeEvent
    public static void registerItemColors(final net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item event) {
        final net.minecraft.client.color.item.ItemColor olive = (stack, tintIndex) -> OLIVE_LEAVES_COLOR;
        final net.minecraft.client.color.item.ItemColor golden = (stack, tintIndex) -> GOLDEN_LEAVES_COLOR;
        event.register(olive, HBRegistry.BlockReg.OLIVE_LEAVES.get().asItem());
        event.register(golden, HBRegistry.BlockReg.GOLDEN_LEAVES.get().asItem());
    }

    @SubscribeEvent
    public static void registerItemProperties(final net.neoforged.fml.event.lifecycle.FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            final net.minecraft.resources.ResourceLocation pull = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "pull");
            final net.minecraft.resources.ResourceLocation pulling = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "pulling");
            final net.minecraft.resources.ResourceLocation using = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "using");
            final net.minecraft.resources.ResourceLocation cast = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "cast");

            registerBowProperties(HBRegistry.ItemReg.AVERNAL_BOW.get(), pull, pulling);
            registerBowProperties(HBRegistry.ItemReg.APOLLO_BOW.get(), pull, pulling);
            registerBowProperties(HBRegistry.ItemReg.ARTEMIS_BOW.get(), pull, pulling);

            registerUsingProperties(HBRegistry.ItemReg.BRONZE_FEATHER.get(), "using");
            registerUsingProperties(HBRegistry.ItemReg.THROWING_AXE.get(), "using");
            registerUsingProperties(HBRegistry.ItemReg.OLIVE_SALVE.get(), "using");

            // register instruments
            registerUsingProperties(HBRegistry.ItemReg.PANFLUTE.get(), "playing");
            registerUsingProperties(HBRegistry.ItemReg.WOODEN_LYRE.get(), "playing");
            registerUsingProperties(HBRegistry.ItemReg.GOLDEN_LYRE.get(), "playing");

            registerSpearProperties(HBRegistry.ItemReg.BIDENT.get());
            registerSpearProperties(HBRegistry.ItemReg.WOODEN_SPEAR.get());
            registerSpearProperties(HBRegistry.ItemReg.FLINT_SPEAR.get());
            registerSpearProperties(HBRegistry.ItemReg.STONE_SPEAR.get());
            registerSpearProperties(HBRegistry.ItemReg.GOLDEN_SPEAR.get());
            registerSpearProperties(HBRegistry.ItemReg.IRON_SPEAR.get());
            registerSpearProperties(HBRegistry.ItemReg.DIAMOND_SPEAR.get());
            registerSpearProperties(HBRegistry.ItemReg.NETHERITE_SPEAR.get());

            net.minecraft.client.renderer.item.ItemProperties.register(HBRegistry.ItemReg.DRAGON_TOOTH_ROD.get(), cast,
                    (stack, level, entity, seed) -> {
                        if (entity == null || !(entity instanceof net.minecraft.world.entity.player.Player player)) {
                            return 0.0F;
                        }
                        final var mc = Minecraft.getInstance();
                        if (mc.level == null) {
                            return 0.0F;
                        }
                        return mc.level.getEntitiesOfClass(com.skd.hellasbestiary.entity.misc.DragonToothHook.class,
                                player.getBoundingBox().inflate(128.0D),
                                h -> h.getPlayerOwner() == player && h.isAlive()).isEmpty() ? 0.0F : 1.0F;
                    });
        });
    }

    private static void registerUsingProperties(final net.minecraft.world.item.Item item, final String propertyName) {
        net.minecraft.client.renderer.item.ItemProperties.register(item,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", propertyName),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
    }

    private static void registerSpearProperties(final net.minecraft.world.item.Item spear) {
        net.minecraft.client.renderer.item.ItemProperties.register(spear,
                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("minecraft", "throwing"),
                (stack, level, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
    }

    private static void registerBowProperties(final net.minecraft.world.item.Item item,
                                              final net.minecraft.resources.ResourceLocation pull,
                                              final net.minecraft.resources.ResourceLocation pulling) {
        net.minecraft.client.renderer.item.ItemProperties.register(item, pull, (stack, level, entity, seed) -> {
            if (entity == null || entity.getUseItem() != stack) {
                return 0.0F;
            }
            return (float) (stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / 20.0F;
        });
        net.minecraft.client.renderer.item.ItemProperties.register(item, pulling, (stack, level, entity, seed) ->
                entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F);
    }
}
