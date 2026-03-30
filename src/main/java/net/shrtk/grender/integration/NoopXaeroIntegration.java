package net.shrtk.grender.integration;

import java.util.Collection;
import net.shrtk.grender.service.ServerProtocol;

public final class NoopXaeroIntegration implements XaeroIntegration {
	@Override
	public boolean isAvailable() {
		return false;
	}

	@Override
	public void sync(Collection<ServerProtocol.PlayerState> players) {
	}

	@Override
	public void clear(String reason) {
	}

	@Override
	public int getTrackedPlayerCount() {
		return 0;
	}
}
