package com.mobnamehider.gui;
import com.mobnamehider.config.Config;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
public class NearbyPickerScreen extends Screen {
    private final Screen parent;
    private final List<LivingEntity> nearby = new ArrayList<>();
    private final List<ButtonWidget> rows = new ArrayList<>();
    private int scroll;
    public NearbyPickerScreen(Screen parent) { super(Text.literal("Nearby named entities")); this.parent=parent; }
    @Override protected void init() { refresh(); buildRows(); addDrawableChild(ButtonWidget.builder(Text.literal("Refresh"), b->{refresh();buildRows();}).dimensions(width/2-100,height-54,95,20).build()); addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b->client.setScreen(parent)).dimensions(width/2+5,height-54,95,20).build()); }
    private void refresh() { nearby.clear(); if (client.world==null || client.player==null) return; for (LivingEntity e: client.world.getEntitiesByClass(LivingEntity.class,client.player.getBoundingBox().expand(64),e->e!=client.player && e.hasCustomName())) nearby.add(e); nearby.sort(Comparator.comparingDouble(e->client.player.squaredDistanceTo(e))); }
    private void buildRows() { rows.forEach(this::remove); rows.clear(); int top=42, rowH=22, max=Math.max(1,(height-110)/rowH); scroll=Math.max(0,Math.min(scroll,Math.max(0,nearby.size()-max))); for(int i=scroll;i<Math.min(nearby.size(),scroll+max);i++){LivingEntity e=nearby.get(i); String name=e.getDisplayName().getString(); String hideWord=Config.get().coveredBy(name); String label=(hideWord==null?"Hide: ":"Show: ")+name; ButtonWidget button=ButtonWidget.builder(Text.literal(label),b->{if(Config.get().has(name)){ int idx=-1; for(int j=0;j<Config.get().hidden.size();j++) if(Config.get().hidden.get(j).equalsIgnoreCase(name)){idx=j;break;} if(idx>=0){Config.get().remove(idx);setFeedback("Showing again: "+name);} else setFeedback("Already hidden by an existing word; remove it in the main menu.");}else Config.get().add(name); buildRows();}).dimensions(width/2-150,top+(i-scroll)*rowH,300,20).build(); rows.add(button);addDrawableChild(button); } }
    private String feedback=""; private long feedbackUntil=0; private void setFeedback(String s){feedback=s;feedbackUntil=System.currentTimeMillis()+2000;}
    @Override public void render(DrawContext context,int mouseX,int mouseY,float delta){renderBackground(context,mouseX,mouseY,delta);context.drawCenteredTextWithShadow(textRenderer,title,width/2,20,0xFFFFFF);context.drawCenteredTextWithShadow(textRenderer,Text.literal("Nearby named mobs and players (64 blocks). Click to add a matching word."),width/2,31,0xBBBBBB);if(nearby.isEmpty())context.drawCenteredTextWithShadow(textRenderer,Text.literal("No named entities nearby. Move closer and refresh."),width/2,height/2,0xAAAAAA);if(System.currentTimeMillis()<feedbackUntil)context.drawCenteredTextWithShadow(textRenderer,Text.literal(feedback),width/2,height-75,0xFFFFAA);super.render(context,mouseX,mouseY,delta);}
    @Override public boolean mouseScrolled(double mouseX,double mouseY,double horizontal,double vertical){scroll=Math.max(0,Math.min(Math.max(0,nearby.size()-1),scroll-(int)Math.signum(vertical)));buildRows();return true;}
    @Override public boolean keyPressed(int keyCode,int scanCode,int modifiers){if(keyCode==256){client.setScreen(parent);return true;}if(keyCode==264){scroll=Math.max(0,scroll-1);buildRows();return true;}if(keyCode==265){scroll++;buildRows();return true;}return super.keyPressed(keyCode,scanCode,modifiers);}
}
