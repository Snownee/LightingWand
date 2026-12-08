package snownee.lightingwand.util;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.world.entity.player.Player;
import snownee.kiwi.Kiwi;
import snownee.kiwi.loader.ClientPlatform;
import snownee.lightingwand.CoreModule;
import snownee.lightingwand.compat.ShimmerCompat;

public class ClientProxy implements ClientModInitializer {
	public static boolean hasItem() {
		Player player = Minecraft.getInstance().player;
		if (player == null) {
			return false;
		}
		return player.isHolding(CoreModule.WAND.get());
//		if (CommonRegistry.psiCompat) {
//			if (main instanceof ICAD || off instanceof ICAD) {
//				return true;
//			}
//		}
	}

	@Override
	public void onInitializeClient() {
		// The client entity renderer registry is frozen at the end of Minecraft's constructor, so the
		// renderer has to be registered from the client entrypoint instead of the Kiwi module init.
		// Client entrypoints are not ordered against each other, so make sure Kiwi has registered the
		// game objects first (it is idempotent).
		Kiwi.onInitialize();
		ClientPlatform.registerEntityRenderer(CoreModule.PROJECTILE.get(), NoopRenderer::new);
		if (CommonProxy.shimmerCompat) {
			ShimmerCompat.init();
		}
	}
}
