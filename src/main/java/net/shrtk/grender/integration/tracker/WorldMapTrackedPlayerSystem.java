package net.shrtk.grender.integration.tracker;

import java.util.Iterator;
import java.util.Map;
import xaero.map.radar.tracker.system.IPlayerTrackerSystem;
import xaero.map.radar.tracker.system.ITrackedPlayerReader;

public final class WorldMapTrackedPlayerSystem implements IPlayerTrackerSystem<MutableTrackedPlayer> {
	private final WorldMapTrackedPlayerReader reader = new WorldMapTrackedPlayerReader();
	private final Map<java.util.UUID, MutableTrackedPlayer> players;

	public WorldMapTrackedPlayerSystem(Map<java.util.UUID, MutableTrackedPlayer> players) {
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
