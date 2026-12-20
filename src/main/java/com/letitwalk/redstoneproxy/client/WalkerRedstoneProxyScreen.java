package com.letitwalk.redstoneproxy.client;

import com.letitwalk.redstoneproxy.ProxyAction;
import com.letitwalk.redstoneproxy.ProxyFace;
import com.letitwalk.redstoneproxy.WalkerRedstoneProxyBlockEntity;
import com.letitwalk.redstoneproxy.network.ProxyFaceUpdatePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

public class WalkerRedstoneProxyScreen extends Screen {
    private static final int PANEL_WIDTH = 300;
    private static final int PANEL_HEIGHT = 232;
    private static final int ROW_HEIGHT = 26;
    private static final int ROWS_TOP = 42;
    private static final int DROPDOWN_WIDTH = 132;
    private static final int DROPDOWN_ROW_HEIGHT = 12;
    private static final int DROPDOWN_PADDING = 3;

    /**
     * Display order in the drop-down menu. Enum ordinals stay stable for saved worlds,
     * so NONE keeps its original ordinal while still being shown last.
     */
    private static final ProxyAction[] MENU_ORDER = {
            ProxyAction.FORWARD,
            ProxyAction.BACK,
            ProxyAction.LEFT,
            ProxyAction.RIGHT,
            ProxyAction.SUSPENSION_UP,
            ProxyAction.SUSPENSION_DOWN,
            ProxyAction.CRAB,
            ProxyAction.JUMP,
            ProxyAction.GALLOP,
            ProxyAction.FLIGHT,
            ProxyAction.DASH,
            ProxyAction.GRAB,
            ProxyAction.GEAR,
            ProxyAction.NONE
    };

    private final BlockPos pos;
    private final int[] actions;
    private final Button[] faceButtons = new Button[ProxyFace.values().length];
    private Button doneButton;

    private int panelLeft;
    private int panelTop;
    private ProxyFace openDropdown;

    public WalkerRedstoneProxyScreen(BlockPos pos, int[] initialActions) {
        super(Component.translatable("screen.letitawlk_redstone_proxy.walker_redstone_proxy.title"));
        this.pos = pos;
        this.actions = normalizeActions(initialActions);
    }

    public boolean matches(BlockPos other) {
        return this.pos.equals(other);
    }

    public void applyActions(int[] updated) {
        int[] normalized = normalizeActions(updated);
        System.arraycopy(normalized, 0, this.actions, 0, this.actions.length);
        for (ProxyFace face : ProxyFace.values()) {
            Button button = faceButtons[face.ordinal()];
            if (button != null) {
                button.setMessage(actionButtonName(this.actions[face.ordinal()]));
            }
        }
    }

    private static int[] normalizeActions(int[] source) {
        ProxyAction[] values = ProxyAction.values();
        int count = ProxyFace.values().length;
        int[] result = new int[count];
        for (int i = 0; i < count; i++) {
            int value = i < source.length ? source[i] : 0;
            if (value < 0 || value >= values.length) {
                value = 0;
            }
            result[i] = value;
        }
        return result;
    }

    @Override
    protected void init() {
        this.panelLeft = (this.width - PANEL_WIDTH) / 2;
        this.panelTop = (this.height - PANEL_HEIGHT) / 2;

        ProxyFace[] faces = ProxyFace.values();
        for (int i = 0; i < faces.length; i++) {
            ProxyFace face = faces[i];
            int rowY = this.panelTop + ROWS_TOP + i * ROW_HEIGHT;
            Button button = Button.builder(actionButtonName(this.actions[face.ordinal()]), pressed -> toggleDropdown(face))
                    .bounds(this.panelLeft + 156, rowY, DROPDOWN_WIDTH, 20)
                    .build();
            this.faceButtons[face.ordinal()] = button;
            this.addRenderableWidget(button);
        }
        updateButtonTooltips();

        int doneWidth = 90;
        this.doneButton = Button.builder(
                        Component.translatable("screen.letitawlk_redstone_proxy.walker_redstone_proxy.done"),
                        button -> this.onClose())
                .bounds(this.panelLeft + (PANEL_WIDTH - doneWidth) / 2, this.panelTop + PANEL_HEIGHT - 30, doneWidth, 20)
                .build();
        this.addRenderableWidget(this.doneButton);
        updateWidgetVisibility();
    }

    private void updateButtonTooltips() {
        Tooltip tooltip = this.openDropdown == null
                ? Tooltip.create(Component.translatable("screen.letitawlk_redstone_proxy.walker_redstone_proxy.action_hint"))
                : null;
        for (Button button : this.faceButtons) {
            if (button != null) {
                button.setTooltip(tooltip);
            }
        }
    }

    private void setDropdownOpen(ProxyFace face) {
        if (this.openDropdown == face) {
            return;
        }
        this.openDropdown = face;
        updateButtonTooltips();
        updateWidgetVisibility();
    }

    private void updateWidgetVisibility() {
        boolean open = this.openDropdown != null;
        int popupX0 = 0;
        int popupY0 = 0;
        int popupX1 = 0;
        int popupY1 = 0;
        if (open) {
            int x0 = dropdownX();
            int y0 = dropdownY(this.openDropdown);
            popupX0 = x0 - 1;
            popupY0 = y0 - 1;
            popupX1 = x0 + DROPDOWN_WIDTH + 1;
            popupY1 = y0 + dropdownHeight() + 1;
        }
        for (Button button : this.faceButtons) {
            if (button != null) {
                button.visible = !open || !intersects(
                        button.getX(), button.getY(), button.getWidth(), button.getHeight(),
                        popupX0, popupY0, popupX1, popupY1);
            }
        }
        if (this.doneButton != null) {
            this.doneButton.visible = !open || !intersects(
                    this.doneButton.getX(), this.doneButton.getY(), this.doneButton.getWidth(), this.doneButton.getHeight(),
                    popupX0, popupY0, popupX1, popupY1);
        }
    }

    private static boolean intersects(int ax0, int ay0, int aw, int ah, int bx0, int by0, int bx1, int by1) {
        return ax0 < bx1 && ax0 + aw > bx0 && ay0 < by1 && ay0 + ah > by0;
    }

    private void toggleDropdown(ProxyFace face) {
        setDropdownOpen(this.openDropdown == face ? null : face);
    }

    private void selectAction(ProxyFace face, int menuIndex) {
        ProxyAction action = MENU_ORDER[Math.floorMod(menuIndex, MENU_ORDER.length)];
        this.actions[face.ordinal()] = action.ordinal();
        Button button = this.faceButtons[face.ordinal()];
        if (button != null) {
            button.setMessage(actionButtonName(action.ordinal()));
        }
        setDropdownOpen(null);
        PacketDistributor.sendToServer(new ProxyFaceUpdatePayload(this.pos, face.ordinal(), action.ordinal()));
    }

    private static Component actionName(int ordinal) {
        ProxyAction[] values = ProxyAction.values();
        int safe = Math.floorMod(ordinal, values.length);
        return Component.translatable(values[safe].translationKey());
    }

    private static Component actionButtonName(int ordinal) {
        return Component.empty().append(actionName(ordinal)).append(Component.literal("  ▼"));
    }

    private int dropdownHeight() {
        return DROPDOWN_PADDING * 2 + MENU_ORDER.length * DROPDOWN_ROW_HEIGHT;
    }

    private int dropdownX() {
        return this.panelLeft + 156;
    }

    private int dropdownY(ProxyFace face) {
        int rowY = this.panelTop + ROWS_TOP + face.ordinal() * ROW_HEIGHT;
        int height = dropdownHeight();
        int below = rowY + 22;
        int above = rowY - 2 - height;
        int y = below + height <= this.height - 4 ? below : above;
        return Math.max(4, Math.min(y, this.height - height - 4));
    }

    private int dropdownRowAt(double mouseX, double mouseY) {
        if (this.openDropdown == null) {
            return -1;
        }
        int x0 = dropdownX();
        int y0 = dropdownY(this.openDropdown);
        int top = y0 + DROPDOWN_PADDING;
        int rowsHeight = MENU_ORDER.length * DROPDOWN_ROW_HEIGHT;
        if (mouseX < x0 || mouseX >= x0 + DROPDOWN_WIDTH || mouseY < top || mouseY >= top + rowsHeight) {
            return -1;
        }
        return (int) ((mouseY - top) / DROPDOWN_ROW_HEIGHT);
    }

    private boolean isInsideDropdown(double mouseX, double mouseY) {
        if (this.openDropdown == null) {
            return false;
        }
        int x0 = dropdownX();
        int y0 = dropdownY(this.openDropdown);
        return mouseX >= x0 - 1
                && mouseX < x0 + DROPDOWN_WIDTH + 1
                && mouseY >= y0 - 1
                && mouseY < y0 + dropdownHeight() + 1;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.openDropdown != null) {
            int row = dropdownRowAt(mouseX, mouseY);
            if (row >= 0 && row < MENU_ORDER.length) {
                selectAction(this.openDropdown, row);
                return true;
            }
            if (isInsideDropdown(mouseX, mouseY)) {
                return true;
            }
        }
        boolean handled = super.mouseClicked(mouseX, mouseY, button);
        if (this.openDropdown != null && !handled) {
            setDropdownOpen(null);
        }
        return handled;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.openDropdown != null && keyCode == 256) {
            setDropdownOpen(null);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        int left = this.panelLeft;
        int top = this.panelTop;
        guiGraphics.fill(left - 2, top - 2, left + PANEL_WIDTH + 2, top + PANEL_HEIGHT + 2, 0xFF3A3A4A);
        guiGraphics.fill(left, top, left + PANEL_WIDTH, top + PANEL_HEIGHT, 0xF0181820);
        guiGraphics.fill(left + 1, top + 1, left + PANEL_WIDTH - 1, top + 36, 0xFF22222E);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int popupX0 = 0;
        int popupY0 = 0;
        int popupX1 = 0;
        int popupY1 = 0;
        if (this.openDropdown != null) {
            int x0 = dropdownX();
            int y0 = dropdownY(this.openDropdown);
            popupX0 = x0 - 1;
            popupY0 = y0 - 1;
            popupX1 = x0 + DROPDOWN_WIDTH + 1;
            popupY1 = y0 + dropdownHeight() + 1;
        }

        Component title = this.title;
        int titleWidth = this.font.width(title);
        if (this.openDropdown == null || !intersects(
                (this.width - titleWidth) / 2, this.panelTop + 10, titleWidth, 9,
                popupX0, popupY0, popupX1, popupY1)) {
            guiGraphics.drawCenteredString(this.font, title, this.width / 2, this.panelTop + 10, 0xFFFFFFFF);
        }

        Component hint = Component.translatable("screen.letitawlk_redstone_proxy.walker_redstone_proxy.hint");
        int hintWidth = this.font.width(hint);
        if (this.openDropdown == null || !intersects(
                (this.width - hintWidth) / 2, this.panelTop + 23, hintWidth, 9,
                popupX0, popupY0, popupX1, popupY1)) {
            guiGraphics.drawCenteredString(this.font, hint, this.width / 2, this.panelTop + 23, 0xFFA0A0B0);
        }

        ProxyFace[] faces = ProxyFace.values();
        for (int i = 0; i < faces.length; i++) {
            ProxyFace face = faces[i];
            int rowY = this.panelTop + ROWS_TOP + i * ROW_HEIGHT;
            Component faceName = Component.translatable(face.translationKey());
            boolean labelCovered = this.openDropdown != null && intersects(
                    this.panelLeft + 32, rowY + 6, this.font.width(faceName), 9,
                    popupX0, popupY0, popupX1, popupY1);
            boolean swatchCovered = this.openDropdown != null && intersects(
                    this.panelLeft + 14, rowY + 5, 10, 10,
                    popupX0, popupY0, popupX1, popupY1);
            if (!swatchCovered) {
                guiGraphics.fill(this.panelLeft + 14, rowY + 5, this.panelLeft + 24, rowY + 15, faceColor(face));
            }
            if (!labelCovered) {
                guiGraphics.drawString(
                        this.font,
                        faceName,
                        this.panelLeft + 32,
                        rowY + 6,
                        0xFFE0E0E0,
                        false);
            }
        }

        if (this.openDropdown != null) {
            renderDropdown(guiGraphics, this.openDropdown, mouseX, mouseY);
        }
    }

    private void renderDropdown(GuiGraphics guiGraphics, ProxyFace face, int mouseX, int mouseY) {
        int x0 = dropdownX();
        int y0 = dropdownY(face);
        int height = dropdownHeight();
        guiGraphics.fill(x0 - 1, y0 - 1, x0 + DROPDOWN_WIDTH + 1, y0 + height + 1, 0xFF4A4A5C);
        guiGraphics.fill(x0, y0, x0 + DROPDOWN_WIDTH, y0 + height, 0xFF101018);

        int current = this.actions[face.ordinal()];
        int rowsTop = y0 + DROPDOWN_PADDING;
        for (int i = 0; i < MENU_ORDER.length; i++) {
            ProxyAction action = MENU_ORDER[i];
            int rowY = rowsTop + i * DROPDOWN_ROW_HEIGHT;
            boolean hovered = mouseX >= x0 && mouseX < x0 + DROPDOWN_WIDTH && mouseY >= rowY && mouseY < rowY + DROPDOWN_ROW_HEIGHT;
            if (hovered) {
                guiGraphics.fill(x0 + 1, rowY, x0 + DROPDOWN_WIDTH - 1, rowY + DROPDOWN_ROW_HEIGHT, 0xFF2E4E7E);
            } else if (action.ordinal() == current) {
                guiGraphics.fill(x0 + 1, rowY, x0 + DROPDOWN_WIDTH - 1, rowY + DROPDOWN_ROW_HEIGHT, 0xFF26263A);
            }
            int color = action.ordinal() == current ? 0xFFFFE080 : 0xFFE0E0E0;
            guiGraphics.drawString(this.font, Component.translatable(action.translationKey()), x0 + 8, rowY + 2, color, false);
        }
    }

    private static int faceColor(ProxyFace face) {
        return switch (face) {
            case FRONT -> 0xFFD83633;
            case BACK -> 0xFF8438B2;
            case LEFT -> 0xFF4649A7;
            case RIGHT -> 0xFF61772D;
            case TOP -> 0xFF25949D;
            case BOTTOM -> 0xFFD9A832;
        };
    }

    @Override
    public void tick() {
        if (this.minecraft != null
                && this.minecraft.level != null
                && !(this.minecraft.level.getBlockEntity(this.pos) instanceof WalkerRedstoneProxyBlockEntity)) {
            this.onClose();
            return;
        }
        super.tick();
    }
}
