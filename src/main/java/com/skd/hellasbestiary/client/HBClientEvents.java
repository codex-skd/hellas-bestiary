package com.skd.hellasbestiary.client;

import com.google.common.reflect.TypeToken;
import com.skd.hellasbestiary.HBConfig;
import com.skd.hellasbestiary.HBRegistry;
import com.skd.hellasbestiary.HellasBestiary;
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
import com.skd.hellasbestiary.client.entity.AraRenderer;
import com.skd.hellasbestiary.client.entity.ArachneRenderer;
import com.skd.hellasbestiary.client.entity.ArionRenderer;
import com.skd.hellasbestiary.client.entity.AutomatonRenderer;
import com.skd.hellasbestiary.client.entity.BabySpiderRenderer;
import com.skd.hellasbestiary.client.entity.BronzeBullRenderer;
import com.skd.hellasbestiary.client.entity.CentaurRenderer;
import com.skd.hellasbestiary.client.entity.CerastesRenderer;
import com.skd.hellasbestiary.client.entity.CerberusRenderer;
import com.skd.hellasbestiary.client.entity.CharybdisRenderer;
import com.skd.hellasbestiary.client.entity.CirceRenderer;
import com.skd.hellasbestiary.client.entity.CretanMinotaurRenderer;
import com.skd.hellasbestiary.client.entity.CyclopsRenderer;
import com.skd.hellasbestiary.client.entity.DragonToothHookRenderer;
import com.skd.hellasbestiary.client.entity.DrakainaRenderer;
import com.skd.hellasbestiary.client.entity.DryadRenderer;
import com.skd.hellasbestiary.client.entity.ElpisRenderer;
import com.skd.hellasbestiary.client.entity.EmpusaRenderer;
import com.skd.hellasbestiary.client.entity.FakePigRenderer;
import com.skd.hellasbestiary.client.entity.FuryRenderer;
import com.skd.hellasbestiary.client.entity.GeryonRenderer;
import com.skd.hellasbestiary.client.entity.GiantBoarRenderer;
import com.skd.hellasbestiary.client.entity.GiganteRenderer;
import com.skd.hellasbestiary.client.entity.GoldenRamRenderer;
import com.skd.hellasbestiary.client.entity.GorgonRenderer;
import com.skd.hellasbestiary.client.entity.HarpyRenderer;
import com.skd.hellasbestiary.client.entity.HydraHeadRenderer;
import com.skd.hellasbestiary.client.entity.HydraRenderer;
import com.skd.hellasbestiary.client.entity.LampadRenderer;
import com.skd.hellasbestiary.client.entity.MadCowRenderer;
import com.skd.hellasbestiary.client.entity.MakhaiRenderer;
import com.skd.hellasbestiary.client.entity.MinotaurRenderer;
import com.skd.hellasbestiary.client.entity.NaiadRenderer;
import com.skd.hellasbestiary.client.entity.NemeanLionRenderer;
import com.skd.hellasbestiary.client.entity.OrthusRenderer;
import com.skd.hellasbestiary.client.entity.PalladiumRenderer;
import com.skd.hellasbestiary.client.entity.PegasusRenderer;
import com.skd.hellasbestiary.client.entity.PythonRenderer;
import com.skd.hellasbestiary.client.entity.SatyrRenderer;
import com.skd.hellasbestiary.client.entity.ScyllaRenderer;
import com.skd.hellasbestiary.client.entity.ShadeRenderer;
import com.skd.hellasbestiary.client.entity.SirenRenderer;
import com.skd.hellasbestiary.client.entity.SpartiRenderer;
import com.skd.hellasbestiary.client.entity.SpearRenderer;
import com.skd.hellasbestiary.client.entity.SpellRenderer;
import com.skd.hellasbestiary.client.entity.StymphalianRenderer;
import com.skd.hellasbestiary.client.entity.TalosRenderer;
import com.skd.hellasbestiary.client.entity.TritonRenderer;
import com.skd.hellasbestiary.client.entity.UnicornRenderer;
import com.skd.hellasbestiary.client.entity.WhirlRenderer;
import com.skd.hellasbestiary.client.entity.layer.NemeanLionHideLayer;
import com.skd.hellasbestiary.client.entity.model.AraModel;
import com.skd.hellasbestiary.client.entity.model.ArachneModel;
import com.skd.hellasbestiary.client.entity.model.AutomatonModel;
import com.skd.hellasbestiary.client.entity.model.BabySpiderModel;
import com.skd.hellasbestiary.client.entity.model.BronzeBullModel;
import com.skd.hellasbestiary.client.entity.model.CentaurModel;
import com.skd.hellasbestiary.client.entity.model.CerastesModel;
import com.skd.hellasbestiary.client.entity.model.CerberusModel;
import com.skd.hellasbestiary.client.entity.model.CharybdisModel;
import com.skd.hellasbestiary.client.entity.model.CirceModel;
import com.skd.hellasbestiary.client.entity.model.CyclopsModel;
import com.skd.hellasbestiary.client.entity.model.CyprianModel;
import com.skd.hellasbestiary.client.entity.model.DrakainaModel;
import com.skd.hellasbestiary.client.entity.model.ElpisModel;
import com.skd.hellasbestiary.client.entity.model.EmpusaModel;
import com.skd.hellasbestiary.client.entity.model.FuryModel;
import com.skd.hellasbestiary.client.entity.model.GeryonModel;
import com.skd.hellasbestiary.client.entity.model.GiganteModel;
import com.skd.hellasbestiary.client.entity.model.GoldenRamModel;
import com.skd.hellasbestiary.client.entity.model.GorgonModel;
import com.skd.hellasbestiary.client.entity.model.HalfHorseModel;
import com.skd.hellasbestiary.client.entity.model.HarpyModel;
import com.skd.hellasbestiary.client.entity.model.HydraBodyModel;
import com.skd.hellasbestiary.client.entity.model.HydraHeadModel;
import com.skd.hellasbestiary.client.entity.model.MakhaiModel;
import com.skd.hellasbestiary.client.entity.model.MinotaurModel;
import com.skd.hellasbestiary.client.entity.model.NemeanLionModel;
import com.skd.hellasbestiary.client.entity.model.NymphModel;
import com.skd.hellasbestiary.client.entity.model.OrthusModel;
import com.skd.hellasbestiary.client.entity.model.PalladiumModel;
import com.skd.hellasbestiary.client.entity.model.PegasusModel;
import com.skd.hellasbestiary.client.entity.model.PythonModel;
import com.skd.hellasbestiary.client.entity.model.SatyrModel;
import com.skd.hellasbestiary.client.entity.model.ScyllaModel;
import com.skd.hellasbestiary.client.entity.model.ShadeModel;
import com.skd.hellasbestiary.client.entity.model.SirenModel;
import com.skd.hellasbestiary.client.entity.model.SpearModel;
import com.skd.hellasbestiary.client.entity.model.SpellModel;
import com.skd.hellasbestiary.client.entity.model.StymphalianModel;
import com.skd.hellasbestiary.client.entity.model.TritonModel;
import com.skd.hellasbestiary.client.entity.model.UnicornModel;
import com.skd.hellasbestiary.client.item.DragonToothRodCast;
import com.skd.hellasbestiary.client.item.SpearSpecialRenderer;
import com.skd.hellasbestiary.client.particle.GorgonParticle;
import com.skd.hellasbestiary.client.particle.GorgonParticleGroup;
import com.skd.hellasbestiary.enchantment.HBEnchantments;
import com.skd.hellasbestiary.item.HellenicArmorItem;
import com.skd.hellasbestiary.item.HelmOfDarknessItem;
import com.skd.hellasbestiary.item.NemeanLionHideItem;
import com.skd.hellasbestiary.item.WingedSandalsItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.model.object.projectile.TridentModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterConditionalItemModelPropertyEvent;
import net.neoforged.neoforge.client.event.RegisterParticleGroupsEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Client-only events for Hellas Bestiary.
 *
 * <p>The olive and golden leaves textures are greyscale and rely on a fixed
 * tint, matching the original Greek Fantasy colour handlers.</p>
 */
@EventBusSubscriber(modid = HellasBestiary.MOD_ID, value = Dist.CLIENT)
public final class HBClientEvents {

    private static final int OLIVE_LEAVES_COLOR = 0xFFD8E3D0;
    private static final int GOLDEN_LEAVES_COLOR = 0xFF80F66B;

    private HBClientEvents() {
    }

    public static final class ForgeHandler {

        private static FakePigRenderer pigRenderer;

        private static final Field AUTO_JUMP_FIELD;

        static {
            Field field = null;
            try {
                field = LocalPlayer.class.getDeclaredField("autoJumpEnabled");
                field.setAccessible(true);
            } catch (final NoSuchFieldException e) {
                HellasBestiary.LOGGER.warn("Could not access LocalPlayer.autoJumpEnabled", e);
            }
            AUTO_JUMP_FIELD = field;
        }

        private static void setAutoJump(final LocalPlayer player, final boolean value) {
            if (AUTO_JUMP_FIELD != null) {
                try {
                    AUTO_JUMP_FIELD.setBoolean(player, value);
                } catch (final IllegalAccessException e) {
                    HellasBestiary.LOGGER.warn("Could not set LocalPlayer.autoJumpEnabled", e);
                }
            }
        }

        /**
         * Hides the third-person view of an entity wearing the Helm of Darkness
         * and renders entities under the Curse of Circe as a pig.
         */
        @SubscribeEvent(priority = EventPriority.HIGH)
        public static void onRenderLiving(final RenderLivingEvent.Pre<?, ?, ?> event) {
            final LivingEntityRenderState state = event.getRenderState();
            if (state.getRenderDataOrDefault(HBRenderData.IS_HIDDEN, false)) {
                event.setCanceled(true);
                return;
            }
            // the pig fires this event too
            if (pigRenderer != null && (Object) event.getRenderer() != pigRenderer && state.getRenderDataOrDefault(HBRenderData.IS_PIG, false)) {
                pigRenderer.submit(state, event.getPoseStack(), event.getSubmitNodeCollector(), Minecraft.getInstance().gameRenderer.getGameRenderState().levelRenderState.cameraRenderState);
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
        for (final PlayerModelType skin : event.getSkins()) {
            final AvatarRenderer<AbstractClientPlayer> playerRenderer = event.getPlayerRenderer(skin);
            if (playerRenderer != null) {
                playerRenderer.addLayer(new NemeanLionHideLayer<>(playerRenderer, event.getEntityModels()));
            }
        }
        ForgeHandler.pigRenderer = new FakePigRenderer(event.getContext());
    }

    /**
     * Adds to the render state what is needed later from the entity, see {@link HBRenderData}.
     */
    @SubscribeEvent
    public static void registerRenderStateModifiers(final RegisterRenderStateModifiersEvent event) {
        event.registerEntityModifier(new TypeToken<LivingEntityRenderer<LivingEntity, LivingEntityRenderState, ?>>() {
        }, (final LivingEntity entity, final LivingEntityRenderState state) -> {
            if (HBConfig.CONFIG.helmHidesArmor() && entity.getItemBySlot(EquipmentSlot.HEAD).is(HBRegistry.ItemReg.HELM_OF_DARKNESS.get())) {
                state.setRenderData(HBRenderData.IS_HIDDEN, true);
            }
            if (HBConfig.CONFIG.isCurseOfCirceEnabled() && entity.hasEffect(HBRegistry.MobEffectReg.CURSE_OF_CIRCE)) {
                state.setRenderData(HBRenderData.IS_PIG, true);
            }
            if (entity.getItemBySlot(EquipmentSlot.FEET).is(HBRegistry.ItemReg.WINGED_SANDALS.get())) {
                state.setRenderData(HBRenderData.WEARER, new HBRenderData.Wearer(entity.getId(), entity.onGround()));
            }
        });
    }

    @SubscribeEvent
    public static void registerClientExtensions(final RegisterClientExtensionsEvent event) {
        final IClientItemExtensions hellenic = new ArmorExtensions(
                stack -> HellenicArmorItem.getArmorTexture(stack.get(DataComponents.EQUIPPABLE).slot()),
                models -> new HellenicArmorModel(models.bakeLayer(HellenicArmorModel.HELLENIC_ARMOR_MODEL_RESOURCE)),
                // the other slots use the default model
                stack -> stack.get(DataComponents.EQUIPPABLE).slot() == EquipmentSlot.HEAD);
        event.registerItem(hellenic, HBRegistry.ItemReg.HELLENIC_HELMET.get(), HBRegistry.ItemReg.HELLENIC_CHESTPLATE.get(),
                HBRegistry.ItemReg.HELLENIC_LEGGINGS.get(), HBRegistry.ItemReg.HELLENIC_BOOTS.get());
        event.registerItem(new ArmorExtensions(stack -> HelmOfDarknessItem.getArmorTexture(), models -> null, stack -> false),
                HBRegistry.ItemReg.HELM_OF_DARKNESS.get());
        event.registerItem(new ArmorExtensions(stack -> NemeanLionHideItem.getArmorTexture(),
                models -> new NemeanArmorModel(models.bakeLayer(NemeanArmorModel.NEMEAN_ARMOR_MODEL_RESOURCE), true), stack -> true),
                HBRegistry.ItemReg.NEMEAN_LION_HIDE.get());
        event.registerItem(new ArmorExtensions(stack -> WingedSandalsItem.getArmorTexture(),
                models -> new WingedSandalsModel(models.bakeLayer(WingedSandalsModel.WINGED_SANDALS_MODEL_RESOURCE)), stack -> true),
                HBRegistry.ItemReg.WINGED_SANDALS.get());
    }

    /**
     * Texture and model of a worn piece of armor.
     */
    private static final class ArmorExtensions implements IClientItemExtensions {
        private final Function<ItemStack, Identifier> texture;
        private final Function<EntityModelSet, Model<?>> modelFactory;
        private final Predicate<ItemStack> hasModel;
        @Nullable
        private Model<?> model;

        private ArmorExtensions(final Function<ItemStack, Identifier> texture, final Function<EntityModelSet, Model<?>> modelFactory, final Predicate<ItemStack> hasModel) {
            this.texture = texture;
            this.modelFactory = modelFactory;
            this.hasModel = hasModel;
        }

        // overrides this method instead of getHumanoidArmorModel, that one copies which parts are visible from the default model
        @Override
        public Model getGenericArmorModel(final ItemStack itemStack, final EquipmentClientInfo.LayerType layerType, final Model original) {
            if (layerType == EquipmentClientInfo.LayerType.HUMANOID_BABY || !this.hasModel.test(itemStack)) {
                return original;
            }
            // lazy-load model
            if (null == this.model) {
                this.model = this.modelFactory.apply(Minecraft.getInstance().getEntityModels());
            }
            return this.model;
        }

        @Override
        public Identifier getArmorTexture(final ItemStack stack, final EquipmentClientInfo.LayerType type, final EquipmentClientInfo.Layer layer, final Identifier _default) {
            return this.texture.apply(stack);
        }
    }

    /**
     * The heads of the bosses in the inventory. The codec is used by the item models.
     */
    @SubscribeEvent
    public static void registerSpecialModelRenderers(final RegisterSpecialModelRendererEvent event) {
        event.register(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "head"), HeadItemRenderers.Unbaked.MAP_CODEC);
        event.register(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "spear"), SpearSpecialRenderer.Unbaked.MAP_CODEC);
    }

    @SubscribeEvent
    public static void registerItemModelProperties(final RegisterConditionalItemModelPropertyEvent event) {
        event.register(Identifier.fromNamespaceAndPath(HellasBestiary.MOD_ID, "dragon_tooth_rod/cast"), DragonToothRodCast.MAP_CODEC);
    }

    @SubscribeEvent
    public static void registerParticleProviders(final RegisterParticleProvidersEvent event) {
        event.registerSpecial(HBRegistry.ParticleReg.GORGON.get(), new GorgonParticle.Provider());
    }

    @SubscribeEvent
    public static void registerParticleGroups(final RegisterParticleGroupsEvent event) {
        event.register(GorgonParticle.RENDER_TYPE, GorgonParticleGroup::new);
    }

    /**
     * The items of the leaves have their tint in the item model.
     */
    @SubscribeEvent
    public static void registerBlockColors(final RegisterColorHandlersEvent.BlockTintSources event) {
        event.register(List.of(BlockTintSources.constant(OLIVE_LEAVES_COLOR)), HBRegistry.BlockReg.OLIVE_LEAVES.get());
        event.register(List.of(BlockTintSources.constant(GOLDEN_LEAVES_COLOR)), HBRegistry.BlockReg.GOLDEN_LEAVES.get());
    }
}
