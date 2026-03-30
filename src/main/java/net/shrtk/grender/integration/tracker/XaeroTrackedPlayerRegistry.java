package net.shrtk.grender.integration.tracker;

import java.util.Collection;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;
import net.minecraft.world.World;
import net.shrtk.grender.service.ServerProtocol;

public final class XaeroTrackedPlayerRegistry {
	public static final Map<UUID, MutableTrackedPlayer> MINIMAP_PLAYERS = new ConcurrentHashMap<>();
	public static final Map<UUID, MutableTrackedPlayer> WORLDMAP_PLAYERS = new ConcurrentHashMap<>();

	private XaeroTrackedPlayerRegistry() {
	}

	public static void sync(Collection<ServerProtocol.PlayerState> players) {
		Set<UUID> desired = new HashSet<>();
		for (ServerProtocol.PlayerState player : players) {
			UUID uuid = UUID.fromString(player.uuid());
			RegistryKey<World> dimension = RegistryKey.of(RegistryKeys.WORLD, Identifier.of(player.dimension()));
			MINIMAP_PLAYERS.compute(uuid, (key, existing) -> {
				if (existing == null) {
					return MutableTrackedPlayer.from(player, dimension);
				}
				existing.updateFrom(player, dimension);
				return existing;
			});
			WORLDMAP_PLAYERS.compute(uuid, (key, existing) -> {
				if (existing == null) {
					return MutableTrackedPlayer.from(player, dimension);
				}
				existing.updateFrom(player, dimension);
				return existing;
			});
			desired.add(uuid);
		}

		MINIMAP_PLAYERS.keySet().removeIf(uuid -> !desired.contains(uuid));
		WORLDMAP_PLAYERS.keySet().removeIf(uuid -> !desired.contains(uuid));
	}

	public static void clear() {
		MINIMAP_PLAYERS.clear();
		WORLDMAP_PLAYERS.clear();
	}
}
