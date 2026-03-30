package net.shrtk.grender.service;

public enum SyncPhase {
	UNCONNECTED,
	SINGLEPLAYER,
	MULTIPLAYER_CONNECTED,
	WAITING_TO_SEND,
	SENDING,
	RECEIVED
}
