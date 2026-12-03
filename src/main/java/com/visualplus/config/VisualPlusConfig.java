package com.visualplus.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class VisualPlusConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("visualplus.json");
	private static VisualPlusConfig instance = new VisualPlusConfig();

	public boolean fovEnabled = false;
	public int fov = 110;

	public boolean cameraEnabled = false;
	public int cameraDistance = 4;
	public boolean cameraThroughWalls = false;

	// 아이템 오버레이
	public boolean overlayEnabled = false;
	public int overlayRange = 16;
	public OverlayAnchor overlayAnchor = OverlayAnchor.TOP_LEFT;
	public int overlayX = 10;
	public int overlayY = 40;
	public int overlayMaxLines = 10;
	public boolean overlayShowDistance = true;
	public boolean overlayBackground = true;
	public int overlayScale = 100;
	public List<String> overlayIgnore = new ArrayList<>(List.of("vfx"));

	public static VisualPlusConfig get() {
		return instance;
	}

	public static void load() {
		try {
			if (Files.exists(FILE)) {
				VisualPlusConfig loaded = GSON.fromJson(Files.readString(FILE), VisualPlusConfig.class);
				if (loaded != null) instance = loaded;
			}
		} catch (Exception e) {
			System.err.println("[VisualPlus] 설정 로드 실패, 기본값 사용: " + e);
		}
		VisualPlusConfig c = instance;
		c.fov = Math.max(30, Math.min(180, c.fov));
		c.cameraDistance = Math.max(1, Math.min(30, c.cameraDistance));
		c.overlayRange = Math.max(1, Math.min(64, c.overlayRange));
		c.overlayMaxLines = Math.max(1, Math.min(30, c.overlayMaxLines));
		c.overlayScale = Math.max(50, Math.min(200, c.overlayScale));
		c.overlayX = Math.max(0, c.overlayX);
		c.overlayY = Math.max(0, c.overlayY);
		if (c.overlayAnchor == null) c.overlayAnchor = OverlayAnchor.TOP_LEFT;
		if (c.overlayIgnore == null) c.overlayIgnore = new ArrayList<>(List.of("vfx"));
	}

	public static void save() {
		try {
			Files.writeString(FILE, GSON.toJson(instance));
		} catch (IOException e) {
			System.err.println("[VisualPlus] 설정 저장 실패: " + e);
		}
	}
}
