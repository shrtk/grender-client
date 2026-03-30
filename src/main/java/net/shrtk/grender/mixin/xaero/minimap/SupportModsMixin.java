package net.shrtk.grender.mixin.xaero.minimap;

import net.shrtk.grender.GrenderClient;
import net.shrtk.grender.integration.tracker.MiniMapTrackedPlayerSystem;
import net.shrtk.grender.integration.tracker.XaeroTrackedPlayerRegistry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xaero.common.IXaeroMinimap;
import xaero.common.mods.SupportMods;

@Pseudo
@Mixin(SupportMods.class)
public abstract class SupportModsMixin {
	@Inject(method = "<init>", at = @At("TAIL"))
	private void grender$registerTracker(IXaeroMinimap modMain, CallbackInfo ci) {
		try {
			modMain.getRenderedPlayerTrackerManager().register(
				GrenderClient.MOD_ID,
				new MiniMapTrackedPlayerSystem(XaeroTrackedPlayerRegistry.MINIMAP_PLAYERS)
			);
		} catch (Exception exception) {
			GrenderClient.LOGGER.error("Failed to register Xaero minimap tracked player system", exception);
		}
	}
}
