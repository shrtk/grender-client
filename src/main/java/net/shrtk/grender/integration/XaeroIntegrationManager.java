package net.shrtk.grender.integration;

import net.fabricmc.loader.api.FabricLoader;
import net.shrtk.grender.GrenderClient;

public final class XaeroIntegrationManager {
	private XaeroIntegrationManager() {
	}

	public static XaeroIntegration create() {
		boolean minimapLoaded = FabricLoader.getInstance().isModLoaded("xaerominimap");
		boolean worldMapLoaded = FabricLoader.getInstance().isModLoaded("xaeroworldmap");
		if (minimapLoaded || worldMapLoaded) {
			GrenderClient.LOGGER.info(
				"Xaero integration detected (minimap={}, worldmap={}), enabling synced display",
				minimapLoaded,
				worldMapLoaded
			);
			return new XaeroWaypointIntegration();
		}
		return new NoopXaeroIntegration();
	}
}
