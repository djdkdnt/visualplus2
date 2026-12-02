package com.visualplus.config;

public enum OverlayAnchor {
	TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT;

	public boolean isRight() {
		return this == TOP_RIGHT || this == BOTTOM_RIGHT;
	}

	public boolean isBottom() {
		return this == BOTTOM_LEFT || this == BOTTOM_RIGHT;
	}

	public static OverlayAnchor of(boolean right, boolean bottom) {
		if (bottom) return right ? BOTTOM_RIGHT : BOTTOM_LEFT;
		return right ? TOP_RIGHT : TOP_LEFT;
	}
}
