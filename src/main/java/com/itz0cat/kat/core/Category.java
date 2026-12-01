package com.itz0cat.kat.core;

public enum Category {
	HUD("HUD"),
	MOVEMENT("Movement"),
	INVENTORY("Inventory"),
	COMBAT_QOL("Combat QoL"),
	CHAT("Chat"),
	WORLD("World"),
	UTILITY("Utility");

	private final String displayName;

	Category(String displayName) {
		this.displayName = displayName;
	}

	public String getDisplayName() {
		return displayName;
	}
}
