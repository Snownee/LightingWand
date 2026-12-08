package snownee.lightingwand.datagen;

import java.util.concurrent.CompletableFuture;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import snownee.kiwi.datagen.KiwiBlockTagsProvider;
import snownee.lightingwand.CoreModule;

public class LWBlockTags extends KiwiBlockTagsProvider {

	public LWBlockTags(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
		super(output, registryLookupFuture);
	}

	@Override
	protected void addTags(HolderLookup.Provider registries) {
		// REPLACEABLE is added by KiwiBlockTagsProvider#addGenericTags for every block that can be replaced
		builder(BlockTags.WASHED_AWAY_BY_FLUIDS).add(key(CoreModule.LIGHT.get()), key(CoreModule.COLORED_LIGHT.get()));
		builder(BlockTags.DRAGON_TRANSPARENT).add(key(CoreModule.LIGHT.get()), key(CoreModule.COLORED_LIGHT.get()));
		builder(BlockTags.WITHER_IMMUNE).add(key(CoreModule.LIGHT.get()), key(CoreModule.COLORED_LIGHT.get()));
	}

	private static ResourceKey<Block> key(Block block) {
		return BuiltInRegistries.BLOCK.getResourceKey(block).orElseThrow();
	}
}
