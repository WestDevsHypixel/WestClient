package com.westclient.setup;

import com.westclient.setup.ui.SetupGuiScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

@SideOnly(Side.CLIENT)
public class EscapeMenuHandler {
    
    private static boolean isEscapeMenuButtonEnabled() {
        File mcDir = Minecraft.func_71410_x().field_71412_D;
        File configDir = new File(mcDir, "config");
        File westClientDir = new File(configDir, "WestClient");
        File aboutDir = new File(westClientDir, "About");
        File configFile = new File(aboutDir, "config.properties");
        
        if (!configFile.exists()) {
            return false;
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(configFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("=", 2);
                if (parts.length == 2 && parts[0].trim().equals("escapeMenuButton")) {
                    return Boolean.parseBoolean(parts[1].trim());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    @SubscribeEvent
    public void onGuiInit(GuiScreenEvent.InitGuiEvent.Post event) {
        GuiScreen gui = event.gui;
        if (gui instanceof GuiIngameMenu) {
            if (!isEscapeMenuButtonEnabled()) {
                return;
            }
            
            // Find the Options button to position our button next to it
            GuiButton optionsButton = null;
            for (GuiButton button : event.buttonList) {
                // In Minecraft 1.8.9, Options button is typically button id 0
                // But we'll search for it by checking button positions or IDs
                // Options is usually the first button, but let's be safe and find it
                if (button.field_146127_k == 0 || (button.field_146126_j != null && button.field_146126_j.equals("Options"))) {
                    optionsButton = button;
                    break;
                }
            }
            
            if (optionsButton != null) {
                // Add WestClient button to the left of Options button
                // Button IDs in GuiIngameMenu: 0=Options, 1=Mods, 2=Shaders, 3=Quit
                // We'll use ID 100 to avoid conflicts
                int westClientButtonId = 100;
                int buttonWidth = 98;
                int buttonHeight = 20;
                // Place it to the left of Options button with a small gap
                int buttonX = optionsButton.field_146128_h - buttonWidth - 4;
                int buttonY = optionsButton.field_146129_i; // Same Y position as Options
                
                // Check if button already exists to avoid duplicates
                boolean buttonExists = false;
                for (GuiButton btn : event.buttonList) {
                    if (btn.field_146127_k == westClientButtonId) {
                        buttonExists = true;
                        break;
                    }
                }
                
                if (!buttonExists) {
                    GuiButton westClientButton = new GuiButton(westClientButtonId, buttonX, buttonY, buttonWidth, buttonHeight, "WestClient");
                    event.buttonList.add(westClientButton);
                }
            }
        }
    }
    
    @SubscribeEvent
    public void onGuiActionPerformed(GuiScreenEvent.ActionPerformedEvent event) {
        if (event.gui instanceof GuiIngameMenu && event.button.field_146127_k == 100) {
            // Open WestClient setup GUI
            Minecraft.func_71410_x().func_147108_a(new SetupGuiScreen());
        }
    }
}

