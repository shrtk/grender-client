package net.shrtk.grender.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.shrtk.grender.GrenderClient;
import net.shrtk.grender.config.GrenderConfig;
import net.shrtk.grender.integration.XaeroIntegration;

public final class GrenderSyncService {
	private static final Gson GSON = new GsonBuilder().create();

	private final HttpClient httpClient;
	private final XaeroIntegration xaeroIntegration;
	private final AtomicBoolean requestInFlight = new AtomicBoolean(false);
	private final Map<String, ServerProtocol.PlayerState> players = new ConcurrentHashMap<>();

	private volatile long lastAttemptAt;
	private volatile SyncPhase phase = SyncPhase.UNCONNECTED;
	private volatile ClientRoomContext currentRoomContext;

	public GrenderSyncService(XaeroIntegration xaeroIntegration) {
		this.xaeroIntegration = xaeroIntegration;
		this.httpClient = HttpClient.newBuilder()
			.connectTimeout(Duration.ofSeconds(10))
			.build();
	}

	public void tick(MinecraftClient client) {
		if (client == null || client.player == null || client.world == null) {
			updatePhase(SyncPhase.UNCONNECTED);
			clearStateIfNeeded("Client is not connected to a world");
			return;
		}

		if (client.isInSingleplayer()) {
			updatePhase(SyncPhase.SINGLEPLAYER);
			clearStateIfNeeded("Singleplayer world does not sync");
			return;
		}

		ClientRoomContext roomContext = resolveRoomContext(client);
		if (roomContext == null) {
			updatePhase(SyncPhase.MULTIPLAYER_CONNECTED);
			clearStateIfNeeded("Multiplayer server context is unavailable");
			return;
		}

		if (roomChanged(roomContext)) {
			clearState("Room changed to " + roomContext.roomId());
		}
		currentRoomContext = roomContext;
		pruneStalePlayers();
		xaeroIntegration.sync(players.values());

		GrenderConfig config = GrenderConfig.get();
		if (config.backendServerUrl.isBlank() || config.serverKey.isBlank()) {
			updatePhase(SyncPhase.MULTIPLAYER_CONNECTED);
			clearLatestCache("backend not configured");
			return;
		}

		long now = System.currentTimeMillis();
		if ((now - lastAttemptAt) < config.requestIntervalSeconds * 1000L) {
			updatePhase(SyncPhase.WAITING_TO_SEND);
			return;
		}
		if (!requestInFlight.compareAndSet(false, true)) {
			updatePhase(SyncPhase.SENDING);
			return;
		}

		lastAttemptAt = now;
		ServerProtocol.UpdateRequest payload = buildPayload(client, roomContext, now);
		if (payload == null) {
			requestInFlight.set(false);
			updatePhase(SyncPhase.MULTIPLAYER_CONNECTED);
			return;
		}

		logPayload(roomContext, payload);

		HttpRequest request;
		try {
			request = HttpRequest.newBuilder(buildUpdateUri(config.backendServerUrl))
				.timeout(Duration.ofSeconds(MathHelper.clamp(config.requestIntervalSeconds, 5, 60)))
				.header("Content-Type", "application/json")
				.POST(HttpRequest.BodyPublishers.ofString(GSON.toJson(payload)))
				.build();
		} catch (IllegalArgumentException | URISyntaxException exception) {
			requestInFlight.set(false);
			updatePhase(SyncPhase.MULTIPLAYER_CONNECTED);
			GrenderClient.LOGGER.warn("Invalid backend URL: {}", config.backendServerUrl, exception);
			return;
		}

		updatePhase(SyncPhase.SENDING);
		httpClient.sendAsync(request, HttpResponse.BodyHandlers.ofString())
			.whenComplete((response, throwable) -> {
				requestInFlight.set(false);
				if (throwable != null) {
					updatePhase(SyncPhase.MULTIPLAYER_CONNECTED);
					logDebug("Failed to update player position", throwable);
					return;
				}
				if (response.statusCode() < 200 || response.statusCode() >= 300) {
					updatePhase(SyncPhase.MULTIPLAYER_CONNECTED);
					logDebug("Backend returned status " + response.statusCode(), null);
					return;
				}

				ServerProtocol.UpdateResponse update = GSON.fromJson(response.body(), ServerProtocol.UpdateResponse.class);
				client.execute(() -> applyResponse(client, roomContext, update));
			});
	}

	public Collection<ServerProtocol.PlayerState> getPlayers() {
		return players.values();
	}

	public SyncPhase getPhase() {
		return phase;
	}

	public ClientRoomContext getCurrentRoomContext() {
		return currentRoomContext;
	}

	public void clearState(String reason) {
		currentRoomContext = null;
		lastAttemptAt = 0L;
		requestInFlight.set(false);
		updatePhase(SyncPhase.UNCONNECTED);
		clearLatestCache(reason);
		logDebug(reason, null);
	}

	private void applyResponse(MinecraftClient client, ClientRoomContext requestRoomContext, ServerProtocol.UpdateResponse response) {
		if (response == null || !response.ok() || response.players() == null || client.player == null || client.world == null) {
			updatePhase(SyncPhase.MULTIPLAYER_CONNECTED);
			return;
		}
		if (currentRoomContext == null || !currentRoomContext.roomId().equals(requestRoomContext.roomId())) {
			logDebug("Ignored response for stale room " + requestRoomContext.roomId(), null);
			return;
		}

		long cutoff = System.currentTimeMillis() - (GrenderConfig.get().staleTimeoutSeconds * 1000L);

		players.clear();
		for (ServerProtocol.PlayerState player : response.players()) {
			if (player == null || player.updatedAt() < cutoff) {
				continue;
			}
			players.put(player.uuid(), player);
		}

		updatePhase(SyncPhase.RECEIVED);
		logResponse(requestRoomContext, response);

		xaeroIntegration.sync(players.values());
	}

	private ServerProtocol.UpdateRequest buildPayload(MinecraftClient client, ClientRoomContext roomContext, long now) {
		PlayerEntity player = client.player;
		ClientWorld world = client.world;
		if (player == null || world == null) {
			return null;
		}

		return new ServerProtocol.UpdateRequest(
			ServerProtocol.PROTOCOL_VERSION,
			GrenderClient.MOD_VERSION,
			GrenderConfig.get().serverKey,
			roomContext.normalizedServerIp(),
			world.getRegistryKey().getValue().toString(),
			player.getUuidAsString(),
			player.getName().getString(),
			player.getX(),
			player.getY(),
			player.getZ(),
			player.getYaw(),
			player.getPitch(),
			now
		);
	}

	private ClientRoomContext resolveRoomContext(MinecraftClient client) {
		ServerInfo serverInfo = client.getCurrentServerEntry();
		ClientWorld world = client.world;
		if (serverInfo == null || world == null) {
			return null;
		}

		String rawServerIp = serverInfo.address == null ? "" : serverInfo.address;
		String normalizedServerIp = ServerAddressHelper.normalizeServerIp(rawServerIp);
		if (normalizedServerIp.isBlank()) {
			return null;
		}

		String roomId = ServerAddressHelper.createRoomId(GrenderConfig.get().serverKey, normalizedServerIp);
		logServerIp(rawServerIp, normalizedServerIp, roomId);
		return new ClientRoomContext(
			rawServerIp,
			normalizedServerIp,
			roomId,
			world.getRegistryKey().getValue().toString()
		);
	}

	private boolean roomChanged(ClientRoomContext nextRoomContext) {
		return currentRoomContext != null && !currentRoomContext.roomId().equals(nextRoomContext.roomId());
	}

	private void clearStateIfNeeded(String reason) {
		if (currentRoomContext != null || !players.isEmpty() || requestInFlight.get()) {
			clearState(reason);
		}
	}

	private void clearLatestCache(String reason) {
		if (!players.isEmpty()) {
			players.clear();
		}
		xaeroIntegration.clear(reason);
	}

	private void pruneStalePlayers() {
		long cutoff = System.currentTimeMillis() - (GrenderConfig.get().staleTimeoutSeconds * 1000L);
		int before = players.size();
		players.entrySet().removeIf(entry -> entry.getValue() == null || entry.getValue().updatedAt() < cutoff);
		if (before != players.size() && GrenderConfig.get().debugLogging) {
			GrenderClient.LOGGER.debug("Pruned stale remote players before={} after={}", before, players.size());
		}
	}

	public String getBackendServerUrl() {
		return GrenderConfig.get().backendServerUrl;
	}

	public String getServerKey() {
		return GrenderConfig.get().serverKey;
	}

	public int getXaeroTrackedPlayerCount() {
		return xaeroIntegration.getTrackedPlayerCount();
	}

	public boolean isXaeroAvailable() {
		return xaeroIntegration.isAvailable();
	}

	private URI buildUpdateUri(String baseUrl) throws URISyntaxException {
		String normalized = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
		return new URI(normalized + "/api/update");
	}

	private void updatePhase(SyncPhase nextPhase) {
		phase = nextPhase;
	}

	private void logServerIp(String rawServerIp, String normalizedServerIp, String roomId) {
		if (!GrenderConfig.get().debugLogging) {
			return;
		}
		GrenderClient.LOGGER.debug("Room context rawServerIp={} normalizedServerIp={} roomId={}", rawServerIp, normalizedServerIp, roomId);
	}

	private void logPayload(ClientRoomContext roomContext, ServerProtocol.UpdateRequest payload) {
		if (!GrenderConfig.get().debugLogging) {
			return;
		}
		GrenderClient.LOGGER.debug(
			"Sending update roomId={} serverIp={} dimension={} player={} uuid={} pos=({}, {}, {}) timestamp={}",
			roomContext.roomId(),
			payload.serverIp(),
			payload.dimension(),
			payload.playerName(),
			payload.playerUuid(),
			round(payload.x()),
			round(payload.y()),
			round(payload.z()),
			payload.timestamp()
		);
	}

	private void logResponse(ClientRoomContext roomContext, ServerProtocol.UpdateResponse response) {
		if (!GrenderConfig.get().debugLogging) {
			return;
		}
		GrenderClient.LOGGER.debug("Received {} players for roomId={} serverTime={}", players.size(), roomContext.roomId(), response.serverTime());
		for (ServerProtocol.PlayerState player : players.values()) {
			GrenderClient.LOGGER.debug(
				"Remote player uuid={} name={} dimension={} x={} y={} z={}",
				player.uuid(),
				player.playerName(),
				player.dimension(),
				round(player.x()),
				round(player.y()),
				round(player.z())
			);
		}
	}

	private double round(double value) {
		return Math.round(value * 10.0D) / 10.0D;
	}

	private void logDebug(String message, Throwable throwable) {
		if (!GrenderConfig.get().debugLogging) {
			return;
		}
		if (throwable == null) {
			GrenderClient.LOGGER.debug(message);
			return;
		}
		if (throwable instanceof IOException) {
			GrenderClient.LOGGER.debug(message + ": " + throwable.getMessage());
			return;
		}
		GrenderClient.LOGGER.debug(message, throwable);
	}
}
