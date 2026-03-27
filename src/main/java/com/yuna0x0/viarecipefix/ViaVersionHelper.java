package com.yuna0x0.viarecipefix;

import com.viaversion.viaversion.api.Via;

import java.util.UUID;

/**
 * Isolated helper class for ViaVersion API calls.
 * This class is only loaded when ViaFabric is present, avoiding NoClassDefFoundError.
 */
public final class ViaVersionHelper {
	private ViaVersionHelper() {}

	public static int getPlayerProtocolVersion(UUID uuid) {
		return Via.getAPI().getPlayerVersion(uuid);
	}

	public static int getServerProtocolVersion() {
		return Via.getAPI().getServerVersion().highestSupportedProtocolVersion().getVersion();
	}
}
