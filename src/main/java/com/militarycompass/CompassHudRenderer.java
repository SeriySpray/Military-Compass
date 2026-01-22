package com.militarycompass;

import com.militarycompass.config.CompassConfig;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;

public class CompassHudRenderer implements HudRenderCallback {
    
    @Override
    public void onHudRender(DrawContext drawContext, float tickDelta) {
        MinecraftClient client = MinecraftClient.getInstance();
        CompassConfig config = CompassConfig.getInstance();
        
        if (client.player == null || client.options.hudHidden || !config.enabled) {
            return;
        }
        
        PlayerEntity player = client.player;
        int screenWidth = client.getWindow().getScaledWidth();
        int screenHeight = client.getWindow().getScaledHeight();
        
        // Get player's yaw (rotation)
        float yaw = MathHelper.wrapDegrees(player.getYaw());
        
        // Calculate scaled dimensions
        int scaledWidth = (int)(config.compassWidth * config.scale);
        int scaledHeight = (int)(config.compassHeight * config.scale);
        
        // Calculate compass position (centered at top)
        int compassX = (screenWidth - scaledWidth) / 2;
        int compassY = config.yOffset;
        
        // Render the compass with scaling
        renderCompass(drawContext, compassX, compassY, yaw, tickDelta, config);
    }
    
    private void renderCompass(DrawContext drawContext, int x, int y, float yaw, float tickDelta, CompassConfig config) {
        MatrixStack matrices = drawContext.getMatrices();
        matrices.push();
        
        // Apply scale transformation
        float scale = config.scale;
        matrices.translate(x, y, 0);
        matrices.scale(scale, scale, 1.0f);
        matrices.translate(-x / scale, -y / scale, 0);
        
        // Convert yaw to compass bearing (0-360)
        float bearing = (yaw + 180) % 360;
        if (bearing < 0) bearing += 360;
        
        // Calculate scaled position
        int scaledX = (int)(x / scale);
        int scaledY = (int)(y / scale);
        
        // Render compass directions
        renderCompassStrip(drawContext, scaledX, scaledY, bearing, config);
        
        // Draw center indicator (triangle pointing down)
        int centerX = scaledX + config.compassWidth / 2;
        drawCenterIndicator(drawContext, centerX, scaledY, config);
        
        // Draw bearing number at center
        if (config.showBearing) {
            String bearingText = String.format("%.0f°", bearing);
            int textWidth = MinecraftClient.getInstance().textRenderer.getWidth(bearingText);
            int alpha = (int)(config.opacity * 255);
            int textColor = (alpha << 24) | 0x00FFFFFF;
            drawContext.drawText(MinecraftClient.getInstance().textRenderer, bearingText, 
                centerX - textWidth / 2, scaledY + config.compassHeight - 10, textColor, true);
        }
        
        matrices.pop();
    }
    
    private void renderCompassStrip(DrawContext drawContext, int x, int y, float bearing, CompassConfig config) {
        // Direction labels
        String[] directions = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        int[] directionAngles = {0, 45, 90, 135, 180, 225, 270, 315};
        
        int centerX = x + config.compassWidth / 2;
        int compassY = y + 15;
        
        // Degrees per pixel
        float degreesPerPixel = config.degreesPerPixel;
        
        for (int i = 0; i < directions.length; i++) {
            float dirAngle = directionAngles[i];
            
            // Calculate position on compass strip
            float angleDiff = dirAngle - bearing;
            
            // Normalize angle difference to -180 to 180
            while (angleDiff > 180) angleDiff -= 360;
            while (angleDiff < -180) angleDiff += 360;
            
            // Calculate screen position
            int dirX = centerX + (int)(angleDiff / degreesPerPixel);
            
            // Only draw if within visible range
            if (dirX >= x + 20 && dirX <= x + config.compassWidth - 20) {
                // Get opacity from config
                int alpha = (int)(config.opacity * 255);
                
                // Draw direction marker
                int markerColor = (alpha << 24) | 0x00FFFFFF;
                drawContext.fill(dirX - 1, compassY - 7, dirX + 1, compassY + 7, markerColor);
                
                // Draw direction label
                String dir = directions[i];
                int textWidth = MinecraftClient.getInstance().textRenderer.getWidth(dir);
                
                // Highlight main directions (N, E, S, W) with opacity
                int baseColor = (directionAngles[i] % 90 == 0) ? 0xFF4444 : 0xFFFFFF;
                int color = (alpha << 24) | baseColor;
                
                drawContext.drawText(MinecraftClient.getInstance().textRenderer, dir, 
                    dirX - textWidth / 2, compassY - 18, color, true);
            }
        }
        
        // Draw tick marks every 15 degrees
        for (int angle = 0; angle < 360; angle += 15) {
            float angleDiff = angle - bearing;
            
            while (angleDiff > 180) angleDiff -= 360;
            while (angleDiff < -180) angleDiff += 360;
            
            int tickX = centerX + (int)(angleDiff / degreesPerPixel);
            
            if (tickX >= x + 20 && tickX <= x + config.compassWidth - 20) {
                // Skip main direction markers
                boolean isMainDirection = false;
                for (int dirAngle : new int[]{0, 45, 90, 135, 180, 225, 270, 315}) {
                    if (angle == dirAngle) {
                        isMainDirection = true;
                        break;
                    }
                }
                
                if (!isMainDirection) {
                    int alpha = (int)(config.opacity * 255);
                    int tickColor = (alpha << 24) | 0x00808080;
                    int tickHeight = (angle % 30 == 0) ? 4 : 2;
                    drawContext.fill(tickX, compassY - tickHeight, tickX + 1, compassY + tickHeight, tickColor);
                }
            }
        }
    }
    
    private void drawCenterIndicator(DrawContext drawContext, int centerX, int y, CompassConfig config) {
        // Draw a red triangle pointing down at the center top
        int triangleY = y + 2;
        int triangleSize = 6;
        
        // Apply opacity
        int alpha = (int)(config.opacity * 255);
        int redColor = (alpha << 24) | 0x00FF0000;
        
        // Simple triangle using lines
        drawContext.fill(centerX - triangleSize, triangleY, centerX + triangleSize, triangleY + 1, redColor);
        drawContext.fill(centerX - triangleSize + 1, triangleY + 1, centerX + triangleSize - 1, triangleY + 2, redColor);
        drawContext.fill(centerX - triangleSize + 2, triangleY + 2, centerX + triangleSize - 2, triangleY + 3, redColor);
        drawContext.fill(centerX - triangleSize + 3, triangleY + 3, centerX + triangleSize - 3, triangleY + 4, redColor);
        drawContext.fill(centerX - triangleSize + 4, triangleY + 4, centerX + triangleSize - 4, triangleY + 5, redColor);
        
        // Draw center line from top to bearing text
        drawContext.fill(centerX - 1, y + 1, centerX + 1, y + config.compassHeight - 12, redColor);
    }
}
