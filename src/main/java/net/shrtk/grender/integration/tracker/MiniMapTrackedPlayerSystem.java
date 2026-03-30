package net.shrtk.grender.integration.tracker;

import java.util.Iterator;
import java.util.Map;
import xaero.hud.minimap.player.tracker.system.IRenderedPlayerTracker;
import xaero.hud.minimap.player.tracker.system.ITrackedPlayerReader;

public final class MiniMapTrackedPlayerSystem implements IRenderedPlayerTracker<MutableTrackedPlayer> {
	private final MiniMapTrackedPlayerReader reader = new MiniMapTrackedPlayerReader();
	private final Map<java.util.UUID, MutableTrackedPlayer> players;

	public MiniMapTrackedPlayerSystem(Map<java.util.UUID, MutableTrackedPlayer> players) {
		this.players = players;
	}

	@Override
	public ITrackedPlayerReader<MutableTrackedPlayer> getReader() {
		return reader;
	}

	@Override
	public Iterator<MutableTrackedPlayer> getTrackedPlayerIterator() {
		return players.values().iterator();
	}
}
