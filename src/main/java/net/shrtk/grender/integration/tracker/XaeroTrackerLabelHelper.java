package net.shrtk.grender.integration.tracker;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.authlib.GameProfile;
import java.text.DecimalFormat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import net.shrtk.grender.config.GrenderConfig;

public final class XaeroTrackerLabelHelper {
	private static final DecimalFormat METERS = new DecimalFormat("0");
	private static final DecimalFormat KILOMETERS = new DecimalFormat("0.0");
	private static final int KILOMETER_THRESHOLD = 1000;

	private XaeroTrackerLabelHelper() {
	}

	public static String withDistance(GameProfile profile, Operation<String> original, Vec3d position) {
		GrenderConfig config = GrenderConfig.get();
		String name = config.enableXaeroNameLabels ? original.call(profile) : "";
		MinecraftClient client = MinecraftClient.getInstance();
		Entity camera = client.getCameraEntity();
		if (camera == null) {
			return name;
		}

		double distance = camera.getEyePos().distanceTo(position);
		if (config.xaeroLabelMaxDistance > 0 && distance > config.xaeroLabelMaxDistance) {
			return "";
		}
		String distanceText = distance >= KILOMETER_THRESHOLD
			? KILOMETERS.format(distance / 1000.0D) + "km"
			: METERS.format(distance) + "m";
		if (config.enableXaeroDistanceLabels && !name.isBlank()) {
			return distanceText + " | " + name;
		}
		if (config.enableXaeroDistanceLabels) {
			return distanceText;
		}
		return name;
	}
}
