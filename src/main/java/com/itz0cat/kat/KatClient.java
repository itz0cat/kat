package com.itz0cat.kat;

import net.fabricmc.api.ClientModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class KatClient implements ClientModInitializer {
	public static final String MOD_ID = "kat";
	public static final String MOD_NAME = "Kat";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_NAME);

	@Override
	public void onInitializeClient() {
		LOGGER.info("Kat initialized.");
	}
}
