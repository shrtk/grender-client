package net.shrtk.grender.service;

import java.util.List;

public final class ServerProtocol {
	public static final int PROTOCOL_VERSION = 1;

	private ServerProtocol() {
	}

	public record UpdateRequest(
		int protocolVersion,
		String modVersion,
		String serverKey,
		String serverIp,
		String dimension,
		String playerUuid,
		String playerName,
		double x,
		double y,
		double z,
		float yaw,
		float pitch,
		long timestamp
	) {
	}

	public record PlayerState(
		String uuid,
		String playerName,
		String serverIp,
		String dimension,
		double x,
		double y,
		double z,
		float yaw,
		float pitch,
		long updatedAt
	) {
	}

	public record UpdateResponse(
		boolean ok,
		String roomId,
		long serverTime,
		List<PlayerState> players
	) {
	}
}
