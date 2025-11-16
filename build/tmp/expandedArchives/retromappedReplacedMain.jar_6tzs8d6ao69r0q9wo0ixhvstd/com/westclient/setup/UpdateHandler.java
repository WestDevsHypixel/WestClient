package com.westclient.setup;

import com.westclient.WestClientMod;
import com.westclient.setup.ui.SetupGuiScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;

@SideOnly(Side.CLIENT)
public class UpdateHandler {
    private static boolean hasChecked = false;
    private static boolean isChecking = false;
    
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        
        // Only check once when player is available
        if (hasChecked || isChecking) {
            return;
        }
        
        if (Minecraft.func_71410_x().field_71439_g == null) {
            return;
        }
        
        hasChecked = true;
        checkForUpdates();
    }
    
    private void checkForUpdates() {
        // Load settings from config
        boolean checkForUpdates = loadCheckForUpdatesSetting();
        boolean autoUpdates = loadAutoUpdatesSetting();
        int modVersionsDropdown = loadModVersionsDropdownSetting();
        
        if (!checkForUpdates) {
            return; // Don't check if disabled
        }
        
        // Determine if we should check pre-releases (beta) or full releases
        // modVersionsDropdown: 0 = Beta, 1 = Full Release
        boolean checkPreRelease = (modVersionsDropdown == 0);
        
        // Run update check in a separate thread to avoid blocking
        new Thread(() -> {
            isChecking = true;
            SetupGuiScreen.setUpdateStatus(SetupGuiScreen.UpdateStatus.CHECKING);
            try {
                UpdateChecker.UpdateInfo updateInfo = UpdateChecker.checkForUpdates(
                    WestClientMod.VERSION, 
                    checkPreRelease
                );
                
                if (updateInfo.available) {
                    // Update is available
                    SetupGuiScreen.setUpdateStatus(SetupGuiScreen.UpdateStatus.OUT_OF_DATE);
                    SetupGuiScreen.setLatestAvailableVersion(updateInfo.version);
                    
                    // Notify player
                    UpdateChecker.notifyUpdateAvailable(updateInfo.version, updateInfo.isPreRelease);
                    
                    // Auto-download if enabled
                    if (autoUpdates) {
                        SetupGuiScreen.setUpdateStatus(SetupGuiScreen.UpdateStatus.DOWNLOADING);
                        boolean success = UpdateChecker.downloadUpdate(updateInfo.downloadUrl);
                        if (success) {
                            SetupGuiScreen.setUpdateStatus(SetupGuiScreen.UpdateStatus.DOWNLOADED);
                            if (Minecraft.getMinecraft().thePlayer != null) {
                                Minecraft.getMinecraft().thePlayer.addChatMessage(new ChatComponentText(
                                    EnumChatFormatting.GOLD + "[WestClient] " + EnumChatFormatting.GREEN + 
                                    "Update downloaded successfully. Please restart Minecraft to apply the update."
                                ));
                            }
                        } else {
                            SetupGuiScreen.setUpdateStatus(SetupGuiScreen.UpdateStatus.OUT_OF_DATE);
                            if (Minecraft.getMinecraft().thePlayer != null) {
                                Minecraft.getMinecraft().thePlayer.addChatMessage(new ChatComponentText(
                                    EnumChatFormatting.GOLD + "[WestClient] " + EnumChatFormatting.RED + 
                                    "Failed to download update. Please download manually from GitHub."
                                ));
                            }
                        }
                    }
                } else {
                    // No update available - mod is up to date
                    SetupGuiScreen.setUpdateStatus(SetupGuiScreen.UpdateStatus.UP_TO_DATE);
                }
            } catch (Exception e) {
                System.err.println("[WestClient] Error during update check: " + e.getMessage());
                e.printStackTrace();
                SetupGuiScreen.setUpdateStatus(SetupGuiScreen.UpdateStatus.UNKNOWN);
            } finally {
                isChecking = false;
            }
        }).start();
    }
    
    private boolean loadCheckForUpdatesSetting() {
        File mcDir = Minecraft.func_71410_x().field_71412_D;
        File configDir = new File(mcDir, "config");
        File westClientDir = new File(configDir, "WestClient");
        File aboutDir = new File(westClientDir, "About");
        File configFile = new File(aboutDir, "config.properties");
        
        if (!configFile.exists()) {
            return false; // Default to false
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(configFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("=", 2);
                if (parts.length == 2 && parts[0].trim().equals("checkForUpdates")) {
                    return Boolean.parseBoolean(parts[1].trim());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    private boolean loadAutoUpdatesSetting() {
        File mcDir = Minecraft.func_71410_x().field_71412_D;
        File configDir = new File(mcDir, "config");
        File westClientDir = new File(configDir, "WestClient");
        File aboutDir = new File(westClientDir, "About");
        File configFile = new File(aboutDir, "config.properties");
        
        if (!configFile.exists()) {
            return false; // Default to false
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(configFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("=", 2);
                if (parts.length == 2 && parts[0].trim().equals("autoUpdates")) {
                    return Boolean.parseBoolean(parts[1].trim());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return false;
    }
    
    private int loadModVersionsDropdownSetting() {
        File mcDir = Minecraft.func_71410_x().field_71412_D;
        File configDir = new File(mcDir, "config");
        File westClientDir = new File(configDir, "WestClient");
        File aboutDir = new File(westClientDir, "About");
        File configFile = new File(aboutDir, "config.properties");
        
        if (!configFile.exists()) {
            return 1; // Default to Full Release
        }
        
        try (BufferedReader reader = new BufferedReader(new FileReader(configFile))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                String[] parts = line.split("=", 2);
                if (parts.length == 2 && parts[0].trim().equals("modVersionsDropdown")) {
                    return Integer.parseInt(parts[1].trim());
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        return 1; // Default to Full Release
    }
}

