package local.gtnh.cropinfo;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.util.StatCollector;

import org.lwjgl.input.Keyboard;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class TotalConfigScreen extends GuiScreen {

    private final GuiScreen parent;
    private String draft;
    private String preview;
    private GuiTextField formulaField;
    private GuiButton saveButton;

    public TotalConfigScreen(GuiScreen parent) {
        this.parent = parent;
        this.draft = CropInfoConfig.getFormula();
    }

    @Override
    public void initGui() {
        Keyboard.enableRepeatEvents(true);
        int left = width / 2 - 140;
        formulaField = new GuiTextField(fontRendererObj, left, 88, 280, 20);
        formulaField.setMaxStringLength(256);
        formulaField.setText(draft);
        formulaField.setFocused(true);

        buttonList.clear();
        buttonList.add(new GuiButton(2, left, height - 64, 135, 20, translate("preset_split")));
        buttonList.add(new GuiButton(3, left + 145, height - 64, 135, 20, translate("preset_sum")));
        saveButton = new GuiButton(0, left, height - 40, 135, 20, translate("save"));
        buttonList.add(saveButton);
        buttonList.add(new GuiButton(1, left + 145, height - 40, 135, 20, translate("cancel")));
        updatePreview();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, translate("title"), width / 2, 16, 0xffffff);
        drawCenteredString(fontRendererObj, translate("variables"), width / 2, 36, 0xffffff);
        drawCenteredString(fontRendererObj, translate("operators"), width / 2, 49, 0xffffff);
        drawCenteredString(fontRendererObj, translate("separator"), width / 2, 62, 0xffffff);
        drawCenteredString(fontRendererObj, translate("example"), width / 2, 75, 0xaaaaaa);
        formulaField.drawTextBox();
        drawCenteredString(fontRendererObj, preview, width / 2, 116, saveButton.enabled ? 0x55ff55 : 0xff5555);
        drawCenteredString(fontRendererObj, translate("rounding"), width / 2, 130, 0xaaaaaa);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        switch (button.id) {
            case 0:
                CropInfoConfig.saveFormula(formulaField.getText());
                mc.displayGuiScreen(parent);
                break;
            case 1:
                mc.displayGuiScreen(parent);
                break;
            case 2:
                formulaField.setText(CropInfoConfig.DEFAULT_FORMULA);
                updatePreview();
                break;
            case 3:
                formulaField.setText(CropInfoConfig.SUM_FORMULA);
                updatePreview();
                break;
            default:
                break;
        }
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode) {
        if (keyCode == Keyboard.KEY_ESCAPE) {
            mc.displayGuiScreen(parent);
        } else if (formulaField.textboxKeyTyped(typedChar, keyCode)) {
            updatePreview();
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        formulaField.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void updateScreen() {
        formulaField.updateCursorCounter();
    }

    @Override
    public void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    private void updatePreview() {
        draft = formulaField.getText();
        try {
            preview = translate("preview") + TotalExpression.format(draft, 5, 6, 7);
            saveButton.enabled = true;
        } catch (IllegalArgumentException | ArithmeticException exception) {
            preview = translate("invalid");
            saveButton.enabled = false;
        }
    }

    private static String translate(String key) {
        return StatCollector.translateToLocal("gtnhcropinfo.config." + key);
    }
}
