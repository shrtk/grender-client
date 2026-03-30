package net.shrtk.grender.command;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;
import net.shrtk.grender.GrenderClient;
import net.shrtk.grender.config.GrenderConfig;
import net.shrtk.grender.service.ClientRoomContext;
import net.shrtk.grender.service.GrenderSyncService;
import net.shrtk.grender.service.ServerProtocol;
import net.shrtk.grender.service.SyncPhase;

public final class GrenderDebugCommand {
	private GrenderDebugCommand() {
	}

	public static void register() {
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
			dispatcher.register(literal("grender")
				.then(literal("debug")
					.executes(GrenderDebugCommand::runDebug))));
	}

	private static int runDebug(CommandContext<FabricClientCommandSource> context) {
		GrenderSyncService syncService = GrenderClient.getSyncService();
		ClientRoomContext roomContext = syncService.getCurrentRoomContext();
		SyncPhase phase = syncService.getPhase();
		int players = syncService.getPlayers().size();

		context.getSource().sendFeedback(Text.literal("Grender phase: " + phase));
		context.getSource().sendFeedback(Text.literal("Grender backend URL: " + syncService.getBackendServerUrl()));
		context.getSource().sendFeedback(Text.literal("Grender serverKey: " + syncService.getServerKey()));
		context.getSource().sendFeedback(Text.literal("Grender roomId: " + (roomContext == null ? "-" : roomContext.roomId())));
		context.getSource().sendFeedback(Text.literal("Grender serverIp: " + (roomContext == null ? "-" : roomContext.normalizedServerIp())));
		context.getSource().sendFeedback(Text.literal("Grender players: " + players));
		context.getSource().sendFeedback(Text.literal("Grender Xaero tracked players: " + syncService.getXaeroTrackedPlayerCount()));
		context.getSource().sendFeedback(Text.literal("Grender Xaero available: " + syncService.isXaeroAvailable()));
		context.getSource().sendFeedback(Text.literal("Grender synced display: " + GrenderConfig.get().enableXaeroWaypointDisplay));

		for (ServerProtocol.PlayerState player : syncService.getPlayers()) {
			context.getSource().sendFeedback(Text.literal(
				player.playerName() + " [" + player.uuid() + "] " + player.dimension()
					+ " x=" + player.x() + " y=" + player.y() + " z=" + player.z()));
		}
		return 1;
	}
}
