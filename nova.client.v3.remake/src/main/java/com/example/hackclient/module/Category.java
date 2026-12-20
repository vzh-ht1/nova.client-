package com.example.hackclient.module;

public enum Category {
	COMBAT("Combat", false),
	MOVEMENT("Movement", false),
	PLAYER("Player", false),
	WORLD("World", false),
	MISC("Misc", false),
	RENDER("Render", true),
	HUD("HUD", true);

	public final String label;
	/** Visual categories stay usable while the client is in Visual mode. */
	public final boolean visual;

	Category(String label, boolean visual) {
		this.label = label;
		this.visual = visual;
	}
}
