package com.yuna0x0.viarecipefix;

import net.fabricmc.api.DedicatedServerModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ViaRecipeFix implements DedicatedServerModInitializer {
	private static final Logger LOGGER = LoggerFactory.getLogger("viaversion-recipe-fix");

	@Override
	public void onInitializeServer() {
		LOGGER.info("ViaRecipeFix loaded - will skip Fabric recipe sync for non-native protocol clients");
	}
}
