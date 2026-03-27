package com.yuna0x0.viarecipefix.mixin;

import com.yuna0x0.viarecipefix.ViaVersionHelper;
import net.fabricmc.fabric.impl.recipe.sync.RecipeSyncImpl;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.server.network.ServerPlayerEntity;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RecipeSyncImpl.class, remap = false)
public abstract class RecipeSyncImplMixin {
	@Unique
	private static final Logger LOGGER = LoggerFactory.getLogger("viaversion-recipe-fix");

	/**
	 * Cancel recipe sync for clients connecting via ViaVersion/ViaBackwards with a different
	 * protocol version than the server. Neither ViaVersion nor ViaBackwards translates Fabric
	 * API's custom RecipeSyncPayloadS2C packet, causing the client to misparse the data and crash.
	 */
	@Inject(method = "sendRecipes", at = @At("HEAD"), cancellable = true)
	private static void viaRecipeFix$skipForNonNativeClients(ServerPlayerEntity player, boolean exist, CallbackInfo ci) {
		if (!FabricLoader.getInstance().isModLoaded("viafabric")) {
			return;
		}

		try {
			int playerVersion = ViaVersionHelper.getPlayerProtocolVersion(player.getUuid());

			// -1 means ViaVersion doesn't know this player (native version client)
			if (playerVersion == -1) {
				return;
			}

			// Use Minecraft's own protocol version — guaranteed to be the server's native version
			int serverVersion = SharedConstants.getProtocolVersion();

			// Skip recipe sync for any client not on the server's native protocol version,
			// as ViaVersion/ViaBackwards does not translate Fabric API's custom_payload packets
			if (playerVersion != serverVersion) {
				LOGGER.debug("Skipping Fabric recipe sync for player {} (protocol version {}, server version {})",
						player.getGameProfile().name(), playerVersion, serverVersion);
				ci.cancel();
			}
		} catch (Exception e) {
			// If ViaVersion API fails for any reason, skip recipe sync to be safe
			LOGGER.warn("Failed to check ViaVersion protocol for player {}, skipping recipe sync",
					player.getGameProfile().name(), e);
			ci.cancel();
		}
	}
}
