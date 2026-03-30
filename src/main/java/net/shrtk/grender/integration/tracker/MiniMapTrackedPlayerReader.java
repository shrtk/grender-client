package net.shrtk.grender.integration.tracker;

import java.util.UUID;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;
import xaero.hud.minimap.player.tracker.system.ITrackedPlayerReader;

public final class MiniMapTrackedPlayerReader implements ITrackedPlayerReader<MutableTrackedPlayer> {
	@Override
	public UUID getId(MutableTrackedPlayer player) {
		return player.uuid();
	}

	@Override
	public double getX(MutableTrackedPlayer player) {
		return player.x();
	}

	@Override
	public double getY(MutableTrackedPlayer player) {
		return player.y();
	}

	@Override
	public double getZ(MutableTrackedPlayer player) {
		return player.z();
	}

	@Override
	public RegistryKey<World> getDimension(MutableTrackedPlayer player) {
		return player.dimension();
	}
}
