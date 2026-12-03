package com.visualplus.overlay;

import com.visualplus.config.OverlayAnchor;
import com.visualplus.config.VisualPlusConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;

/** 오버레이를 마우스로 끌어서 위치를 정하는 화면. 완료/ESC 시 저장. */
public class OverlayEditScreen extends Screen {
	private final Screen parent;
	private ButtonWidget doneButton;
	private boolean dragging = false;
	private boolean wasDown = false;
	private int grabDX, grabDY;

	public OverlayEditScreen(Screen parent) {
		super(Text.literal("오버레이 위치 편집"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		doneButton = ButtonWidget.builder(Text.literal("완료"), b -> close())
				.dimensions(this.width / 2 - 50, this.height - 30, 100, 20)
				.build();
		addDrawableChild(doneButton);
	}

	private List<ItemOverlay.Entry> entries(VisualPlusConfig c) {
		List<ItemOverlay.Entry> list = ItemOverlay.collect(MinecraftClient.getInstance(), c);
		if (!list.isEmpty()) return list;
		// 주변에 아이템이 없으면 미리보기용 샘플
		list = new ArrayList<>();
		String[] names = {"철 광석", "금 주괴", "다이아몬드"};
		ItemStack[] stacks = {new ItemStack(Items.IRON_ORE), new ItemStack(Items.GOLD_INGOT), new ItemStack(Items.DIAMOND)};
		int[] counts = {37, 12, 3};
		for (int i = 0; i < names.length; i++) {
			ItemOverlay.Entry e = new ItemOverlay.Entry(stacks[i], names[i]);
			e.count = counts[i];
			e.dist = 3 + i * 4;
			list.add(e);
		}
		return list;
	}

	@Override
	public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
		super.render(ctx, mouseX, mouseY, delta);
		VisualPlusConfig c = VisualPlusConfig.get();
		MinecraftClient mc = MinecraftClient.getInstance();

		List<ItemOverlay.Entry> list = entries(c);
		int w = ItemOverlay.boxWidth(textRenderer, list, c);
		int h = ItemOverlay.boxHeight(list);
		int sw = ItemOverlay.scaled(w, c);
		int sh = ItemOverlay.scaled(h, c);
		int x = ItemOverlay.boxX(c, sw, this.width);
		int y = ItemOverlay.boxY(c, sh, this.height);

		// 마우스 왼쪽 버튼 직접 확인 (드래그 처리)
		boolean down = GLFW.glfwGetMouseButton(mc.getWindow().getHandle(), GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
		boolean inside = mouseX >= x && mouseX <= x + sw && mouseY >= y && mouseY <= y + sh;

		if (down && !wasDown && inside && !doneButton.isMouseOver(mouseX, mouseY)) {
			dragging = true;
			grabDX = mouseX - x;
			grabDY = mouseY - y;
		}
		if (!down) dragging = false;
		wasDown = down;

		if (dragging) {
			int nx = Math.max(0, Math.min(this.width - sw, mouseX - grabDX));
			int ny = Math.max(0, Math.min(this.height - sh, mouseY - grabDY));
			boolean right = nx + sw / 2 > this.width / 2;
			boolean bottom = ny + sh / 2 > this.height / 2;
			c.overlayAnchor = OverlayAnchor.of(right, bottom);
			c.overlayX = Math.max(0, right ? this.width - sw - nx : nx);
			c.overlayY = Math.max(0, bottom ? this.height - sh - ny : ny);
			x = nx;
			y = ny;
		}

		ItemOverlay.draw(ctx, textRenderer, list, x, y, w, h, c);

		// 테두리
		int border = (dragging || inside) ? 0xFFFFFF55 : 0xFFFFFFFF;
		ctx.fill(x - 1, y - 1, x + sw + 1, y, border);
		ctx.fill(x - 1, y + sh, x + sw + 1, y + sh + 1, border);
		ctx.fill(x - 1, y, x, y + sh, border);
		ctx.fill(x + sw, y, x + sw + 1, y + sh, border);

		String hint = "오버레이를 마우스로 끌어서 옮기세요. 완료 버튼 또는 ESC로 저장";
		ctx.drawText(textRenderer, hint, (this.width - textRenderer.getWidth(hint)) / 2, 20, 0xFFFFFFFF, true);
	}

	@Override
	public void close() {
		VisualPlusConfig.save();
		MinecraftClient.getInstance().setScreen(parent);
	}
}
