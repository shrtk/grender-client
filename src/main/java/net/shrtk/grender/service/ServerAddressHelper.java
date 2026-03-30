package net.shrtk.grender.service;

public final class ServerAddressHelper {
	private ServerAddressHelper() {
	}

	public static String normalizeServerIp(String serverIp) {
		if (serverIp == null) {
			return "";
		}
		String normalized = serverIp.trim().toLowerCase();
		while (normalized.endsWith(".")) {
			normalized = normalized.substring(0, normalized.length() - 1);
		}
		return normalized;
	}

	public static String createRoomId(String serverKey, String normalizedServerIp) {
		return serverKey.trim() + "::" + normalizedServerIp;
	}
}
