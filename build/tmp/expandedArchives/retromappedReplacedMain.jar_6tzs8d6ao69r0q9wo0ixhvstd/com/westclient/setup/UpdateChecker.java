package com.westclient.setup;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.Comparator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class UpdateChecker {
    private static final String GITHUB_API_URL = "https://api.github.com/repos/WestDevsHypixel/WestClient/releases";
    private static final String GITHUB_RELEASES_URL = "https://github.com/WestDevsHypixel/WestClient/releases";
    
    private static boolean updateAvailable = false;
    private static String latestVersion = null;
    private static String downloadUrl = null;
    private static boolean isPreRelease = false;
    
    public static class UpdateInfo {
        public final boolean available;
        public final String version;
        public final String downloadUrl;
        public final boolean isPreRelease;
        
        public UpdateInfo(boolean available, String version, String downloadUrl, boolean isPreRelease) {
            this.available = available;
            this.version = version;
            this.downloadUrl = downloadUrl;
            this.isPreRelease = isPreRelease;
        }
    }
    
    /**
     * Check for updates from GitHub
     * @param currentVersion Current mod version (e.g., "1.0.0-mc1.8.9")
     * @param checkPreRelease If true, check pre-releases (beta), if false, only check full releases
     * @return UpdateInfo with update status
     */
    public static UpdateInfo checkForUpdates(String currentVersion, boolean checkPreRelease) {
        try {
            URL url = new URL(GITHUB_API_URL);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setRequestMethod("GET");
            connection.setRequestProperty("Accept", "application/vnd.github.v3+json");
            connection.setConnectTimeout(5000);
            connection.setReadTimeout(5000);
            
            int responseCode = connection.getResponseCode();
            if (responseCode != 200) {
                System.err.println("[WestClient] Failed to check for updates: HTTP " + responseCode);
                return new UpdateInfo(false, null, null, false);
            }
            
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();
            
            JsonParser parser = new JsonParser();
            JsonArray releases = parser.parse(response.toString()).getAsJsonArray();
            
            // Find the latest release matching our criteria
            for (JsonElement element : releases) {
                JsonObject release = element.getAsJsonObject();
                boolean isPrerelease = release.get("prerelease").getAsBoolean();
                
                // Skip if we don't want pre-releases and this is a pre-release
                if (!checkPreRelease && isPrerelease) {
                    continue;
                }
                
                // Skip if we want pre-releases but this is not a pre-release
                if (checkPreRelease && !isPrerelease) {
                    continue;
                }
                
                String tagName = release.get("tag_name").getAsString();
                String version = extractVersion(tagName);
                
                if (version == null) {
                    continue;
                }
                
                // Check if this version is newer than current
                if (isNewerVersion(version, currentVersion)) {
                    // Find the JAR asset
                    JsonArray assets = release.getAsJsonArray("assets");
                    for (JsonElement assetElement : assets) {
                        JsonObject asset = assetElement.getAsJsonObject();
                        String assetName = asset.get("name").getAsString();
                        if (assetName.endsWith(".jar") && !assetName.contains("sources") && !assetName.contains("dev")) {
                            String downloadUrl = asset.get("browser_download_url").getAsString();
                            updateAvailable = true;
                            latestVersion = version;
                            UpdateChecker.downloadUrl = downloadUrl;
                            UpdateChecker.isPreRelease = isPrerelease;
                            return new UpdateInfo(true, version, downloadUrl, isPrerelease);
                        }
                    }
                }
            }
            
            return new UpdateInfo(false, null, null, false);
            
        } catch (Exception e) {
            System.err.println("[WestClient] Error checking for updates: " + e.getMessage());
            e.printStackTrace();
            return new UpdateInfo(false, null, null, false);
        }
    }
    
    /**
     * Extract version from tag name (e.g., "v1.0.0-mc1.8.9" -> "1.0.0-mc1.8.9")
     */
    private static String extractVersion(String tagName) {
        // Remove "v" prefix if present
        if (tagName.startsWith("v")) {
            tagName = tagName.substring(1);
        }
        // Match version pattern like "1.0.0-mc1.8.9"
        Pattern pattern = Pattern.compile("(\\d+\\.\\d+\\.\\d+(-mc\\d+\\.\\d+\\.\\d+)?)");
        Matcher matcher = pattern.matcher(tagName);
        if (matcher.find()) {
            return matcher.group(1);
        }
        return tagName;
    }
    
    /**
     * Compare two version strings to see if newVersion is newer than currentVersion
     */
    private static boolean isNewerVersion(String newVersion, String currentVersion) {
        try {
            // Extract version numbers (e.g., "1.0.0-mc1.8.9" -> "1.0.0")
            String newVer = newVersion.split("-")[0];
            String currentVer = currentVersion.split("-")[0];
            
            String[] newParts = newVer.split("\\.");
            String[] currentParts = currentVer.split("\\.");
            
            int maxLength = Math.max(newParts.length, currentParts.length);
            for (int i = 0; i < maxLength; i++) {
                int newPart = i < newParts.length ? Integer.parseInt(newParts[i]) : 0;
                int currentPart = i < currentParts.length ? Integer.parseInt(currentParts[i]) : 0;
                
                if (newPart > currentPart) {
                    return true;
                } else if (newPart < currentPart) {
                    return false;
                }
            }
            
            return false; // Versions are equal
        } catch (Exception e) {
            System.err.println("[WestClient] Error comparing versions: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Download and replace the mod JAR file
     */
    public static boolean downloadUpdate(String downloadUrl) {
        try {
            File modsDir = new File(Minecraft.func_71410_x().field_71412_D, "mods");
            if (!modsDir.exists()) {
                modsDir.mkdirs();
            }
            
            // Find current mod JAR
            File currentModJar = null;
            File[] modFiles = modsDir.listFiles((dir, name) -> name.startsWith("WestClient") && name.endsWith(".jar"));
            if (modFiles != null && modFiles.length > 0) {
                currentModJar = modFiles[0];
            }
            
            if (currentModJar == null) {
                System.err.println("[WestClient] Could not find current mod JAR file");
                return false;
            }
            
            // Download new version
            URL url = new URL(downloadUrl);
            HttpURLConnection connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(10000);
            connection.setReadTimeout(30000);
            
            int responseCode = connection.getResponseCode();
            if (responseCode != 200) {
                System.err.println("[WestClient] Failed to download update: HTTP " + responseCode);
                return false;
            }
            
            // Create temporary file for new version
            File tempFile = new File(modsDir, currentModJar.getName() + ".tmp");
            
            try (InputStream in = connection.getInputStream();
                 FileOutputStream out = new FileOutputStream(tempFile)) {
                
                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = in.read(buffer)) != -1) {
                    out.write(buffer, 0, bytesRead);
                }
            }
            
            // Backup old file
            File backupFile = new File(modsDir, currentModJar.getName() + ".backup");
            if (backupFile.exists()) {
                backupFile.delete();
            }
            Files.copy(currentModJar.toPath(), backupFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            
            // Replace old file with new one
            Files.copy(tempFile.toPath(), currentModJar.toPath(), StandardCopyOption.REPLACE_EXISTING);
            tempFile.delete();
            
            System.out.println("[WestClient] Update downloaded successfully. Please restart Minecraft to apply the update.");
            return true;
            
        } catch (Exception e) {
            System.err.println("[WestClient] Error downloading update: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    /**
     * Send update notification to chat
     */
    public static void notifyUpdateAvailable(String version, boolean isPreRelease) {
        if (Minecraft.func_71410_x().field_71439_g != null) {
            Minecraft.func_71410_x().field_71439_g.func_145747_a(new ChatComponentText(
                EnumChatFormatting.GOLD + "[WestClient] " + EnumChatFormatting.GREEN + "Update available: " + 
                EnumChatFormatting.YELLOW + version + (isPreRelease ? " (Beta)" : "") + 
                EnumChatFormatting.RESET + " - Restart Minecraft to update"
            ));
        }
    }
}


