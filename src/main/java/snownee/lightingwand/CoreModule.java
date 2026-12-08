package snownee.lightingwand;

import com.mojang.serialization.MapCodec;

import java.util.List;

import it.unimi.dsi.fastutil.objects.ReferenceSortedSets;
import net.minecraft.core.cauldron.CauldronInteractions;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.predicates.DataComponentPredicate;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.display.SlotDisplay;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockState;
import snownee.kiwi.AbstractModule;
import snownee.kiwi.BlockObject;
import snownee.kiwi.Categories;
import snownee.kiwi.ItemObject;
import snownee.kiwi.KiwiGO;
import snownee.kiwi.KiwiModule;
import snownee.kiwi.KiwiModule.Category;
import snownee.kiwi.KiwiModule.Name;
import snownee.kiwi.KiwiModule.NoItem;
import snownee.kiwi.loader.event.InitEvent;
import snownee.lightingwand.util.CommonProxy;

@KiwiModule
public class CoreModule extends AbstractModule {

	@NoItem
	public static final BlockObject<Block> LIGHT = block($ -> new LightBlock($.replaceable()
			.noCollision()
			.noLootTable()
			.instabreak()
			.noTerrainParticles()
			.lightLevel(state -> state.getValue(LightBlock.LIGHT))
			.sound(BlockSoundSets.FROGLIGHT)));
	@NoItem
	public static final BlockObject<Block> COLORED_LIGHT = block(
			$ -> new ColoredLightBlock(CommonProxy.shimmerCompat ?
					$.lightLevel(_ -> 0) :
					$), LIGHT);
	public static final KiwiGO<DataComponentType<WandItemData>> WAND_ITEM_DATA = go(
			() -> DataComponentType.<WandItemData>builder()
					.persistent(WandItemData.CODEC)
					.networkSynchronized(WandItemData.STREAM_CODEC)
					.build(), Registries.DATA_COMPONENT_TYPE);
	public static final ResourceKey<List<DispenseBehavior>> WAND_DISPENSE = ResourceKey.create(
			Registries.DISPENSE_BEHAVIOR,
			LW.id("wand"));
	public static final KiwiGO<MapCodec<LightDispenseBehavior>> LIGHT_DISPENSE = go(
			() -> LightDispenseBehavior.MAP_CODEC,
			Registries.DISPENSE_BEHAVIOR_TYPE);
	@Category(Categories.TOOLS_AND_UTILITIES)
	public static final ItemObject<WandItem> WAND = item($ -> new WandItem($.durability(CommonConfig.wandDurability)
			.component(WAND_ITEM_DATA.getOrCreate(), WandItemData.DEFAULT)
			.dispensed(WAND_DISPENSE)
			.component(
					DataComponents.TOOLTIP_DISPLAY,
					new TooltipDisplay(true, false, ReferenceSortedSets.singleton(DataComponents.DYED_COLOR)))));
	public static final KiwiGO<RecipeSerializer<RepairRecipe>> REPAIR = go(() -> new RecipeSerializer<>(
			RepairRecipe.CODEC,
			RepairRecipe.STREAM_CODEC));
	@Name("light")
	public static final KiwiGO<EntityType<LightEntity>> PROJECTILE = entity(key -> EntityType.Builder
			.of(LightEntity::new, MobCategory.MISC)
			.sized(0.25F, 0.25F)
			.fireImmune()
			.noLootTable()
			.clientTrackingRange(4)
			.updateInterval(10)
			.build(key));
	@Name("light")
	public static final KiwiGO<BlockEntityType<ColoredLightBlockEntity>> LIGHT_TILE = blockEntity(
			ColoredLightBlockEntity::new,
			COLORED_LIGHT);
	@Name("wand.throw")
	public static final KiwiGO<SoundEvent> WAND_THROW = go(
			() -> SoundEvent.createVariableRangeEvent(LW.id("wand.throw")),
			Registries.SOUND_EVENT);
	@Name("light_value")
	public static final KiwiGO<DataComponentPredicate.Type<LightValuePredicate>> LIGHT_VALUE_PREDICATE = go(() -> new DataComponentPredicate.ConcreteType<>(
			LightValuePredicate.CODEC));
	public static final KiwiGO<SlotDisplay.Type<WithDamageSlotDisplay>> WITH_DAMAGE = go(() -> new SlotDisplay.Type<>(
			WithDamageSlotDisplay.MAP_CODEC,
			WithDamageSlotDisplay.STREAM_CODEC));

	@SuppressWarnings("BooleanMethodIsAlwaysInverted")
	public static boolean isLightBlock(BlockState state) {
		return LIGHT.is(state) || COLORED_LIGHT.is(state);
	}

	@Override
	protected void init(InitEvent event) {
		event.enqueueWork(() -> {
			CauldronInteractions.WATER.put(
					WAND.get(), (blockState, level, blockPos, player, interactionHand, itemStack) -> {
						if (!itemStack.has(DataComponents.DYED_COLOR)) {
							return InteractionResult.TRY_WITH_EMPTY_HAND;
						} else {
							if (!level.isClientSide()) {
								itemStack.remove(DataComponents.DYED_COLOR);
								itemStack.update(
										WAND_ITEM_DATA.get(),
										WandItemData.DEFAULT,
										$ -> new WandItemData($.light(), WandItemData.DEFAULT.alpha()));
								player.awardStat(Stats.CLEAN_ARMOR);
								LayeredCauldronBlock.lowerFillLevel(blockState, level, blockPos);
							}

							return InteractionResult.SUCCESS_SERVER;
						}
					});
			CommonProxy.postRegister();
		});
	}
}
