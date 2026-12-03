package com.visualplus.client;

import com.visualplus.config.VisualPlusConfig;
import com.visualplus.mixin.SimpleOptionAccessor;
import com.visualplus.overlay.ItemOverlay;
import com.visualplus.overlay.OverlayEditScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.util.Identifier;

import java.util.List;

public class VisualPlusClient implements ClientModInitializer {
	// FOV를 덮어쓰기 전 바닐라 값 (복원용)
	private Integer originalFov = null;
	private int tickCounter = 0;

	@Override
	public void onInitializeClient() {
		VisualPlusConfig.load();
		ClientTickEvents.END_CLIENT_TICK.register(this::tick);
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> restore(client));

		HudElementRegistry.attachElementBefore(
				VanillaHudElements.CHAT,
				Identifier.of("visualplus", "item_overlay"),
				(HudElement) (ctx, tickCounter) -> {
					VisualPlusConfig c = VisualPlusConfig.get();
					MinecraftClient mc = MinecraftClient.getInstance();
					if (!c.overlayEnabled || mc.player == null || mc.options.hudHidden) return;
					if (mc.currentScreen instanceof OverlayEditScreen) return;

					List<ItemOverlay.Entry> list = ItemOverlay.getCached();
					int w = ItemOverlay.boxWidth(mc.textRenderer, list, c);
					int h = ItemOverlay.boxHeight(list);
					int x = ItemOverlay.boxX(c, ItemOverlay.scaled(w, c), ctx.getScaledWindowWidth());
					int y = ItemOverlay.boxY(c, ItemOverlay.scaled(h, c), ctx.getScaledWindowHeight());
					ItemOverlay.draw(ctx, mc.textRenderer, list, x, y, w, h, c);
				}
		);
	}

	private void tick(MinecraftClient client) {
		if (client.options == null) return;
		VisualPlusConfig c = VisualPlusConfig.get();

		// 아이템 오버레이 갱신 (2틱마다)
		if (++tickCounter % 2 == 0) {
			ItemOverlay.tick(client);
		}

		SimpleOption<Integer> opt = client.options.getFov();
		if (c.fovEnabled) {
			if (originalFov == null) originalFov = opt.getValue();
			if (opt.getValue() != c.fov) {
				setRaw(opt, c.fov);
			}
		} else {
			restore(client);
		}
	}

	private void restore(MinecraftClient client) {
		if (originalFov != null && client.options != null) {
			setRaw(client.options.getFov(), Math.max(30, Math.min(110, originalFov)));
			originalFov = null;
		}
	}

	@SuppressWarnings("unchecked")
	private void setRaw(SimpleOption<Integer> opt, int value) {
		((SimpleOptionAccessor<Integer>) (Object) opt).visualplus$setRawValue(value);
	}
}
