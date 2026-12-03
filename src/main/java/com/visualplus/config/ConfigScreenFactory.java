package com.visualplus.config;

import com.visualplus.overlay.OverlayEditScreen;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

public class ConfigScreenFactory {
	public static Screen create(Screen parent) {
		VisualPlusConfig c = VisualPlusConfig.get();
		boolean[] openEditor = {false};

		ConfigBuilder builder = ConfigBuilder.create()
				.setParentScreen(parent)
				.setTitle(Text.literal("Visual Plus"))
				.setSavingRunnable(() -> {
					VisualPlusConfig.save();
					if (openEditor[0]) {
						MinecraftClient mc = MinecraftClient.getInstance();
						mc.send(() -> mc.setScreen(new OverlayEditScreen(parent)));
					}
				});
		ConfigEntryBuilder e = builder.entryBuilder();

		ConfigCategory fov = builder.getOrCreateCategory(Text.literal("시야각 (FOV)"));
		fov.addEntry(e.startBooleanToggle(Text.literal("FOV 확장 사용"), c.fovEnabled)
				.setDefaultValue(false)
				.setSaveConsumer(v -> c.fovEnabled = v)
				.build());
		fov.addEntry(e.startIntSlider(Text.literal("FOV 값"), c.fov, 30, 180)
				.setDefaultValue(110)
				.setSaveConsumer(v -> c.fov = v)
				.build());

		ConfigCategory cam = builder.getOrCreateCategory(Text.literal("3인칭 카메라"));
		cam.addEntry(e.startBooleanToggle(Text.literal("카메라 거리 확장 사용"), c.cameraEnabled)
				.setDefaultValue(false)
				.setSaveConsumer(v -> c.cameraEnabled = v)
				.build());
		cam.addEntry(e.startIntSlider(Text.literal("카메라 거리 (칸)"), c.cameraDistance, 1, 30)
				.setDefaultValue(4)
				.setSaveConsumer(v -> c.cameraDistance = v)
				.build());
		cam.addEntry(e.startBooleanToggle(Text.literal("벽 통과 카메라 (서버 허락 필요)"), c.cameraThroughWalls)
				.setDefaultValue(false)
				.setSaveConsumer(v -> c.cameraThroughWalls = v)
				.build());

		ConfigCategory ov = builder.getOrCreateCategory(Text.literal("아이템 오버레이"));
		ov.addEntry(e.startBooleanToggle(Text.literal("오버레이 사용"), c.overlayEnabled)
				.setDefaultValue(false)
				.setSaveConsumer(v -> c.overlayEnabled = v)
				.build());
		ov.addEntry(e.startIntSlider(Text.literal("인식 범위 (칸)"), c.overlayRange, 1, 64)
				.setDefaultValue(16)
				.setSaveConsumer(v -> c.overlayRange = v)
				.build());
		ov.addEntry(e.startIntSlider(Text.literal("최대 표시 줄 수"), c.overlayMaxLines, 1, 30)
				.setDefaultValue(10)
				.setSaveConsumer(v -> c.overlayMaxLines = v)
				.build());
		ov.addEntry(e.startIntSlider(Text.literal("크기 (%)"), c.overlayScale, 50, 200)
				.setDefaultValue(100)
				.setSaveConsumer(v -> c.overlayScale = v)
				.build());
		ov.addEntry(e.startBooleanToggle(Text.literal("거리 표시"), c.overlayShowDistance)
				.setDefaultValue(true)
				.setSaveConsumer(v -> c.overlayShowDistance = v)
				.build());
		ov.addEntry(e.startBooleanToggle(Text.literal("반투명 배경"), c.overlayBackground)
				.setDefaultValue(true)
				.setSaveConsumer(v -> c.overlayBackground = v)
				.build());
		ov.addEntry(e.startEnumSelector(Text.literal("기준 위치"), OverlayAnchor.class, c.overlayAnchor)
				.setDefaultValue(OverlayAnchor.TOP_LEFT)
				.setSaveConsumer(v -> c.overlayAnchor = v)
				.build());
		ov.addEntry(e.startIntSlider(Text.literal("가로 오프셋"), Math.min(c.overlayX, 1000), 0, 1000)
				.setDefaultValue(10)
				.setSaveConsumer(v -> c.overlayX = v)
				.build());
		ov.addEntry(e.startIntSlider(Text.literal("세로 오프셋"), Math.min(c.overlayY, 1000), 0, 1000)
				.setDefaultValue(40)
				.setSaveConsumer(v -> c.overlayY = v)
				.build());
		ov.addEntry(e.startStrList(Text.literal("무시할 아이템 (이름/ID 일부)"), c.overlayIgnore)
				.setDefaultValue(new ArrayList<>(List.of("vfx")))
				.setSaveConsumer(v -> c.overlayIgnore = v)
				.build());
		ov.addEntry(e.startBooleanToggle(Text.literal("저장 후 마우스로 위치 편집 화면 열기"), false)
				.setDefaultValue(false)
				.setSaveConsumer(v -> openEditor[0] = v)
				.build());

		return builder.build();
	}
}
