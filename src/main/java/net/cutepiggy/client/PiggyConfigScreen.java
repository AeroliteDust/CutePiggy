package net.cutepiggy.client;

import java.util.List;
import net.cutepiggy.configuration.VisualSettings;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;

/** The 1.20.1 Forge mod list needs a screen factory supplied by the mod. */
final class PiggyConfigScreen extends Screen {
    private static final String PREFIX = "cute_piggy.configuration.";
    private record Toggle(String name, ForgeConfigSpec.BooleanValue value) {
        Component caption() {
            return CommonComponents.optionStatus(Component.translatable(PREFIX + name), value.get());
        }
    }

    private static final List<Toggle> OPTIONS = List.of(
            new Toggle("sniff", VisualSettings.SNIFF),
            new Toggle("shake", VisualSettings.SHAKE),
            new Toggle("happy", VisualSettings.HAPPY),
            new Toggle("sleep", VisualSettings.SLEEP),
            new Toggle("dig", VisualSettings.DIG),
            new Toggle("sit", VisualSettings.SIT),
            new Toggle("wallow", VisualSettings.WALLOW),
            new Toggle("pet", VisualSettings.PET),
            new Toggle("hearts", VisualSettings.HEARTS));

    private final Screen parent;

    PiggyConfigScreen(Screen parent) {
        super(Component.translatable(PREFIX + "title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int column = Math.min(150, (width - 24) / 2);
        int top = height / 2 - 60;
        for (int i = 0; i < OPTIONS.size(); i++) {
            Toggle option = OPTIONS.get(i);
            int x = i == OPTIONS.size() - 1 ? (width - column) / 2
                    : width / 2 + (i % 2 == 0 ? -column - 4 : 4);
            addRenderableWidget(Button.builder(option.caption(), button -> {
                option.value().set(!option.value().get());
                VisualSettings.SPEC.save();
                button.setMessage(option.caption());
            }).bounds(x, top + (i / 2) * 24, column, 20)
                    .tooltip(Tooltip.create(Component.translatable(PREFIX + option.name() + ".tooltip")))
                    .build());
        }
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .bounds(width / 2 - 75, top + 128, 150, 20).build());
    }

    @Override
    public void onClose() {
        if (minecraft != null) minecraft.setScreen(parent);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        graphics.drawCenteredString(font, title, width / 2, height / 2 - 86, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }
}
