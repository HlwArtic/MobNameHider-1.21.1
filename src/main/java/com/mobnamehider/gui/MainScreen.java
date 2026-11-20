package com.mobnamehider.gui;

import com.mobnamehider.config.Config;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.List;

public class MainScreen extends Screen {
    private TextFieldWidget input;
    private int listStart, rowHeight = 22;
    private final List<ButtonWidget> rowButtons = new ArrayList<>();
    private ButtonWidget toggleButton;
    private ButtonWidget addButton;
    private ButtonWidget pickerButton;
    private ButtonWidget doneButton;
    private int scroll;
    private String feedback = "";
    private long feedbackUntil;
    public MainScreen() { super(Text.literal("Mob Name Hider")); }
    @Override protected void init() {
        int panelW = Math.min(420, width - 24), left = (width-panelW)/2;
        input = new TextFieldWidget(textRenderer, left+10, 54, panelW-20, 20, Text.literal("Word to hide"));
        input.setMaxLength(64); input.setPlaceholder(Text.literal("word to hide, e.g. Corrupted")); addDrawableChild(input);
        addButton = ButtonWidget.builder(Text.literal("Add word"), b -> addWord()).dimensions(left+10, 80, panelW/2-14, 20).build(); addDrawableChild(addButton);
        pickerButton = ButtonWidget.builder(Text.literal("Pick from nearby"), b -> client.setScreen(new NearbyPickerScreen(this))).dimensions(left+panelW/2+4, 80, panelW/2-14, 20).build(); addDrawableChild(pickerButton);
        toggleButton = ButtonWidget.builder(toggleText(), b -> { Config.get().setEnabled(!Config.get().enabled); refreshToggle(); }).dimensions(left+10, 106, panelW-20, 20).build(); addDrawableChild(toggleButton);
        listStart = 140;
        doneButton = ButtonWidget.builder(Text.literal("Done"), b -> close()).dimensions(left+10, height-30, panelW-20, 20).build(); addDrawableChild(doneButton);
        rebuildRows();
    }
    private Text toggleText() { return Text.literal("Name hiding: " + (Config.get().enabled ? "ON" : "OFF") + " (click to toggle)"); }
    private void refreshToggle() { toggleButton.setMessage(toggleText()); }
    private void addWord() {
        String word = input.getText().trim();
        if (word.isEmpty()) { setFeedback("Type a word first."); return; }
        if (Config.get().has(word)) { setFeedback("That word is already in the list."); return; }
        Config.get().add(word); input.setText(""); setFeedback("Added: " + word); scroll = 0; rebuildRows();
    }
    private void setFeedback(String message) { feedback = message; feedbackUntil = System.currentTimeMillis()+2200; }
    private void rebuildRows() {
        rowButtons.forEach(this::remove); rowButtons.clear();
        int panelW = Math.min(420, width - 24), left = (width-panelW)/2;
        int available = Math.max(1, (height- listStart - 42)/rowHeight);
        List<String> list = Config.get().hidden;
        scroll = Math.max(0, Math.min(scroll, Math.max(0, list.size()-available)));
        for (int i=scroll; i<Math.min(list.size(), scroll+available); i++) {
            final int index = i;
            ButtonWidget row = ButtonWidget.builder(Text.literal("Remove  •  " + list.get(i)), b -> { String removed=Config.get().hidden.get(index); Config.get().remove(index); setFeedback("Removed: " + removed); rebuildRows(); }).dimensions(left+10, listStart+(i-scroll)*rowHeight, panelW-20, 20).build();
            rowButtons.add(row); addDrawableChild(row);
        }
    }
    @Override public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        int panelW=Math.min(420,width-24), left=(width-panelW)/2;
        context.fill(left, 24, left+panelW, height-22, 0xC9000000);
        context.drawCenteredTextWithShadow(textRenderer, title, width/2, 30, 0xFFFFFF);
        context.drawText(textRenderer, "Any name containing a listed word is hidden (case-insensitive).", left+10, 130, 0xBBBBBB, false);
        if (Config.get().hidden.isEmpty()) context.drawCenteredTextWithShadow(textRenderer, Text.literal("Nothing hidden yet. Add a word below."), width/2, listStart+8, 0xAAAAAA);
        if (System.currentTimeMillis() < feedbackUntil) context.drawCenteredTextWithShadow(textRenderer, Text.literal(feedback), width/2, height-48, 0xFFFFAA);
        super.render(context, mouseX, mouseY, delta);
    }
    @Override public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (input.isFocused() && keyCode == 257) { addWord(); return true; }
        if (keyCode == 256) { close(); return true; }
        if (keyCode == 264) { scroll=Math.max(0,scroll-1); rebuildRows(); return true; }
        if (keyCode == 265) { scroll=Math.min(Math.max(0,Config.get().hidden.size()-1),scroll+1); rebuildRows(); return true; }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
    @Override public boolean mouseScrolled(double mouseX,double mouseY,double horizontal,double vertical) { if (mouseY>=listStart && mouseY<height-35) { scroll=Math.max(0,Math.min(Math.max(0,Config.get().hidden.size()-1),scroll-(int)Math.signum(vertical))); rebuildRows(); return true; } return super.mouseScrolled(mouseX,mouseY,horizontal,vertical); }
    @Override public void close() { if (client!=null) client.setScreen(null); }
}
