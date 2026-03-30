package net.shrtk.grender.integration;

import java.util.Collection;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.shrtk.grender.GrenderClient;
import net.shrtk.grender.config.GrenderConfig;
import net.shrtk.grender.integration.tracker.XaeroTrackedPlayerRegistry;
import net.shrtk.grender.service.ServerProtocol;

public final class XaeroWaypointIntegration implements XaeroIntegration {
	private volatile int trackedPlayerCount;

	@Override
	public boolean isAvailable() {
		return true;
	}

	@Override
	public void sync(Collection<ServerProtocol.PlayerState> players) {
		GrenderConfig config = GrenderConfig.get();
		if (!config.enableXaeroIntegration || !config.enableXaeroWaypointDisplay) {
			XaeroTrackedPlayerRegistry.clear();
			trackedPlayerCount = 0;
			logCleanup("display disabled");
			return;
		}

		MinecraftClient client = MinecraftClient.getInstance();
		PlayerEntity self = client.player;
		if (self == null) {
			XaeroTrackedPlayerRegistry.clear();
			trackedPlayerCount = 0;
			logCleanup("local player unavailable");
			return;
		}

		long cutoff = System.currentTimeMillis() - (config.staleTimeoutSeconds * 1000L);
		Set<ServerProtocol.PlayerState> trackedPlayers = new HashSet<>();
		Set<String> seen = new HashSet<>();
		for (ServerProtocol.PlayerState player : players) {
			if (!seen.add(player.uuid())) {
				logReason(player.uuid(), "duplicate suppressed");
				continue;
			}
			if (player.updatedAt() < cutoff) {
				logReason(player.uuid(), "stale");
				continue;
			}
			if (player.uuid().equals(self.getUuidAsString())) {
				logReason(player.uuid(), "self");
				continue;
			}
			trackedPlayers.add(player);
		}

		XaeroTrackedPlayerRegistry.sync(trackedPlayers);
		trackedPlayerCount = trackedPlayers.size();
		logSync(trackedPlayerCount);
	}

	@Override
	public void clear(String reason) {
		XaeroTrackedPlayerRegistry.clear();
		trackedPlayerCount = 0;
		logCleanup(reason);
	}

	@Override
	public int getTrackedPlayerCount() {
		return trackedPlayerCount;
	}

	private void logSync(int trackedCount) {
		if (!GrenderConfig.get().debugLogging) {
			return;
		}
		GrenderClient.LOGGER.debug("Xaero tracked player sync count={}", trackedCount);
	}

	private void logCleanup(String reason) {
		if (!GrenderConfig.get().debugLogging) {
			return;
		}
		GrenderClient.LOGGER.debug("Xaero tracked player cleanup reason={}", reason);
	}

	private void logReason(String playerUuid, String reason) {
		if (!GrenderConfig.get().debugLogging) {
			return;
		}
		GrenderClient.LOGGER.debug("Xaero tracked player skip uuid={} reason={}", playerUuid, reason);
	}
}
