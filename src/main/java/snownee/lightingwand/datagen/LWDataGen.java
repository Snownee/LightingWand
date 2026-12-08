package snownee.lightingwand.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import snownee.kiwi.datagen.KiwiLanguageProvider;

public class LWDataGen implements DataGeneratorEntrypoint {
	@Override
	public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
		FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();
		pack.addProvider(LWItemTags::new);
		pack.addProvider(LWBlockTags::new);
		pack.addProvider(LWRecipes::new);
		pack.addProvider(KiwiLanguageProvider::new);
	}
}
