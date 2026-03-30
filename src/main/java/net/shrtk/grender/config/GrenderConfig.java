package net.shrtk.grender.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import net.shrtk.grender.GrenderClient;

public final class GrenderConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("grender-client.json");

	private static GrenderConfig current = defaults();

	public String backendServerUrl = "http://127.0.0.1:8787";
	public String serverKey = "";
	public int requestIntervalSeconds = 15;
	public boolean enableXaeroIntegration = true;
	public boolean enableXaeroWaypointDisplay = true;
	public boolean enableXaeroNameLabels = true;
	public boolean enableXaeroDistanceLabels = true;
	public int xaeroLabelMaxDistance = 0;
	public int staleTimeoutSeconds = 45;
	public boolean debugLogging = false;

	public static GrenderConfig get() {
		return current;
	}

	public static void set(GrenderConfig config) {
		current = config.sanitized();
	}

	public static void load() {
		if (!Files.exists(CONFIG_PATH)) {
			save();
			return;
		}

		try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
			GrenderConfig loaded = GSON.fromJson(reader, GrenderConfig.class);
			current = loaded == null ? defaults() : loaded.sanitized();
		} catch (IOException | JsonParseException exception) {
			GrenderClient.LOGGER.warn("Failed to load config, using defaults", exception);
			current = defaults();
		}
	}

	public static void save() {
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
				GSON.toJson(current.sanitized(), writer);
			}
		} catch (IOException exception) {
			GrenderClient.LOGGER.error("Failed to save config", exception);
		}
	}

	public GrenderConfig copy() {
		GrenderConfig copy = new GrenderConfig();
		copy.backendServerUrl = backendServerUrl;
		copy.serverKey = serverKey;
		copy.requestIntervalSeconds = requestIntervalSeconds;
		copy.enableXaeroIntegration = enableXaeroIntegration;
		copy.enableXaeroWaypointDisplay = enableXaeroWaypointDisplay;
		copy.enableXaeroNameLabels = enableXaeroNameLabels;
		copy.enableXaeroDistanceLabels = enableXaeroDistanceLabels;
		copy.xaeroLabelMaxDistance = xaeroLabelMaxDistance;
		copy.staleTimeoutSeconds = staleTimeoutSeconds;
		copy.debugLogging = debugLogging;
		return copy;
	}

	private GrenderConfig sanitized() {
		backendServerUrl = backendServerUrl == null ? "" : backendServerUrl.trim();
		serverKey = serverKey == null ? "" : serverKey.trim();
		requestIntervalSeconds = clamp(requestIntervalSeconds, 1, 60);
		xaeroLabelMaxDistance = clamp(xaeroLabelMaxDistance, 0, 32768);
		staleTimeoutSeconds = clamp(staleTimeoutSeconds, 5, 600);
		return this;
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}

	private static GrenderConfig defaults() {
		return new GrenderConfig();
	}
}
