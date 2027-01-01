package io.github.axolotlclient.config.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import io.github.axolotlclient.AxolotlClient;
import io.github.axolotlclient.AxolotlClientCommon;
import io.github.axolotlclient.AxolotlClientConfig.api.options.OptionCategory;
import io.github.axolotlclient.AxolotlClientConfig.impl.util.ConfigStyles;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.NotNull;

public class ClientOptionsScreen extends Screen {
	private static final Set<String> ICONS = Set.of("general", "hud", "rendering", "hypixel-mods", "zoom");
	private static final int TILE_W = 72, TILE_H = 64, GAP = 8;

	private final Screen parent;
	private int page;
	private int pages = 1;

	public ClientOptionsScreen(Screen parent) {
		super(Component.literal("VAYU CLIENT"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		List<OptionCategory> categories = new ArrayList<>(AxolotlClient.getInstance().getConfigManager().getRoot().getSubCategories());
		int columns = Math.max(1, Math.min(4, (width - 20) / (TILE_W + GAP)));
		int rows = Math.max(1, (height - 80) / (TILE_H + GAP));
		int perPage = columns * rows;
		pages = Math.max(1, (categories.size() + perPage - 1) / perPage);
		page = Math.min(page, pages - 1);
		int left = (width - (columns * (TILE_W + GAP) - GAP)) / 2;

		for (int i = 0; i < perPage && page * perPage + i < categories.size(); i++) {
			OptionCategory category = categories.get(page * perPage + i);
			addRenderableWidget(new Tile(left + (i % columns) * (TILE_W + GAP), 36 + (i / columns) * (TILE_H + GAP), category));
		}

		addRenderableWidget(Button.builder(Component.literal("<"), b -> turn(-1)).bounds(width / 2 - 100, height - 28, 20, 20).build());
		addRenderableWidget(Button.builder(Component.translatable("gui.back"), b -> onClose()).bounds(width / 2 - 75, height - 28, 150, 20).build());
		addRenderableWidget(Button.builder(Component.literal(">"), b -> turn(1)).bounds(width / 2 + 80, height - 28, 20, 20).build());
	}

	private void turn(int direction) {
		page = Math.floorMod(page + direction, pages);
		rebuildWidgets();
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (scrollY != 0) {
			turn(scrollY > 0 ? -1 : 1);
		}
		return true;
	}

	@Override
	public void render(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		super.render(graphics, mouseX, mouseY, delta);
		graphics.drawCenteredString(font, title, width / 2, 14, 0xFF55FFFF);
	}

	@Override
	public void onClose() {
		minecraft.setScreen(parent);
	}

	private class Tile extends Button {
		private final Identifier icon;

		private Tile(int x, int y, OptionCategory category) {
			super(x, y, TILE_W, TILE_H, Component.translatable(category.getName()),
				b -> ClientOptionsScreen.this.minecraft.setScreen(ConfigStyles.createScreen(ClientOptionsScreen.this, category)),
				DEFAULT_NARRATION);
			String key = category.getName().toLowerCase(Locale.ROOT);
			icon = Identifier.fromNamespaceAndPath(AxolotlClientCommon.MODID,
				"textures/gui/menu/" + (ICONS.contains(key) ? key : "default") + ".png");
		}

		@Override
		protected void renderContents(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float delta) {
			boolean hovered = isHoveredOrFocused();
			graphics.fill(getX(), getY(), getX() + width, getY() + height, hovered ? 0xE0205060 : 0xC0101820);
			if (hovered) {
				graphics.fill(getX(), getY() + height - 2, getX() + width, getY() + height, 0xFF55FFFF);
			}
			graphics.blit(RenderPipelines.GUI_TEXTURED, icon, getX() + (width - 32) / 2, getY() + 8, 0, 0, 32, 32, 32, 32);
			graphics.enableScissor(getX() + 2, getY(), getX() + width - 2, getY() + height);
			graphics.drawCenteredString(ClientOptionsScreen.this.font, getMessage(), getX() + width / 2, getY() + 47, 0xFFFFFFFF);
			graphics.disableScissor();
		}
	}
}
