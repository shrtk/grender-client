package net.shrtk.grender.integration;

import java.util.Collection;
import net.shrtk.grender.service.ServerProtocol;

public interface XaeroIntegration {
	boolean isAvailable();

	void sync(Collection<ServerProtocol.PlayerState> players);

	void clear(String reason);

	int getTrackedPlayerCount();
}
