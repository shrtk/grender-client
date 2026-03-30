package net.shrtk.grender;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.shrtk.grender.command.GrenderDebugCommand;
import net.shrtk.grender.config.GrenderConfig;
import net.shrtk.grender.integration.XaeroIntegration;
import net.shrtk.grender.integration.XaeroIntegrationManager;
import net.shrtk.grender.service.GrenderSyncService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class GrenderClient implements ClientModInitializer {
	public static final String MOD_ID = "grender";
	public static final String MOD_VERSION = "1.0.0";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static GrenderSyncService syncService;
	private static XaeroIntegration xaeroIntegration;

	@Override
	public void onInitializeClient() {
		GrenderConfig.load();
		xaeroIntegration = XaeroIntegrationManager.create();
		syncService = new GrenderSyncService(xaeroIntegration);
		ClientTickEvents.END_CLIENT_TICK.register(syncService::tick);
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> syncService.clearState("join"));
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> syncService.clearState("disconnect"));
		GrenderDebugCommand.register();
		LOGGER.info("Initialized Grender client");
	}

	public static GrenderSyncService getSyncService() {
		return syncService;
	}

	public static XaeroIntegration getXaeroIntegration() {
		return xaeroIntegration;
	}
}
