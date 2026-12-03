package com.visualplus.overlay;

import com.visualplus.config.VisualPlusConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ItemOverlay {
	public static final int LINE_HEIGHT = 18;
	public static final int PAD = 3;

	public static class Entry {
		public final ItemStack stack;
		public final String name;
		public int count = 0;
		public double dist = Double.MAX_VALUE;

		public Entry(ItemStack stack, String name) {
			this.stack = stack;
			this.name = name;
		}
	}

	private static List<Entry> cached = new ArrayList<>();

	public static List<Entry> getCached() {
		return cached;
	}

	public static void tick(MinecraftClient mc) {
		VisualPlusConfig c = VisualPlusConfig.get();
		if (!c.overlayEnabled || mc.player == null || mc.world == null) {
			cached = new ArrayList<>();
			return;
		}
		cached = collect(mc, c);
	}

	public static List<Entry> collect(MinecraftClient mc, VisualPlusConfig c) {
		List<Entry> out = new ArrayList<>();
		if (mc.world == null || mc.player == null) return out;

		double range = c.overlayRange;
		double r2 = range * range;
		Box box = mc.player.getBoundingBox().expand(range);
		Map<String, Entry> map = new LinkedHashMap<>();

		for (ItemEntity e : mc.world.getEntitiesByClass(ItemEntity.class, box, x -> true)) {
			double d2 = e.squaredDistanceTo(mc.player);
			if (d2 > r2) continue;
			ItemStack s = e.getStack();
			if (s.isEmpty()) continue;
			String name = s.getName().getString();
			String lowerName = name.toLowerCase();
			String idStr = Registries.ITEM.getId(s.getItem()).toString().toLowerCase();
			boolean ignored = false;
			for (String ig : c.overlayIgnore) {
				if (ig == null || ig.isBlank()) continue;
				String k = ig.trim().toLowerCase();
				if (lowerName.contains(k) || idStr.contains(k)) {
					ignored = true;
					break;
				}
			}
			if (ignored) continue;
			String key = Registries.ITEM.getId(s.getItem()) + "|" + name;
			Entry en = map.computeIfAbsent(key, k -> new Entry(s.copyWithCount(1), name));
			en.count += s.getCount();
			en.dist = Math.min(en.dist, Math.sqrt(d2));
		}

		out.addAll(map.values());
		out.sort((a, b) -> Double.compare(a.dist, b.dist));
		if (out.size() > c.overlayMaxLines) {
			out = new ArrayList<>(out.subList(0, c.overlayMaxLines));
		}
		return out;
	}

	public static String label(Entry e, VisualPlusConfig c) {
		String s = e.name + " x" + e.count;
		if (c.overlayShowDistance && e.dist < Double.MAX_VALUE) {
			s += " (" + (int) Math.round(e.dist) + "m)";
		}
		return s;
	}

	public static int boxWidth(TextRenderer tr, List<Entry> entries, VisualPlusConfig c) {
		if (entries.isEmpty()) return 0;
		int max = 0;
		for (Entry e : entries) {
			max = Math.max(max, tr.getWidth(label(e, c)));
		}
		return PAD * 2 + 20 + max;
	}

	public static int boxHeight(List<Entry> entries) {
		if (entries.isEmpty()) return 0;
		return PAD * 2 + entries.size() * LINE_HEIGHT;
	}

	public static int boxX(VisualPlusConfig c, int w, int screenW) {
		return c.overlayAnchor.isRight() ? screenW - w - c.overlayX : c.overlayX;
	}

	public static int boxY(VisualPlusConfig c, int h, int screenH) {
		return c.overlayAnchor.isBottom() ? screenH - h - c.overlayY : c.overlayY;
	}

	public static float scale(VisualPlusConfig c) {
		return c.overlayScale / 100f;
	}

	public static int scaled(int v, VisualPlusConfig c) {
		return (int) Math.ceil(v * scale(c));
	}

	/** x, y는 화면 좌표, w, h는 크기 적용 전 박스 크기. */
	public static void draw(DrawContext ctx, TextRenderer tr, List<Entry> entries, int x, int y, int w, int h, VisualPlusConfig c) {
		if (entries.isEmpty()) return;
		float s = scale(c);
		ctx.getMatrices().pushMatrix();
		ctx.getMatrices().translate((float) x, (float) y);
		ctx.getMatrices().scale(s, s);
		if (c.overlayBackground) {
			ctx.fill(0, 0, w, h, 0x90000000);
		}
		for (int i = 0; i < entries.size(); i++) {
			Entry e = entries.get(i);
			int ly = PAD + i * LINE_HEIGHT;
			ctx.drawItem(e.stack, PAD, ly);
			ctx.drawText(tr, label(e, c), PAD + 20, ly + 5, 0xFFFFFFFF, true);
		}
		ctx.getMatrices().popMatrix();
	}
}
