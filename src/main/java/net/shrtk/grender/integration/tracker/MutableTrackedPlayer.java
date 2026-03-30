package net.shrtk.grender.integration.tracker;

import java.util.UUID;
import net.minecraft.registry.RegistryKey;
import net.minecraft.world.World;
import net.shrtk.grender.service.ServerProtocol;

public final class MutableTrackedPlayer {
	private final UUID uuid;
	private double x;
	private double y;
	private double z;
	private RegistryKey<World> dimension;

	public MutableTrackedPlayer(UUID uuid, double x, double y, double z, RegistryKey<World> dimension) {
		this.uuid = uuid;
		this.x = x;
		this.y = y;
		this.z = z;
		this.dimension = dimension;
	}

	public static MutableTrackedPlayer from(ServerProtocol.PlayerState player, RegistryKey<World> dimension) {
		return new MutableTrackedPlayer(UUID.fromString(player.uuid()), player.x(), player.y(), player.z(), dimension);
	}

	public void updateFrom(ServerProtocol.PlayerState player, RegistryKey<World> nextDimension) {
		x = player.x();
		y = player.y();
		z = player.z();
		dimension = nextDimension;
	}

	public UUID uuid() {
		return uuid;
	}

	public double x() {
		return x;
	}

	public double y() {
		return y;
	}

	public double z() {
		return z;
	}

	public RegistryKey<World> dimension() {
		return dimension;
	}
}
