package com.militarycompass.config;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {
    private final Screen parent;
    private final CompassConfig config;
    
    private SliderWidget opacitySlider;
    private SliderWidget widthSlider;
    private SliderWidget heightSlider;
    private SliderWidget scaleSlider;
    
    public ConfigScreen(Screen parent) {
        super(Text.literal("Military Compass Config"));
        this.parent = parent;
        this.config = CompassConfig.getInstance();
    }
    
    @Override
    protected void init() {
        super.init();
        
        int centerX = this.width / 2;
        int startY = this.height / 2 - 70;
        
        // Opacity slider (0-100%)
        this.opacitySlider = new SliderWidget(
            centerX - 150, startY, 300, 20,
            Text.literal("Opacity: " + (int)(config.opacity * 100) + "%"),
            config.opacity
        ) {
            @Override
            protected void updateMessage() {
                this.setMessage(Text.literal("Opacity: " + (int)(this.value * 100) + "%"));
            }
            
            @Override
            protected void applyValue() {
                config.opacity = this.value;
            }
        };
        this.addDrawableChild(this.opacitySlider);
        
        // Width slider (200-600)
        this.widthSlider = new SliderWidget(
            centerX - 150, startY + 30, 300, 20,
            Text.literal("Width: " + config.compassWidth),
            (config.compassWidth - 200) / 400.0
        ) {
            @Override
            protected void updateMessage() {
                int width = 200 + (int)(this.value * 400);
                this.setMessage(Text.literal("Width: " + width));
            }
            
            @Override
            protected void applyValue() {
                config.compassWidth = 200 + (int)(this.value * 400);
            }
        };
        this.addDrawableChild(this.widthSlider);
        
        // Height slider (30-80)
        this.heightSlider = new SliderWidget(
            centerX - 150, startY + 60, 300, 20,
            Text.literal("Height: " + config.compassHeight),
            (config.compassHeight - 30) / 50.0
        ) {
            @Override
            protected void updateMessage() {
                int height = 30 + (int)(this.value * 50);
                this.setMessage(Text.literal("Height: " + height));
            }
            
            @Override
            protected void applyValue() {
                config.compassHeight = 30 + (int)(this.value * 50);
            }
        };
        this.addDrawableChild(this.heightSlider);
        
        // Scale slider (0.5-2.0)
        this.scaleSlider = new SliderWidget(
            centerX - 150, startY + 90, 300, 20,
            Text.literal("Scale: " + String.format("%.1fx", config.scale)),
            (config.scale - 0.5) / 1.5
        ) {
            @Override
            protected void updateMessage() {
                float scale = 0.5f + (float)(this.value * 1.5);
                this.setMessage(Text.literal("Scale: " + String.format("%.1fx", scale)));
            }
            
            @Override
            protected void applyValue() {
                config.scale = 0.5f + (float)(this.value * 1.5);
            }
        };
        this.addDrawableChild(this.scaleSlider);
        
        // Save button
        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("Save"),
            button -> {
                config.save();
                this.close();
            }
        ).dimensions(centerX - 155, startY + 130, 150, 20).build());
        
        // Cancel button
        this.addDrawableChild(ButtonWidget.builder(
            Text.literal("Cancel"),
            button -> this.close()
        ).dimensions(centerX + 5, startY + 130, 150, 20).build());
    }
    
    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        this.renderBackground(context);
        super.render(context, mouseX, mouseY, delta);
        
        // Title
        context.drawCenteredTextWithShadow(
            this.textRenderer,
            this.title,
            this.width / 2,
            20,
            0xFFFFFF
        );
    }
    
    @Override
    public void close() {
        if (this.client != null) {
            this.client.setScreen(this.parent);
        }
    }
    
    @Override
    public boolean shouldPause() {
        return true;
    }
}
