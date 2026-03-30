package net.shrtk.grender.mixin.xaero.worldmap;

import net.shrtk.grender.GrenderClient;
import net.shrtk.grender.integration.tracker.WorldMapTrackedPlayerSystem;
import net.shrtk.grender.integration.tracker.XaeroTrackedPlayerRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.map.WorldMap;
import xaero.map.mods.SupportMods;

@Pseudo
@Mixin(SupportMods.class)
public abstract class SupportModsMixin {
	@Inject(method = "load", at = @At("TAIL"))
	private void grender$registerTracker(CallbackInfo ci) {
		try {
			WorldMap.playerTrackerSystemManager.register(
				GrenderClient.MOD_ID,
				new WorldMapTrackedPlayerSystem(XaeroTrackedPlayerRegistry.WORLDMAP_PLAYERS)
			);
		} catch (Exception exception) {
			GrenderClient.LOGGER.error("Failed to register Xaero world map tracked player system", exception);
		}
	}
}
