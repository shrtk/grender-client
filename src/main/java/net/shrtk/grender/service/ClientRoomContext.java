package net.shrtk.grender.service;

public record ClientRoomContext(
	String rawServerIp,
	String normalizedServerIp,
	String roomId,
	String dimension
) {
}
