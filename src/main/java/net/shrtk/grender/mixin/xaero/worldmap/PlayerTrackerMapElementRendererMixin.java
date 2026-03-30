package net.shrtk.grender.mixin.xaero.worldmap;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.authlib.GameProfile;
import net.minecraft.util.math.Vec3d;
import net.shrtk.grender.integration.tracker.XaeroTrackerLabelHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import xaero.map.radar.tracker.PlayerTrackerMapElement;
import xaero.map.radar.tracker.PlayerTrackerMapElementRenderer;

@Pseudo
@Mixin(PlayerTrackerMapElementRenderer.class)
public abstract class PlayerTrackerMapElementRendererMixin {
	@WrapOperation(
		method = "renderElement",
		at = @At(value = "INVOKE", target = "Lcom/mojang/authlib/GameProfile;name()Ljava/lang/String;")
	)
	private String grender$appendDistance(GameProfile profile, Operation<String> original, PlayerTrackerMapElement<?> element) {
		return XaeroTrackerLabelHelper.withDistance(profile, original, new Vec3d(element.getX(), element.getY(), element.getZ()));
	}
}
