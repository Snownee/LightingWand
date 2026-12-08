package snownee.lightingwand;

import com.mojang.serialization.MapCodec;

import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;

public final class LightDispenseBehavior implements DispenseBehavior {
	public static final LightDispenseBehavior INSTANCE = new LightDispenseBehavior();
	public static final MapCodec<LightDispenseBehavior> MAP_CODEC = MapCodec.unit(INSTANCE);

	private LightDispenseBehavior() {
	}

	@Override
	public DispenseResult execute(BlockSource source, ItemStack dispensed) {
		if (!CommonConfig.shootProjectile || !WandItem.isUsable(dispensed)) {
			return DispenseResult.stoppingFailure();
		}
		ServerLevel level = source.level();
		Position dispensePosition = DispenserBlock.getDispensePosition(source);
		Direction direction = source.state().getValue(DispenserBlock.FACING);
		LightEntity entity = new LightEntity(level);
		entity.setPos(dispensePosition.x(), dispensePosition.y(), dispensePosition.z());
		entity.setLightValue(WandItem.getLightValue(dispensed));
		entity.setColor(CoreModule.WAND.get().getCustomColor(dispensed).orElse(CommonConfig.defaultLightColor));
		entity.shoot(
				direction.getStepX(),
				direction.getStepY() + 0.1F,
				direction.getStepZ(),
				1.3F + level.getRandom().nextFloat() * 0.4F,
				0);
		Vec3 motion = entity.getDeltaMovement();
		entity.setDeltaMovement(motion.add(
				level.getRandom().nextGaussian() * 0.1D,
				0,
				level.getRandom().nextGaussian() * 0.1D));
		level.addFreshEntity(entity);
		dispensed.hurtAndBreak(1, level, null, _ -> {});
		return DispenseResult.success(dispensed);
	}

	@Override
	public MapCodec<LightDispenseBehavior> codec() {
		return MAP_CODEC;
	}
}
