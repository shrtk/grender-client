package net.shrtk.grender.config;

import dev.isxander.yacl3.api.ConfigCategory;
import dev.isxander.yacl3.api.Option;
import dev.isxander.yacl3.api.OptionDescription;
import dev.isxander.yacl3.api.YetAnotherConfigLib;
import dev.isxander.yacl3.api.controller.IntegerSliderControllerBuilder;
import dev.isxander.yacl3.api.controller.StringControllerBuilder;
import dev.isxander.yacl3.api.controller.TickBoxControllerBuilder;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public final class GrenderConfigScreen {
	private GrenderConfigScreen() {
	}

	public static Screen create(Screen parent) {
		GrenderConfig edited = GrenderConfig.get().copy();

		return YetAnotherConfigLib.createBuilder()
			.title(Text.translatable("config.grender.title"))
			.category(ConfigCategory.createBuilder()
				.name(Text.translatable("config.grender.category.general"))
				.option(Option.<String>createBuilder()
					.name(Text.translatable("config.grender.backendServerUrl"))
					.description(OptionDescription.of(Text.translatable("config.grender.backendServerUrl.description")))
					.binding("http://127.0.0.1:8787", () -> edited.backendServerUrl, value -> edited.backendServerUrl = value)
					.controller(StringControllerBuilder::create)
					.build())
				.option(Option.<String>createBuilder()
					.name(Text.translatable("config.grender.serverKey"))
					.description(OptionDescription.of(Text.translatable("config.grender.serverKey.description")))
					.binding("", () -> edited.serverKey, value -> edited.serverKey = value)
					.controller(StringControllerBuilder::create)
					.build())
				.option(Option.<Integer>createBuilder()
					.name(Text.translatable("config.grender.requestIntervalSeconds"))
					.description(OptionDescription.of(Text.translatable("config.grender.requestIntervalSeconds.description")))
					.binding(15, () -> edited.requestIntervalSeconds, value -> edited.requestIntervalSeconds = value)
					.controller(option -> IntegerSliderControllerBuilder.create(option).range(1, 60).step(1))
					.build())
				.option(Option.<Integer>createBuilder()
					.name(Text.translatable("config.grender.staleTimeoutSeconds"))
					.description(OptionDescription.of(Text.translatable("config.grender.staleTimeoutSeconds.description")))
					.binding(45, () -> edited.staleTimeoutSeconds, value -> edited.staleTimeoutSeconds = value)
					.controller(option -> IntegerSliderControllerBuilder.create(option).range(5, 600).step(5))
					.build())
				.option(Option.<Boolean>createBuilder()
					.name(Text.translatable("config.grender.debugLogging"))
					.description(OptionDescription.of(Text.translatable("config.grender.debugLogging.description")))
					.binding(false, () -> edited.debugLogging, value -> edited.debugLogging = value)
					.controller(TickBoxControllerBuilder::create)
					.build())
				.build())
			.category(ConfigCategory.createBuilder()
				.name(Text.translatable("config.grender.category.xaero"))
				.option(Option.<Boolean>createBuilder()
					.name(Text.translatable("config.grender.enableXaeroIntegration"))
					.description(OptionDescription.of(Text.translatable("config.grender.enableXaeroIntegration.description")))
					.binding(true, () -> edited.enableXaeroIntegration, value -> edited.enableXaeroIntegration = value)
					.controller(TickBoxControllerBuilder::create)
					.build())
				.option(Option.<Boolean>createBuilder()
					.name(Text.translatable("config.grender.enableXaeroWaypointDisplay"))
					.description(OptionDescription.of(Text.translatable("config.grender.enableXaeroWaypointDisplay.description")))
					.binding(true, () -> edited.enableXaeroWaypointDisplay, value -> edited.enableXaeroWaypointDisplay = value)
					.controller(TickBoxControllerBuilder::create)
					.build())
				.option(Option.<Boolean>createBuilder()
					.name(Text.translatable("config.grender.enableXaeroNameLabels"))
					.description(OptionDescription.of(Text.translatable("config.grender.enableXaeroNameLabels.description")))
					.binding(true, () -> edited.enableXaeroNameLabels, value -> edited.enableXaeroNameLabels = value)
					.controller(TickBoxControllerBuilder::create)
					.build())
				.option(Option.<Boolean>createBuilder()
					.name(Text.translatable("config.grender.enableXaeroDistanceLabels"))
					.description(OptionDescription.of(Text.translatable("config.grender.enableXaeroDistanceLabels.description")))
					.binding(true, () -> edited.enableXaeroDistanceLabels, value -> edited.enableXaeroDistanceLabels = value)
					.controller(TickBoxControllerBuilder::create)
					.build())
				.option(Option.<Integer>createBuilder()
					.name(Text.translatable("config.grender.xaeroLabelMaxDistance"))
					.description(OptionDescription.of(Text.translatable("config.grender.xaeroLabelMaxDistance.description")))
					.binding(0, () -> edited.xaeroLabelMaxDistance, value -> edited.xaeroLabelMaxDistance = value)
					.controller(option -> IntegerSliderControllerBuilder.create(option).range(0, 32768).step(128))
					.build())
				.build())
			.save(() -> {
				GrenderConfig.set(edited);
				GrenderConfig.save();
			})
			.build()
			.generateScreen(parent);
	}
}
