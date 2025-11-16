package com.westclient.setup.ui;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;
import com.westclient.setup.ThemesConfig;
import com.westclient.WestClientMod;

@SideOnly(Side.CLIENT)
public class SetupGuiScreen extends GuiScreen {

    // Theme colors (can be changed)
    private int PANEL_BG = 0xFF1A1A1A;  // Very dark grey background (secondary)
    private int PANEL_BORDER = 0xFF2A2A2A;  // Slightly lighter dark grey border (primary)
    private int ACCENT_COLOR = 0xFF535353;  // Accent color
    private static final int SCROLLBAR_BG = 0xFF0F0F0F;  // Very dark track
    private static final int SCROLLBAR_COLOR = 0xFF3A3A3A;  // Medium grey thumb
    private static final int SHADOW_OUTER_DARK = 0x80000000;  // Transparent black shadows
    private static final int SHADOW_OUTER_MEDIUM = 0x60000000;
    private static final int SHADOW_OUTER_LIGHT = 0x40000000;
    private static final int SHADOW_OUTER_LIGHT_COLOR = 0x40FFFFFF;  // Lighter shadow for top/left
    private static final int SHADOW_INNER_DARK = 0x80000000;  // Transparent
    private static final int SHADOW_INNER_LIGHT = 0x40000000;
    private static final int TEXT_PRIMARY = 0xFFE5E5E5;
    private static final int TEXT_MUTED = 0xFFAAAAAA;  // Muted grey
    private static final int TEXT_BASE = 0xFFFFFFFF;  // Pure white
    private static final int TEXT_ACTIVE = 0xFF00FFFF;  // Cyan for active (with underline)

    private final List<CategoryEntry> categories = new ArrayList<>();
    private int selectedCategory = 0;
    private String selectedSubCategory = "";
    private float openProgress = 0f;
    private String searchText = "";
    private boolean searchbarFocused = false;
    private boolean checkForUpdates = false;
    private boolean autoUpdates = false;
    private boolean escapeMenuButton = false;
    private int modVersionsDropdown = 0;
    private boolean modVersionsExpanded = false;
    private int themesDropdown = 0;
    private boolean themesExpanded = false;
    private int externalSoftwareDropdown = 0;
    private boolean externalSoftwareExpanded = false;
    private boolean creditsExpanded = false;
    private float scrollOffset = 0f;  // Use float for smooth scrolling
    private float targetScrollOffset = 0f;  // Target scroll position for smooth scrolling
    private float infoScrollOffset = 0f;  // Use float for smooth scrolling
    private float targetInfoScrollOffset = 0f;  // Target scroll position for smooth scrolling
    private float checkForUpdatesAnimationProgress = 0f;  // Animation progress for check for updates switch
    private float autoUpdatesAnimationProgress = 0f;  // Animation progress for auto updates switch
    private float escapeMenuButtonAnimationProgress = 0f;  // Animation progress for escape menu button switch
    private float showBazaarPricesAnimationProgress = 0f;  // Animation progress for show bazaar prices switch
    private float showAuctionHousePricesAnimationProgress = 0f;  // Animation progress for show auction house prices switch
    private long lastCheckForUpdatesToggleTime = 0;
    private long lastAutoUpdatesToggleTime = 0;
    private long lastEscapeMenuButtonToggleTime = 0;
    private long lastShowBazaarPricesToggleTime = 0;
    private long lastShowAuctionHousePricesToggleTime = 0;
    private boolean showBazaarPrices = false;
    private boolean showAuctionHousePrices = false;
    private List<CategoryEntry> filteredCategories = new ArrayList<>();  // Filtered categories based on search
    
    // Update status tracking
    private static UpdateStatus updateStatus = UpdateStatus.UNKNOWN;
    private static String latestAvailableVersion = null;
    
    public enum UpdateStatus {
        UNKNOWN,        // Haven't checked yet
        UP_TO_DATE,     // Mod is up to date
        OUT_OF_DATE,    // Update available
        CHECKING,       // Currently checking for updates
        DOWNLOADING,    // Currently downloading update
        DOWNLOADED      // Update downloaded, restart required
    }
    
    /**
     * Get the current update status
     */
    public static UpdateStatus getUpdateStatus() {
        return updateStatus;
    }
    
    /**
     * Set the update status
     */
    public static void setUpdateStatus(UpdateStatus status) {
        updateStatus = status;
    }
    
    /**
     * Set the latest available version
     */
    public static void setLatestAvailableVersion(String version) {
        latestAvailableVersion = version;
    }
    
    /**
     * Get the latest available version
     */
    public static String getLatestAvailableVersion() {
        return latestAvailableVersion;
    }
    
    // Custom theme colors
    private String customPrimaryColor = "2a2a2a";
    private String customSecondaryColor = "1a1a1a";
    private String customAccentColor = "535353";
    private boolean customThemePrimaryFocused = false;
    private boolean customThemeSecondaryFocused = false;
    private boolean customThemeAccentFocused = false;
    
    // Active default theme name
    private String activeDefaultThemeName = "Grey Default";
    
    // Base UI dimensions (for reference, used for responsive scaling)
    private static final int BASE_CATEGORY_WIDTH = 200;
    private static final int BASE_INFO_WIDTH = 360;
    private static final int BASE_GAP = 30;
    private static final int BASE_BORDER_THICKNESS = 12;
    private static final int BASE_TOP_BORDER_THICKNESS = 40;
    private static final int BASE_FULL_HEIGHT_OFFSET = 140;
    private static final int BASE_BOX_WIDTH = 360;  // Base width for UI boxes
    
    // Minimum screen width/height to trigger scaling
    private static final int MIN_SCREEN_WIDTH = 800;
    private static final int MIN_SCREEN_HEIGHT = 600;
    
    // Minimum margins from screen edges
    private static final int MIN_MARGIN = 20;
    
    // Get scale factor based on screen size (only scale down if screen is smaller)
    private float getScaleFactor() {
        // Only scale if screen is smaller than base size
        if (field_146294_l >= MIN_SCREEN_WIDTH && field_146295_m >= MIN_SCREEN_HEIGHT) {
            return 1.0f;  // No scaling needed
        }
        // Scale based on the smaller dimension
        float widthScale = (float) field_146294_l / MIN_SCREEN_WIDTH;
        float heightScale = (float) field_146295_m / MIN_SCREEN_HEIGHT;
        float scale = Math.min(widthScale, heightScale);
        // Don't scale below 0.7x to keep UI usable
        return Math.max(0.7f, scale);
    }
    
    // Get scaled category width
    private int getCategoryWidth() {
        return (int) (BASE_CATEGORY_WIDTH * getScaleFactor());
    }
    
    // Get scaled info width
    private int getInfoWidth() {
        return (int) (BASE_INFO_WIDTH * getScaleFactor());
    }
    
    // Get scaled gap
    private int getGap() {
        return (int) (BASE_GAP * getScaleFactor());
    }
    
    // Get scaled border thickness
    private int getBorderThickness() {
        return (int) (BASE_BORDER_THICKNESS * getScaleFactor());
    }
    
    // Get scaled top border thickness
    private int getTopBorderThickness() {
        return (int) (BASE_TOP_BORDER_THICKNESS * getScaleFactor());
    }
    
    // Get scaled full height offset
    private int getFullHeightOffset() {
        return (int) (BASE_FULL_HEIGHT_OFFSET * getScaleFactor());
    }
    
    // Get scaled box width (for UI elements inside panels)
    private int getBoxWidth(int panelWidth) {
        int baseBoxWidth = (int) (BASE_BOX_WIDTH * getScaleFactor());
        // Ensure box fits with padding (20px on each side) and scrollbar (11px)
        int maxBoxWidth = panelWidth - 20 - 11;
        return Math.min(baseBoxWidth, maxBoxWidth);
    }
    
    // Scale a value (only for main layout elements, not small details)
    private int scale(int value) {
        // Only scale values larger than 5px (don't scale small details like shadows)
        if (value <= 5) {
            return value;
        }
        return (int) (value * getScaleFactor());
    }

    @Override
    public void func_73866_w_() {
        Keyboard.enableRepeatEvents(true);
        openProgress = 0f;
        if (categories.isEmpty()) {
            initCategories();
        }
        filteredCategories = new ArrayList<>(categories);  // Initialize filtered list
        // Filter categories based on current search text (restore filter when game is minimized/restored)
        filterCategories();
        // Initialize target scroll offsets to match current scroll offsets
        targetScrollOffset = scrollOffset;
        targetInfoScrollOffset = infoScrollOffset;
        // Load config on GUI initialization
        loadConfig();
        // Load active default theme from themes config
        activeDefaultThemeName = ThemesConfig.loadActiveDefaultTheme(getConfigDir());
        // Apply theme after loading config
        applyTheme();
    }

    @Override
    public void func_146281_b() {
        Keyboard.enableRepeatEvents(false);
    }

    private void initCategories() {
        categories.add(new CategoryEntry("About"));
        categories.add(new CategoryEntry("GUI"));
        categories.add(new CategoryEntry("General"));
        categories.add(new CategoryEntry("Miscellaneous"));
        categories.add(new CategoryEntry("Garden"));
        categories.add(new CategoryEntry("Fishing"));
        categories.add(new CategoryEntry("Foraging"));
        categories.add(new CategoryEntry("Mining"));
        categories.add(new CategoryEntry("Hunting"));
        categories.add(new CategoryEntry("Combat"));
        categories.add(new CategoryEntry("Slayer", Arrays.asList("Enderman", "Blaze", "Vampire")));
        categories.add(new CategoryEntry("Crimson Isle"));
        categories.add(new CategoryEntry("The Rift"));
        categories.add(new CategoryEntry("Kuudra"));
        categories.add(new CategoryEntry("Dungeons"));
        categories.add(new CategoryEntry("Events", Arrays.asList("Diana")));
        categories.add(new CategoryEntry("Inventory", Arrays.asList("Bazaar", "Auction House")));
        categories.add(new CategoryEntry("Chat"));
        categories.add(new CategoryEntry("Dev"));
        categories.add(new CategoryEntry("Notifications"));
    }

    @Override
    public void func_73863_a(int mouseX, int mouseY, float partialTicks) {
        // Ultra-smooth scrolling interpolation with exponential easing
        float scrollSpeed = 0.15f;  // Slower speed for smoother scrolling (0.15 = very smooth)
        // Category panel smooth scrolling with exponential easing
        float scrollDiff = targetScrollOffset - scrollOffset;
        if (Math.abs(scrollDiff) > 0.01f) {
            // Exponential smoothing for ultra-smooth feel
            scrollOffset += scrollDiff * scrollSpeed;
        } else {
            scrollOffset = targetScrollOffset;
        }
        // Info panel smooth scrolling with exponential easing
        float infoScrollDiff = targetInfoScrollOffset - infoScrollOffset;
        if (Math.abs(infoScrollDiff) > 0.01f) {
            // Exponential smoothing for ultra-smooth feel
            infoScrollOffset += infoScrollDiff * scrollSpeed;
        } else {
            infoScrollOffset = targetInfoScrollOffset;
        }
        
        openProgress = Math.min(1f, openProgress + 0.04f);
        drawCategoryPanel(mouseX, mouseY);
        drawInfoPanel(mouseX, mouseY);
        super.func_73863_a(mouseX, mouseY, partialTicks);
    }

    private void drawCategoryPanel(int mouseX, int mouseY) {
        int borderThickness = getBorderThickness();
        int topBorderThickness = getTopBorderThickness();
        int categoryWidth = getCategoryWidth();
        int infoWidth = getInfoWidth();
        int gap = getGap();
        int totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        // Add minimum margins to prevent UI from touching screen edges
        int margin = Math.max(MIN_MARGIN, (int)(MIN_MARGIN * getScaleFactor()));
        int maxWidth = field_146294_l - (margin * 2);
        // If UI is too wide, scale it down
        if (totalWidth > maxWidth) {
            float scale = (float)maxWidth / totalWidth;
            categoryWidth = (int)(categoryWidth * scale);
            infoWidth = (int)(infoWidth * scale);
            gap = (int)(gap * scale);
            totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        }
        int baseX = Math.max(margin, (field_146294_l - totalWidth) / 2);

        int panelWidth = categoryWidth;
        int fullHeight = field_146295_m - getFullHeightOffset();
        int minPanelHeight = scale(40);
        int panelHeight = Math.max(minPanelHeight, (int) (fullHeight * Math.max(0.05f, openProgress))) - borderThickness - topBorderThickness;
        // Center horizontally: account for border on left side
        int panelX = baseX + borderThickness;
        // Center vertically: account for top border extending upward
        int totalPanelHeight = panelHeight + borderThickness + topBorderThickness;
        int panelY = (field_146295_m - totalPanelHeight) / 2 + topBorderThickness;

        drawPanel(panelX, panelY, panelWidth, panelHeight, borderThickness, topBorderThickness, true, true, true, true);
        
        FontRenderer fr = field_146289_q;
        String header = "Categories";
        // Draw title in top border (centered vertically in top border)
        fr.func_78276_b(header, panelX + (panelWidth - fr.func_78256_a(header)) / 2, panelY - topBorderThickness + (topBorderThickness - 8) / 2, TEXT_MUTED);

        // Calculate content area (adjusted for thicker top border)
        int contentPadding = 10;
        int contentTop = panelY + contentPadding;
        int contentBottom = panelY + panelHeight - contentPadding;
        int contentHeight = contentBottom - contentTop;
        
        // Calculate total content height (use filtered list if searching)
        int rowHeight = 20;
        List<CategoryEntry> categoriesToCalculate = searchText.isEmpty() ? categories : filteredCategories;
        int totalContentHeight = 0;
        for (CategoryEntry entry : categoriesToCalculate) {
            totalContentHeight += rowHeight;
            if (entry.expanded && entry.hasChildren()) {
                totalContentHeight += entry.children.size() * rowHeight;
            }
        }
        
        // Calculate ORIGINAL unfiltered content height for scrollbar thumb (always use original, not filtered)
        // Always calculate from ALL categories, regardless of filtering
        int originalTotalContentHeight = 0;
        for (CategoryEntry entry : categories) {
            originalTotalContentHeight += rowHeight;
            // Always include children in original calculation (use expanded state, but count all children)
            if (entry.hasChildren()) {
                originalTotalContentHeight += entry.children.size() * rowHeight;
            }
        }
        // Ensure minimum height to prevent tiny scrollbar
        if (originalTotalContentHeight == 0) {
            originalTotalContentHeight = contentHeight;  // Fallback to content height if somehow empty
        }
        
        // Update scroll offset bounds (for smooth scrolling, clamp target instead)
        // Reset scroll if filtered content is smaller than current scroll position
        int maxScroll = Math.max(0, totalContentHeight - contentHeight);
        if (targetScrollOffset > maxScroll) {
            targetScrollOffset = maxScroll;
        }
        if (scrollOffset > maxScroll) {
            scrollOffset = maxScroll;
        }
        targetScrollOffset = Math.max(0, Math.min(targetScrollOffset, maxScroll));
        scrollOffset = Math.max(0f, Math.min(scrollOffset, maxScroll));
        
        // Draw scrollbar with dark grey outline
        int trackX = panelX + 8;  // Moved slightly left
        int trackTop = contentTop;
        int trackBottom = contentBottom;
        
        // Always draw scrollbar track
        // Draw outline around track background (use theme border color)
        Gui.func_73734_a(trackX - 1, trackTop - 1, trackX + 4, trackTop, PANEL_BORDER);
        Gui.func_73734_a(trackX - 1, trackBottom, trackX + 4, trackBottom + 1, PANEL_BORDER);
        Gui.func_73734_a(trackX - 1, trackTop, trackX, trackBottom, PANEL_BORDER);
        Gui.func_73734_a(trackX + 3, trackTop, trackX + 4, trackBottom, PANEL_BORDER);
        
        // Draw scrollbar track background (use theme color)
        Gui.func_73734_a(trackX, trackTop, trackX + 3, trackBottom, PANEL_BG);
        
        // Calculate thumb height and position based on FILTERED content (what searchbar shows)
        int trackHeight = trackBottom - trackTop;
        
        // Thumb height should be proportional to visible content vs FILTERED total content
        // Formula: thumbHeight = trackHeight * (contentHeight / totalContentHeight)
        // Use filtered totalContentHeight so scrollbar reflects what's actually shown
        int thumbHeight;
        if (totalContentHeight <= 0 || totalContentHeight <= contentHeight) {
            // No content or all filtered content fits, thumb fills entire track (full height)
            thumbHeight = trackHeight;
        } else {
            // Filtered content is scrollable, thumb size = trackHeight * (visible / filtered total)
            thumbHeight = (int) (trackHeight * ((float) contentHeight / totalContentHeight));
            // Ensure thumb has minimum size (at least 20px or 10% of track)
            int minThumbHeight = Math.max(20, (int) (trackHeight * 0.1f));
            thumbHeight = Math.max(minThumbHeight, thumbHeight);
            // Ensure thumb never exceeds track height
            thumbHeight = Math.min(thumbHeight, trackHeight);
        }
        
        // Calculate thumb position based on scroll position relative to FILTERED content
        // maxScroll is already calculated from filtered totalContentHeight
        float scrollRatio = maxScroll > 0 ? ((float) scrollOffset / maxScroll) : 0f;
        scrollRatio = Math.max(0f, Math.min(1f, scrollRatio));  // Clamp between 0 and 1
        int thumbTop = trackTop + (int) ((trackHeight - thumbHeight) * scrollRatio);
        
        // Draw thumb - use accent color
        Gui.func_73734_a(trackX, thumbTop, trackX + 3, thumbTop + thumbHeight, ACCENT_COLOR);

        // Enable scissor test to clip content to content area (inside borders) - same as info UI
        net.minecraft.client.renderer.GlStateManager.func_179094_E();
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        // Convert GUI coordinates to screen coordinates for scissor
        net.minecraft.client.gui.ScaledResolution scaledResolution = new net.minecraft.client.gui.ScaledResolution(field_146297_k);
        int scaleFactor = scaledResolution.func_78325_e();
        int displayHeight = field_146297_k.field_71440_d;
        // Content area bounds (inside borders) - account for scrollbar on left
        int scissorPadding = 10;
        int scissorLeft = (panelX + scissorPadding) * scaleFactor;
        int scissorTop = displayHeight - (contentBottom * scaleFactor);  // Convert to bottom-left origin
        int scissorWidth = (panelWidth - scissorPadding * 2) * scaleFactor;  // Content width
        int scissorHeight = contentHeight * scaleFactor;
        org.lwjgl.opengl.GL11.glScissor(scissorLeft, scissorTop, scissorWidth, scissorHeight);
        
        // Draw visible categories (use filtered list if searching)
        List<CategoryEntry> categoriesToDraw = searchText.isEmpty() ? categories : filteredCategories;
        int startY = contentTop - (int)scrollOffset;  // Start below top border, account for scroll
        int rowY = startY;
        
        for (int i = 0; i < categoriesToDraw.size(); i++) {
            CategoryEntry entry = categoriesToDraw.get(i);
            // Find original index for selection
            int originalIndex = categories.indexOf(entry);
            boolean selected = selectedSubCategory.isEmpty() && selectedCategory == originalIndex;
            
            // Check if this row is visible (allow partial visibility at top/bottom)
            if (rowY + rowHeight > contentTop && rowY < contentBottom) {
                int arrowX = panelX + 20;
                // Center arrow vertically in row (rowHeight = 20, center = 10) - moved up a tiny bit
                int arrowY = rowY + 8;  // Center of row, moved up 2px
                if (entry.hasChildren()) {
                    // Category UI: closed = right arrow, open = down arrow
                if (entry.expanded) {
                        drawArrowDown(arrowX, arrowY, 0xFFFFFFFF);  // Open = down arrow
                } else {
                        drawArrowRight(arrowX, arrowY, 0xFFFFFFFF);  // Closed = right arrow
                    }
                }
                // Always draw category text, including "About" - use explicit white color to ensure visibility
                int textX = panelX + 15;
                int textAvailableWidth = panelWidth - 25;
                int textWidth = field_146289_q.func_78256_a(entry.name);
                int textDrawX = textX + (textAvailableWidth - textWidth) / 2;
                int textColor = selected ? TEXT_ACTIVE : TEXT_BASE;
                field_146289_q.func_78276_b(entry.name, textDrawX, rowY, textColor);
                if (selected) {
                    // Cyan underline for active text
                    Gui.func_73734_a(textDrawX, rowY + 11, textDrawX + textWidth, rowY + 12, TEXT_ACTIVE);
                }
            }
            rowY += rowHeight;
            
            if (entry.expanded && entry.hasChildren()) {
                for (String child : entry.children) {
                    // Check if subcategory is visible (allow partial visibility)
                    if (rowY + rowHeight > contentTop && rowY < contentBottom) {
                        boolean subSelected = selectedCategory == originalIndex && child.equals(selectedSubCategory);
                        int childTextWidth = field_146289_q.func_78256_a(child);
                        int childTextDrawX = panelX + 15 + ((panelWidth - 25) - childTextWidth) / 2;
                        int childTextColor = subSelected ? TEXT_ACTIVE : TEXT_MUTED;
                        field_146289_q.func_78276_b(child, childTextDrawX, rowY, childTextColor);
                        if (subSelected) {
                            // Cyan underline for active text
                            Gui.func_73734_a(childTextDrawX, rowY + 11, childTextDrawX + childTextWidth, rowY + 12, TEXT_ACTIVE);
                        }
                    }
                    rowY += rowHeight;
                }
            }
        }
        
        // Disable scissor test
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        net.minecraft.client.renderer.GlStateManager.func_179121_F();
    }
    
    private void filterCategories() {
        filteredCategories.clear();
        if (searchText.isEmpty()) {
            filteredCategories.addAll(categories);
        } else {
            String searchLower = searchText.toLowerCase();
            for (CategoryEntry entry : categories) {
                boolean matches = false;
                
                // Check if category name matches
                if (entry.name.toLowerCase().contains(searchLower)) {
                    matches = true;
                }
                
                // Check if any subcategory matches
                if (!matches) {
                    for (String child : entry.children) {
                        if (child.toLowerCase().contains(searchLower)) {
                            matches = true;
                            break;
                        }
                    }
                }
                
                // Check if category content matches (for categories with content)
                if (!matches) {
                    if (entry.name.equals("About")) {
                        // Search through About category content
                        String versionNum = WestClientMod.VERSION.split("-")[0];
                        if (versionNum.toLowerCase().contains(searchLower) || "version".contains(searchLower) ||
                            "up to date".toLowerCase().contains(searchLower) || "update".contains(searchLower) ||
                            "check for updates".toLowerCase().contains(searchLower) || "check".contains(searchLower) ||
                            "auto updates".toLowerCase().contains(searchLower) || "auto".contains(searchLower) ||
                            "escape menu button".toLowerCase().contains(searchLower) || "escape".contains(searchLower) || "menu".contains(searchLower) || "button".contains(searchLower) ||
                            "updating mod versions".toLowerCase().contains(searchLower) || "mod versions".toLowerCase().contains(searchLower) || "versions".contains(searchLower) || "beta".contains(searchLower) || "full release".contains(searchLower) ||
                            "themes".toLowerCase().contains(searchLower) || "theme".contains(searchLower) ||
                            "used external software".toLowerCase().contains(searchLower) || "external".contains(searchLower) || "software".contains(searchLower)) {
                            matches = true;
                        }
                    } else if (entry.name.equals("GUI")) {
                        // Search through GUI category content
                        if ("edit guis".toLowerCase().contains(searchLower) || "edit".contains(searchLower) || "gui".contains(searchLower)) {
                            matches = true;
                        }
                    } else if (entry.name.equals("Dev")) {
                        // Search through Dev category content
                        if ("credits".toLowerCase().contains(searchLower) || "files".toLowerCase().contains(searchLower) ||
                            "creator".toLowerCase().contains(searchLower) || "developer".toLowerCase().contains(searchLower) ||
                            "github".toLowerCase().contains(searchLower) || "discord".toLowerCase().contains(searchLower) ||
                            "west client github".toLowerCase().contains(searchLower) || "westclient".toLowerCase().contains(searchLower) ||
                            "discord server".toLowerCase().contains(searchLower)) {
                            matches = true;
                        }
                    }
                }
                
                if (matches) {
                    filteredCategories.add(entry);
                }
            }
        }
    }

    private void drawInfoPanel(int mouseX, int mouseY) {
        int borderThickness = getBorderThickness();
        int topBorderThickness = getTopBorderThickness();
        int categoryWidth = getCategoryWidth();
        int infoWidth = getInfoWidth();
        int gap = getGap();
        int totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        // Add minimum margins to prevent UI from touching screen edges
        int margin = Math.max(MIN_MARGIN, (int)(MIN_MARGIN * getScaleFactor()));
        int maxWidth = field_146294_l - (margin * 2);
        // If UI is too wide, scale it down
        if (totalWidth > maxWidth) {
            float scale = (float)maxWidth / totalWidth;
            categoryWidth = (int)(categoryWidth * scale);
            infoWidth = (int)(infoWidth * scale);
            gap = (int)(gap * scale);
            totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        }
        int baseX = Math.max(margin, (field_146294_l - totalWidth) / 2);

        int panelWidth = infoWidth;
        int fullHeight = field_146295_m - getFullHeightOffset();
        int minPanelHeight = scale(40);
        int panelHeight = Math.max(minPanelHeight, (int) (fullHeight * Math.max(0.05f, openProgress))) - borderThickness - topBorderThickness;
        int panelX = baseX + categoryWidth + gap + (borderThickness * 2);
        // Center vertically: account for top border extending upward
        int totalPanelHeight = panelHeight + borderThickness + topBorderThickness;
        int panelY = (field_146295_m - totalPanelHeight) / 2 + topBorderThickness;

        drawPanel(panelX, panelY, panelWidth, panelHeight, borderThickness, topBorderThickness, true, true, true, true);
        
        // Draw title in top border (centered vertically in top border)
        int titlePadding = 10;
        field_146289_q.func_78276_b("Information", panelX + titlePadding, panelY - topBorderThickness + (topBorderThickness - 8) / 2, TEXT_MUTED);
        
        // Draw searchbar in top right of title border
        int searchBarWidth = scale(120);
        int searchBarHeight = 13;
        int searchBarPadding = 10;
        int searchBarX = panelX + panelWidth - searchBarWidth - searchBarPadding;
        int searchBarY = panelY - topBorderThickness + (topBorderThickness - searchBarHeight) / 2;
        
        // Draw searchbar shadow system (same as UI backgrounds)
        // Draw outer shadow right side (1px dark) - added 1px at top, removed bottom px, no gap
        Gui.func_73734_a(searchBarX + searchBarWidth + 1, searchBarY - 1, searchBarX + searchBarWidth + 2, searchBarY + searchBarHeight + 1, SHADOW_OUTER_DARK);
        // Draw outer shadow bottom side (1px dark) - full length, no gap, extends 3px more to right
        Gui.func_73734_a(searchBarX - 2, searchBarY + searchBarHeight + 1, searchBarX + searchBarWidth + 5, searchBarY + searchBarHeight + 2, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px to the right (on right side) - removed bottom px
        Gui.func_73734_a(searchBarX + searchBarWidth + 2, searchBarY, searchBarX + searchBarWidth + 4, searchBarY + searchBarHeight + 1, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px to the right (follows pattern of 2px shadow) - removed bottom px
        Gui.func_73734_a(searchBarX + searchBarWidth + 4, searchBarY, searchBarX + searchBarWidth + 5, searchBarY + searchBarHeight + 1, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px down (on bottom side) - extends 3px more to right
        Gui.func_73734_a(searchBarX, searchBarY + searchBarHeight + 2, searchBarX + searchBarWidth + 5, searchBarY + searchBarHeight + 4, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px down (follows pattern of 2px shadow) - extends 3px more to right for corner
        Gui.func_73734_a(searchBarX, searchBarY + searchBarHeight + 4, searchBarX + searchBarWidth + 5, searchBarY + searchBarHeight + 5, SHADOW_OUTER_DARK);
        // Draw outer lighter border (top and left) - top shadow starts 1px less to the left
        Gui.func_73734_a(searchBarX - 1, searchBarY - 2, searchBarX + searchBarWidth + 2, searchBarY - 1, ACCENT_COLOR);
        Gui.func_73734_a(searchBarX - 2, searchBarY - 2, searchBarX - 1, searchBarY + searchBarHeight + 2, ACCENT_COLOR);
        
        // Searchbar background
        Gui.func_73734_a(searchBarX, searchBarY, searchBarX + searchBarWidth, searchBarY + searchBarHeight, 0xFF0F0F0F);
        // Searchbar border
        Gui.func_73734_a(searchBarX - 1, searchBarY - 1, searchBarX + searchBarWidth + 1, searchBarY + searchBarHeight + 1, PANEL_BORDER);
        // Searchbar text (show cursor if focused)
        String displayText = searchText.isEmpty() && !searchbarFocused ? "Search..." : searchText;
        int textColor = (searchText.isEmpty() && !searchbarFocused) ? TEXT_MUTED : TEXT_BASE;
        field_146289_q.func_78276_b(displayText + (searchbarFocused && (System.currentTimeMillis() / 500) % 2 == 0 ? "_" : ""), searchBarX + 3, searchBarY + 2, textColor);
        
        // Draw scrollbar on right side of info panel
        int contentPadding = 10;
        int contentTop = panelY + contentPadding;
        int contentBottom = panelY + panelHeight - contentPadding;
        int contentHeight = contentBottom - contentTop;
        
        // Calculate total content height for About category
        // Calculate total content height based on filtered elements (when searching)
        // Show About category only if it's selected
        boolean shouldShowAbout = selectedCategory == 0 && !categories.isEmpty() && categories.get(0).name.equals("About");
        boolean shouldShowDev = selectedCategory == 18 && !categories.isEmpty() && categories.get(18).name.equals("Dev");
        boolean shouldShowInventory = selectedCategory == 16 && !categories.isEmpty() && categories.get(16).name.equals("Inventory");
        int totalContentHeight = 0;
        if (shouldShowAbout) {
            // Filter UI elements based on search text (same logic as drawAboutCategoryContent)
            String searchLower = searchText.toLowerCase();
            String versionNum = WestClientMod.VERSION.split("-")[0];
            boolean showVersion = searchText.isEmpty() || versionNum.toLowerCase().contains(searchLower) || "version".contains(searchLower);
            boolean showUpToDate = searchText.isEmpty() || "up to date".toLowerCase().contains(searchLower) || "update".contains(searchLower);
            boolean showCheckForUpdates = searchText.isEmpty() || "check for updates".toLowerCase().contains(searchLower) || "check".contains(searchLower) || "update".contains(searchLower);
            boolean showAutoUpdates = searchText.isEmpty() || "auto updates".toLowerCase().contains(searchLower) || "auto".contains(searchLower) || "update".contains(searchLower);
            boolean showEscapeMenuButton = searchText.isEmpty() || "escape menu button".toLowerCase().contains(searchLower) || "escape".contains(searchLower) || "menu".contains(searchLower) || "button".contains(searchLower);
            boolean showModVersions = searchText.isEmpty() || "updating mod versions".toLowerCase().contains(searchLower) || "mod versions".contains(searchLower) || "versions".contains(searchLower) || "beta".contains(searchLower) || "full release".contains(searchLower);
            boolean showThemes = searchText.isEmpty() || "themes".toLowerCase().contains(searchLower) || "theme".contains(searchLower);
            boolean showExternalSoftware = searchText.isEmpty() || "used external software".toLowerCase().contains(searchLower) || "external".contains(searchLower) || "software".contains(searchLower);
            
            int startY = contentTop + contentPadding + 10;  // Moved up 10px (was +20)
            int itemSpacing = scale(46);  // Increased gap between UIs
            int currentY = startY;
            
            // Start with top padding (version text and up to date button area)
            totalContentHeight = 20;  // Top padding for version/button area
            
            // Check for updates switch
            if (showCheckForUpdates) {
                totalContentHeight += 25 + 20;  // itemSpacing + initial gap
                totalContentHeight += getToggleSwitchHeight("Check for updates", "Automatically check for updates on each startup");
            }
            
            // Auto updates switch
            if (showAutoUpdates) {
                totalContentHeight += 15;  // Gap between elements
                totalContentHeight += getToggleSwitchHeight("Auto updates", "Automatically download new version on each startup");
            }
            
            // Escape Menu Button switch
            if (showEscapeMenuButton) {
                totalContentHeight += 15;  // Gap between elements
                totalContentHeight += getToggleSwitchHeight("Escape Menu Button", "Adds a WestClient button in the escape menu right next to options");
            }
            
            // Updating Mod Versions dropdown
            if (showModVersions) {
                totalContentHeight += 15;  // Gap between elements
                totalContentHeight += getDropdownMenuHeight("Updating Mod Versions", "Select which version type to update to", 2, modVersionsExpanded);
            }
            
            // Themes dropdown
            if (showThemes) {
                totalContentHeight += 15;  // Gap between elements
                totalContentHeight += getDropdownMenuHeight("Themes", "Select your preferred theme", 8, themesExpanded);
                // Custom theme UI - show when Custom theme is selected
                if (themesDropdown == 7) {  // Custom is index 7
                    totalContentHeight += 15;  // Gap
                    totalContentHeight += getCustomThemeUIHeight();
                }
            }
            
            // Used external software dropdown (custom dropdown, not regular dropdown menu)
            if (showExternalSoftware) {
                totalContentHeight += 15;  // Gap between elements
                int externalBoxHeight = 25;  // Base height of external software dropdown box
                totalContentHeight += externalBoxHeight;
                // Add height for expanded external software nested UIs
                if (externalSoftwareExpanded) {
                    int nestedUIHeight = 50;
                    int nestedUIGap = 10;
                    totalContentHeight += 11;  // Gap below main UI (8px + 3px lower for first option)
                    totalContentHeight += nestedUIHeight * 3 + nestedUIGap * 2;  // 3 options (Nothing, TBD, Hypixel API)
                }
            }
            
            // Add bottom padding
            totalContentHeight += 10;
            
            // If no elements shown, set minimum height
            if (totalContentHeight <= 20) {
                totalContentHeight = contentHeight;
            }
        }
        
        // Calculate total content height for Dev category
        if (shouldShowDev) {
            // Filter UI elements based on search text
            String searchLower = searchText.toLowerCase();
            boolean showCredits = searchText.isEmpty() || "credits".toLowerCase().contains(searchLower) || "files".toLowerCase().contains(searchLower) || "creator".toLowerCase().contains(searchLower) || "developer".toLowerCase().contains(searchLower) || "github".toLowerCase().contains(searchLower);
            
            if (showCredits) {
                totalContentHeight += 25 + 20;  // itemSpacing + initial gap
                totalContentHeight += getCreditsDropdownHeight(creditsExpanded);
            }
            
            // Add bottom padding
            totalContentHeight += 10;
            
            // If no elements shown, set minimum height
            if (totalContentHeight <= 20) {
                totalContentHeight = contentHeight;
            }
        }
        
        // Calculate total content height for Inventory category
        if (shouldShowInventory) {
            if (selectedSubCategory.equals("Bazaar")) {
                totalContentHeight += 5;  // Top padding (15px from top border)
                totalContentHeight += getToggleSwitchHeight("Show bazaar prices", "Display bazaar prices on items");
                totalContentHeight += 15;  // Bottom padding
            } else if (selectedSubCategory.equals("Auction House")) {
                totalContentHeight += 5;  // Top padding (15px from top border)
                totalContentHeight += getToggleSwitchHeight("Show AH prices", "Display auction house prices on items");
                totalContentHeight += 15;  // Bottom padding
            }
            
            // If no elements shown, set minimum height
            if (totalContentHeight <= 20) {
                totalContentHeight = contentHeight;
            }
        }
        
        // Calculate ORIGINAL unfiltered content height for scrollbar thumb (always use original, not filtered)
        // Always calculate from ALL elements, regardless of filtering or search
        int originalTotalContentHeight = 0;
        if (shouldShowAbout) {
            // Calculate original height with ALL elements visible (no filtering)
            // This is the FIXED height that should always be used for scrollbar thumb calculation
            originalTotalContentHeight = 20;  // Top padding for version/button area
            originalTotalContentHeight += 25 + 20;  // itemSpacing + initial gap for first switch
            originalTotalContentHeight += getToggleSwitchHeight("Check for updates", "Automatically check for updates on each startup");
            originalTotalContentHeight += 10;  // Gap
            originalTotalContentHeight += getToggleSwitchHeight("Auto updates", "Automatically download new version on each startup");
            originalTotalContentHeight += 10;  // Gap
            originalTotalContentHeight += getToggleSwitchHeight("Escape Menu Button", "Adds a WestClient button in the escape menu right next to options");
            originalTotalContentHeight += 10;  // Gap
            originalTotalContentHeight += getDropdownMenuHeight("Updating Mod Versions", "Select which version type to update to", 2, modVersionsExpanded);
            originalTotalContentHeight += 10;  // Gap
            originalTotalContentHeight += getDropdownMenuHeight("Themes", "Select your preferred theme", 8, themesExpanded);
            // Custom theme UI - show when Custom theme is selected
            if (themesDropdown == 7) {  // Custom is index 7
                originalTotalContentHeight += 10;  // Gap
                originalTotalContentHeight += getCustomThemeUIHeight();
            }
            originalTotalContentHeight += 10;  // Gap
            // Used external software dropdown (custom dropdown, not regular dropdown menu)
            int externalBoxHeight = 25;  // Base height of external software dropdown box
            originalTotalContentHeight += externalBoxHeight;
            // Always include nested UIs in original calculation (use current expanded state for consistency)
            if (externalSoftwareExpanded) {
                int nestedUIHeight = 50;
                int nestedUIGap = 10;
                originalTotalContentHeight += 11;  // Gap below main UI (8px + 3px lower for first option)
                originalTotalContentHeight += nestedUIHeight * 3 + nestedUIGap * 2;  // 3 options (Nothing, TBD, Hypixel API)
            }
            originalTotalContentHeight += 10;  // Bottom padding
        }
        
        // Calculate ORIGINAL unfiltered content height for Dev category
        if (shouldShowDev) {
            originalTotalContentHeight += 25 + 20;  // itemSpacing + initial gap
            originalTotalContentHeight += getCreditsDropdownHeight(creditsExpanded);
            originalTotalContentHeight += 10;  // Bottom padding
        }
        
        // Ensure minimum height to prevent tiny scrollbar - use contentHeight as fallback
        if (originalTotalContentHeight == 0) {
            originalTotalContentHeight = contentHeight;
        }
        
        // Update scroll offset bounds
        // Reset scroll if filtered content is smaller than current scroll position
        int maxScroll = Math.max(0, totalContentHeight - contentHeight);
        if (targetInfoScrollOffset > maxScroll) {
            targetInfoScrollOffset = maxScroll;
        }
        if (infoScrollOffset > maxScroll) {
            infoScrollOffset = maxScroll;
        }
        targetInfoScrollOffset = Math.max(0, Math.min(targetInfoScrollOffset, maxScroll));
        infoScrollOffset = Math.max(0f, Math.min(infoScrollOffset, maxScroll));
        
        // Draw scrollbar on right side
        int trackX = panelX + panelWidth - 8;  // Right side, 8px from edge
        int trackTop = contentTop;
        int trackBottom = contentBottom;
        
        // Always draw scrollbar track (same as category UI)
        // Draw outline around track background (use theme border color)
        Gui.func_73734_a(trackX - 1, trackTop - 1, trackX + 4, trackTop, PANEL_BORDER);
        Gui.func_73734_a(trackX - 1, trackBottom, trackX + 4, trackBottom + 1, PANEL_BORDER);
        Gui.func_73734_a(trackX - 1, trackTop, trackX, trackBottom, PANEL_BORDER);
        Gui.func_73734_a(trackX + 3, trackTop, trackX + 4, trackBottom, PANEL_BORDER);
        
        // Draw scrollbar track background (use theme color)
        Gui.func_73734_a(trackX, trackTop, trackX + 3, trackBottom, PANEL_BG);
        
        // Calculate thumb height and position based on FILTERED content (what searchbar shows)
        int trackHeight = trackBottom - trackTop;
        
        // Thumb height should be proportional to visible content vs FILTERED total content
        // Formula: thumbHeight = trackHeight * (contentHeight / totalContentHeight)
        // Use filtered totalContentHeight so scrollbar reflects what's actually shown
        int thumbHeight;
        if (totalContentHeight <= 0 || totalContentHeight <= contentHeight) {
            // No content or all filtered content fits, thumb fills entire track (full height)
            thumbHeight = trackHeight;
        } else {
            // Filtered content is scrollable, thumb size = trackHeight * (visible / filtered total)
            thumbHeight = (int) (trackHeight * ((float) contentHeight / totalContentHeight));
            // Ensure thumb has minimum size (at least 20px or 10% of track)
            int minThumbHeight = Math.max(20, (int) (trackHeight * 0.1f));
            thumbHeight = Math.max(minThumbHeight, thumbHeight);
            // Ensure thumb never exceeds track height
            thumbHeight = Math.min(thumbHeight, trackHeight);
        }
        
        // Calculate thumb position based on scroll position relative to FILTERED content
        // maxScroll is already calculated from filtered totalContentHeight
        float scrollRatio = maxScroll > 0 ? ((float) infoScrollOffset / maxScroll) : 0f;
        scrollRatio = Math.max(0f, Math.min(1f, scrollRatio));  // Clamp between 0 and 1
        int thumbTop = trackTop + (int) ((trackHeight - thumbHeight) * scrollRatio);
        
        // Draw thumb - use accent color
        Gui.func_73734_a(trackX, thumbTop, trackX + 3, thumbTop + thumbHeight, ACCENT_COLOR);
        
        // Enable scissor test to clip content to content area (inside borders)
        net.minecraft.client.renderer.GlStateManager.func_179094_E();
        org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        // Convert GUI coordinates to screen coordinates for scissor
        // GUI uses top-left origin, scissor uses bottom-left origin
        net.minecraft.client.gui.ScaledResolution scaledResolution = new net.minecraft.client.gui.ScaledResolution(field_146297_k);
        int scaleFactor = scaledResolution.func_78325_e();
        int displayHeight = field_146297_k.field_71440_d;
        // Content area bounds (inside borders) - add extra space on right for borders
        int scissorPadding = 10;
        int scrollbarSpace = 11;
        int scissorLeft = (panelX + scissorPadding) * scaleFactor;
        int scissorTop = displayHeight - (contentBottom * scaleFactor);  // Convert to bottom-left origin
        int scissorWidth = (panelWidth - scissorPadding * 2 - scrollbarSpace + 2) * scaleFactor;  // Content width minus scrollbar space + 2px for right border
        int scissorHeight = contentHeight * scaleFactor;
        org.lwjgl.opengl.GL11.glScissor(scissorLeft, scissorTop, scissorWidth, scissorHeight);
        
        // Draw About category content if selected
        if (shouldShowAbout) {
            drawAboutCategoryContent(panelX, panelY, panelWidth, panelHeight, mouseX, mouseY);
        }
        
        // Draw GUI category content if selected
        boolean shouldShowGui = selectedCategory == 1 && !categories.isEmpty() && categories.get(1).name.equals("GUI");
        if (shouldShowGui) {
            drawGuiCategoryContent(panelX, panelY, panelWidth, panelHeight, mouseX, mouseY);
        }
        
        // Draw Dev category content if selected
        boolean shouldShowDevDraw = selectedCategory == 18 && !categories.isEmpty() && categories.get(18).name.equals("Dev");
        if (shouldShowDevDraw) {
            drawDevCategoryContent(panelX, panelY, panelWidth, panelHeight, mouseX, mouseY);
        }
        
        // Draw Inventory category content if selected
        if (shouldShowInventory) {
            drawInventoryCategoryContent(panelX, panelY, panelWidth, panelHeight, mouseX, mouseY);
        }
        
        // Disable scissor test
        org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST);
        net.minecraft.client.renderer.GlStateManager.func_179121_F();
    }

    private void drawPanel(int x, int y, int w, int h, int borderThickness, int topBorderThickness, boolean drawLeftShadow, boolean drawRightShadow, boolean drawTopShadow, boolean drawBottomShadow) {
        // Calculate panel bounds (including borders)
        int panelLeft = x - borderThickness;
        int panelRight = x + w + borderThickness;
        int panelTop = y - topBorderThickness;
        int panelBottom = y + h + borderThickness;
        int panelWidth = panelRight - panelLeft;
        int panelHeight = panelBottom - panelTop;
        
        // Draw outer shadow system (same as UI backgrounds) - draw right and bottom FIRST, then top and left lighter border
        // Draw outer shadow right side (1px dark) - starts directly at border edge, added 1px at top, removed bottom px
        if (drawRightShadow) {
            Gui.func_73734_a(panelRight, panelTop - 1, panelRight + 1, panelBottom + 1, SHADOW_OUTER_DARK);
        }
        // Draw outer shadow bottom side (1px dark) - starts directly at border edge, full length, extends 3px more to right
        if (drawBottomShadow) {
            Gui.func_73734_a(panelLeft - 2, panelBottom, panelRight + 5, panelBottom + 1, SHADOW_OUTER_DARK);
        }
        // Draw 2px shadow offset 2px to the right (on right side) - removed bottom px
        if (drawRightShadow) {
            Gui.func_73734_a(panelRight + 1, panelTop, panelRight + 3, panelBottom + 1, SHADOW_OUTER_DARK);
        }
        // Draw 1px shadow offset 4px to the right (follows pattern of 2px shadow) - removed bottom px
        if (drawRightShadow) {
            Gui.func_73734_a(panelRight + 3, panelTop, panelRight + 4, panelBottom + 1, SHADOW_OUTER_DARK);
        }
        // Draw 2px shadow offset 2px down (on bottom side) - removed far left 2px, extends 3px more to right
        if (drawBottomShadow) {
            Gui.func_73734_a(panelLeft, panelBottom + 1, panelRight + 5, panelBottom + 3, SHADOW_OUTER_DARK);
        }
        // Draw 1px shadow offset 4px down (follows pattern of 2px shadow) - extends 3px more to right for corner
        if (drawBottomShadow) {
            Gui.func_73734_a(panelLeft, panelBottom + 3, panelRight + 5, panelBottom + 4, SHADOW_OUTER_DARK);
        }
        // Draw outer lighter border (top and left) - connects directly to border edges
        if (drawTopShadow) {
            Gui.func_73734_a(panelLeft - 1, panelTop - 1, panelRight + 1, panelTop, ACCENT_COLOR);
        }
        if (drawLeftShadow) {
            Gui.func_73734_a(panelLeft - 1, panelTop - 1, panelLeft, panelBottom + 1, ACCENT_COLOR);
        }
        
        // Draw outside border (filled) - borders at actual border positions
        // Top border (thicker: topBorderThickness)
        Gui.func_73734_a(panelLeft, panelTop, panelRight, panelTop + topBorderThickness, PANEL_BORDER);
        // Bottom border (thickness: borderThickness)
        Gui.func_73734_a(panelLeft, panelBottom - borderThickness, panelRight, panelBottom, PANEL_BORDER);
        // Left border (thickness: borderThickness)
        Gui.func_73734_a(panelLeft, panelTop, panelLeft + borderThickness, panelBottom, PANEL_BORDER);
        // Right border (thickness: borderThickness)
        Gui.func_73734_a(panelRight - borderThickness, panelTop, panelRight, panelBottom, PANEL_BORDER);
        
        // Draw panel background
        Gui.func_73734_a(x, y, x + w, y + h, PANEL_BG);
        
        // NO inner shadows - outer shadow is enough (same as UI backgrounds)
    }

    private void drawCenteredText(String text, int startX, int availableWidth, int y, boolean active, int baseColor) {
        int textWidth = field_146289_q.func_78256_a(text);
        int x = startX + (availableWidth - textWidth) / 2;
        int color = active ? TEXT_ACTIVE : baseColor;
        field_146289_q.func_78276_b(text, x, y, color);
        if (active) {
            // Cyan underline for active text
            Gui.func_73734_a(x, y + 11, x + textWidth, y + 12, TEXT_ACTIVE);
        }
    }

    private void drawArrowDown(int centerX, int y, int color) {
        // Draw arrow pointing down ▼ - filled triangle pointing down
        // y is the center Y position of the row (rowY + 10 for 20px row)
        // Arrow is 5px tall, so center it at y
        int centerY = y - 2;  // Center the 5px arrow at y (2px above center, 2px below)
        int size = 5;
        // Draw filled triangle pointing DOWN ▼ - widest at top, narrowest at bottom (tip at bottom)
        for (int i = 0; i < size; i++) {
            int width = (size - i) * 2 - 1;  // 9, 7, 5, 3, 1 - widest at top (i=0), narrowest at bottom (i=4)
            if (width > 0) {
                int leftOffset = width / 2;
                Gui.func_73734_a(centerX - leftOffset, centerY + i, centerX + leftOffset + 1, centerY + i + 1, color);
            }
        }
    }

    private void drawArrowRight(int centerX, int y, int color) {
        // Draw arrow pointing right ▶ - filled triangle pointing right
        // y is the center Y position of the row (rowY + 10 for 20px row)
        // Arrow is 5px tall, so center it at y
        int centerY = y - 2;  // Center the 5px arrow at y (2px above center, 2px below)
        int size = 5;
        // Draw filled triangle pointing RIGHT ▶ - tallest at left, shortest at right (tip at right)
        for (int i = 0; i < size; i++) {
            int height = (size - i) * 2 - 1;  // 9, 7, 5, 3, 1 - tallest at left (i=0), shortest at right (i=4)
            if (height > 0) {
                int topOffset = height / 2;
                Gui.func_73734_a(centerX + i, centerY - topOffset, centerX + i + 1, centerY + topOffset + 1, color);
            }
        }
    }
    
    private void drawArrowLeft(int centerX, int y, int color) {
        // Draw arrow pointing left ◀ - filled triangle pointing left
        // y is the center Y position of the row (rowY + 10 for 20px row)
        // Arrow is 5px tall, so center it at y
        int centerY = y - 2;  // Center the 5px arrow at y (2px above center, 2px below)
        int size = 5;
        // Draw filled triangle pointing LEFT ◀ - tallest at right, shortest at left (tip at left)
        for (int i = 0; i < size; i++) {
            int height = (size - i) * 2 - 1;  // 9, 7, 5, 3, 1 - tallest at right (i=0), shortest at left (i=4)
            if (height > 0) {
                int topOffset = height / 2;
                Gui.func_73734_a(centerX - i, centerY - topOffset, centerX - i + 1, centerY + topOffset + 1, color);
            }
        }
    }
    
    private void drawArrowUp(int centerX, int y, int color) {
        // Draw arrow pointing up ▲ - filled triangle pointing up
        // y is the center Y position of the row (rowY + 10 for 20px row)
        // Arrow is 5px tall, so center it at y
        int centerY = y - 2;  // Center the 5px arrow at y (2px above center, 2px below)
        int size = 5;
        // Draw filled triangle pointing UP ▲ - widest at bottom, narrowest at top (tip at top)
        for (int i = 0; i < size; i++) {
            int width = (i + 1) * 2 - 1;  // 1, 3, 5, 7, 9 - narrowest at top (i=0), widest at bottom (i=4)
            if (width > 0) {
                int leftOffset = width / 2;
                Gui.func_73734_a(centerX - leftOffset, centerY + i, centerX + leftOffset + 1, centerY + i + 1, color);
            }
        }
    }

    @Override
    protected void func_73864_a(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.func_73864_a(mouseX, mouseY, mouseButton);
        
        // Handle searchbar click (use same scaling logic as drawInfoPanel)
        int borderThickness = getBorderThickness();
        int topBorderThickness = getTopBorderThickness();
        int categoryWidth = getCategoryWidth();
        int infoWidth = getInfoWidth();
        int gap = getGap();
        int totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        // Add minimum margins to prevent UI from touching screen edges
        int margin = Math.max(MIN_MARGIN, (int)(MIN_MARGIN * getScaleFactor()));
        int maxWidth = field_146294_l - (margin * 2);
        // If UI is too wide, scale it down
        if (totalWidth > maxWidth) {
            float scale = (float)maxWidth / totalWidth;
            categoryWidth = (int)(categoryWidth * scale);
            infoWidth = (int)(infoWidth * scale);
            gap = (int)(gap * scale);
            totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        }
        int baseX = Math.max(margin, (field_146294_l - totalWidth) / 2);
        int panelX = baseX + categoryWidth + gap + (borderThickness * 2);
        int fullHeight = field_146295_m - getFullHeightOffset();
        int minPanelHeight = scale(40);
        int panelHeight = Math.max(minPanelHeight, (int) (fullHeight * Math.max(0.05f, openProgress))) - borderThickness - topBorderThickness;
        int totalPanelHeight = panelHeight + borderThickness + topBorderThickness;
        int panelY = (field_146295_m - totalPanelHeight) / 2 + topBorderThickness;
        
        int searchBarWidth = scale(120);
        int searchBarHeight = 13;
        int searchBarPadding = 10;
        int searchBarX = panelX + infoWidth - searchBarWidth - searchBarPadding;
        int searchBarY = panelY - topBorderThickness + (topBorderThickness - searchBarHeight) / 2;
        
        if (mouseX >= searchBarX && mouseX <= searchBarX + searchBarWidth && 
            mouseY >= searchBarY && mouseY <= searchBarY + searchBarHeight) {
            searchbarFocused = true;
        } else {
            searchbarFocused = false;
        }
        
        // Handle scrollbar clicks for info panel (works with search filtering)
        if ((selectedCategory == 0 && !categories.isEmpty() && categories.get(0).name.equals("About")) || 
            (selectedCategory == 18 && !categories.isEmpty() && categories.get(18).name.equals("Dev")) ||
            (selectedCategory == 16 && !categories.isEmpty() && categories.get(16).name.equals("Inventory")) ||
            (selectedCategory == 1 && !categories.isEmpty() && categories.get(1).name.equals("GUI"))) {
            
            int contentPadding = 10;
            int contentTop = panelY + contentPadding;
            int contentBottom = panelY + panelHeight - 10;
            int contentHeight = contentBottom - contentTop;
            
            // Calculate filtered content height (same logic as drawInfoPanel)
            String searchLower = searchText.toLowerCase();
            boolean showCheckForUpdates = searchText.isEmpty() || "check for updates".toLowerCase().contains(searchLower) || "check".contains(searchLower) || "update".contains(searchLower);
            boolean showAutoUpdates = searchText.isEmpty() || "auto updates".toLowerCase().contains(searchLower) || "auto".contains(searchLower) || "update".contains(searchLower);
            boolean showEscapeMenuButton = searchText.isEmpty() || "escape menu button".toLowerCase().contains(searchLower) || "escape".contains(searchLower) || "menu".contains(searchLower) || "button".contains(searchLower);
            boolean showModVersions = searchText.isEmpty() || "updating mod versions".toLowerCase().contains(searchLower) || "mod versions".contains(searchLower) || "versions".contains(searchLower) || "beta".contains(searchLower) || "full release".contains(searchLower);
            boolean showThemes = searchText.isEmpty() || "themes".toLowerCase().contains(searchLower) || "theme".contains(searchLower);
            boolean showExternalSoftware = searchText.isEmpty() || "used external software".toLowerCase().contains(searchLower) || "external".contains(searchLower) || "software".contains(searchLower);
            
            int totalContentHeight = 20;  // Top padding
            
            if (selectedCategory == 0) {
                if (showCheckForUpdates) {
                    totalContentHeight += 25 + 20;
                    totalContentHeight += getToggleSwitchHeight("Check for updates", "Automatically check for updates on each startup");
                }
                if (showAutoUpdates) {
                    totalContentHeight += 15;
                    totalContentHeight += getToggleSwitchHeight("Auto updates", "Automatically download new version on each startup");
                }
                if (showEscapeMenuButton) {
                    totalContentHeight += 15;
                    totalContentHeight += getToggleSwitchHeight("Escape Menu Button", "Adds a WestClient button in the escape menu right next to options");
                }
                if (showModVersions) {
                    totalContentHeight += 15;
                    totalContentHeight += getDropdownMenuHeight("Updating Mod Versions", "Select which version type to update to", 2, modVersionsExpanded);
                }
                if (showThemes) {
                    totalContentHeight += 15;
                    totalContentHeight += getDropdownMenuHeight("Themes", "Select your preferred theme", 8, themesExpanded);
                    if (themesDropdown == 7) {
                        totalContentHeight += 15;
                        totalContentHeight += getCustomThemeUIHeight();
                    }
                }
                if (showExternalSoftware) {
                    totalContentHeight += 15;
                    int externalBoxHeight = 25;
                    totalContentHeight += externalBoxHeight;
                    if (externalSoftwareExpanded) {
                        int nestedUIHeight = 50;
                        int nestedUIGap = 10;
                        totalContentHeight += 11;
                        totalContentHeight += nestedUIHeight * 3 + nestedUIGap * 2;
                    }
                }
                totalContentHeight += 10;
            } else if (selectedCategory == 18) {
                totalContentHeight += 25 + 20;
                totalContentHeight += getCreditsDropdownHeight(creditsExpanded);
                totalContentHeight += 10;
            } else if (selectedCategory == 16) {
                // Inventory category - calculate filtered height
                totalContentHeight += 25 + 20;
                boolean showBazaarSwitch = searchText.isEmpty() || "show bazaar prices".toLowerCase().contains(searchLower) || "bazaar".contains(searchLower) || "prices".contains(searchLower);
                boolean showAuctionHouseSwitch = searchText.isEmpty() || "show ah prices".toLowerCase().contains(searchLower) || "auction house".contains(searchLower) || "ah".contains(searchLower) || "prices".contains(searchLower);
                if (showBazaarSwitch) {
                    totalContentHeight += getToggleSwitchHeight("Show bazaar prices", "Display bazaar prices on items");
                    totalContentHeight += 15;
                }
                if (showAuctionHouseSwitch) {
                    totalContentHeight += getToggleSwitchHeight("Show AH prices", "Display auction house prices on items");
                    totalContentHeight += 15;
                }
                totalContentHeight += 10;
            } else if (selectedCategory == 1) {
                // GUI category - calculate filtered height
                totalContentHeight += 25 + 20;
                boolean showEditGuis = searchText.isEmpty() || "edit guis".toLowerCase().contains(searchLower) || "edit".contains(searchLower) || "gui".contains(searchLower);
                if (showEditGuis) {
                    totalContentHeight += 25;  // Button height
                    totalContentHeight += 15;
                }
                totalContentHeight += 10;
            }
            
            if (totalContentHeight <= 20) {
                totalContentHeight = contentHeight;
            }
            
            int maxScroll = Math.max(0, totalContentHeight - contentHeight);
            int trackX = panelX + infoWidth - 8;
            int trackTop = contentTop;
            int trackBottom = contentBottom;
            int trackHeight = trackBottom - trackTop;
            
            // Calculate thumb height
            int thumbHeight;
            if (totalContentHeight <= 0 || totalContentHeight <= contentHeight) {
                thumbHeight = trackHeight;
            } else {
                thumbHeight = (int) (trackHeight * ((float) contentHeight / totalContentHeight));
                int minThumbHeight = Math.max(20, (int) (trackHeight * 0.1f));
                thumbHeight = Math.max(minThumbHeight, thumbHeight);
                thumbHeight = Math.min(thumbHeight, trackHeight);
            }
            
            // Calculate thumb position
            float scrollRatio = maxScroll > 0 ? ((float) infoScrollOffset / maxScroll) : 0f;
            scrollRatio = Math.max(0f, Math.min(1f, scrollRatio));
            int thumbTop = trackTop + (int) ((trackHeight - thumbHeight) * scrollRatio);
            
            // Check if click is on scrollbar track or thumb
            if (mouseX >= trackX - 1 && mouseX <= trackX + 4 && mouseY >= trackTop && mouseY <= trackBottom) {
                if (mouseY < thumbTop) {
                    // Clicked above thumb - scroll up (decrease offset)
                    targetInfoScrollOffset = Math.max(0, targetInfoScrollOffset - contentHeight);
                } else if (mouseY > thumbTop + thumbHeight) {
                    // Clicked below thumb - scroll down (increase offset)
                    targetInfoScrollOffset = Math.min(maxScroll, targetInfoScrollOffset + contentHeight);
                } else {
                    // Clicked on thumb - allow dragging (handled in mouseClickMove)
                    // For now, just jump to that position
                    float clickRatio = (float)(mouseY - trackTop) / trackHeight;
                    targetInfoScrollOffset = (int)(clickRatio * maxScroll);
                }
                targetInfoScrollOffset = Math.max(0, Math.min(targetInfoScrollOffset, maxScroll));
                return;  // Don't process other clicks when clicking scrollbar
            }
        }
        
        // Handle About category UI clicks if selected
        if (selectedCategory == 0 && !categories.isEmpty() && categories.get(0).name.equals("About")) {
            handleAboutCategoryClicks(mouseX, mouseY);
        }
        
        // Handle GUI category UI clicks if selected
        if (selectedCategory == 1 && !categories.isEmpty() && categories.get(1).name.equals("GUI")) {
            handleGuiCategoryClicks(mouseX, mouseY);
        }
        
        // Handle Dev category UI clicks if selected
        if (selectedCategory == 18 && !categories.isEmpty() && categories.get(18).name.equals("Dev")) {
            handleDevCategoryClicks(mouseX, mouseY);
        }
        
        // Handle Inventory category UI clicks if selected
        if (selectedCategory == 16 && !categories.isEmpty() && categories.get(16).name.equals("Inventory")) {
            handleInventoryCategoryClicks(mouseX, mouseY);
        }
        
        handleCategoryClick(mouseX, mouseY);
    }
    
    private void handleAboutCategoryClicks(int mouseX, int mouseY) {
        // Use same scaling logic as drawInfoPanel
        int borderThickness = getBorderThickness();
        int topBorderThickness = getTopBorderThickness();
        int categoryWidth = getCategoryWidth();
        int infoWidth = getInfoWidth();
        int gap = getGap();
        int totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        // Add minimum margins to prevent UI from touching screen edges
        int margin = Math.max(MIN_MARGIN, (int)(MIN_MARGIN * getScaleFactor()));
        int maxWidth = field_146294_l - (margin * 2);
        // If UI is too wide, scale it down
        if (totalWidth > maxWidth) {
            float scale = (float)maxWidth / totalWidth;
            categoryWidth = (int)(categoryWidth * scale);
            infoWidth = (int)(infoWidth * scale);
            gap = (int)(gap * scale);
            totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        }
        int baseX = Math.max(margin, (field_146294_l - totalWidth) / 2);
        int panelX = baseX + categoryWidth + gap + (borderThickness * 2);
        int fullHeight = field_146295_m - getFullHeightOffset();
        int minPanelHeight = scale(40);
        int panelHeight = Math.max(minPanelHeight, (int) (fullHeight * Math.max(0.05f, openProgress))) - borderThickness - topBorderThickness;
        int totalPanelHeight = panelHeight + borderThickness + topBorderThickness;
        int panelY = (field_146295_m - totalPanelHeight) / 2 + topBorderThickness;
        
        int contentPadding = 10;
        int contentTop = panelY + 10;
        int startY = contentTop - (int)infoScrollOffset + contentPadding + 10;  // Account for scroll offset, moved up 10px (was +20)
        
        // Filter UI elements based on search text (same logic as drawAboutCategoryContent)
        String searchLower = searchText.toLowerCase();
        boolean showVersion = searchText.isEmpty() || "1.0.0".toLowerCase().contains(searchLower) || "version".contains(searchLower);
        boolean showUpToDate = searchText.isEmpty() || "up to date".toLowerCase().contains(searchLower) || "update".contains(searchLower);
        boolean showCheckForUpdates = searchText.isEmpty() || "check for updates".toLowerCase().contains(searchLower) || "check".contains(searchLower) || "update".contains(searchLower);
        boolean showAutoUpdates = searchText.isEmpty() || "auto updates".toLowerCase().contains(searchLower) || "auto".contains(searchLower) || "update".contains(searchLower);
        boolean showEscapeMenuButton = searchText.isEmpty() || "escape menu button".toLowerCase().contains(searchLower) || "escape".contains(searchLower) || "menu".contains(searchLower) || "button".contains(searchLower);
        boolean showModVersions = searchText.isEmpty() || "updating mod versions".toLowerCase().contains(searchLower) || "mod versions".toLowerCase().contains(searchLower) || "versions".contains(searchLower) || "beta".contains(searchLower) || "full release".contains(searchLower);
        boolean showThemes = searchText.isEmpty() || "themes".toLowerCase().contains(searchLower) || "theme".contains(searchLower);
        boolean showExternalSoftware = searchText.isEmpty() || "used external software".toLowerCase().contains(searchLower) || "external".contains(searchLower) || "software".contains(searchLower);
        
        // Get actual UI element positions from draw methods (matching drawToggleSwitch and drawDropdownMenu exactly)
        // Calculate box width for centering (matching drawToggleSwitch)
        float scaleFactor = getScaleFactor();
        int boxWidth = getBoxWidth(infoWidth);
        int switchWidth = (int)(46 * scaleFactor);  // Match drawToggleSwitch (scaled)
        int switchHeight = (int)(18 * scaleFactor);  // Match drawToggleSwitch (scaled)
        int itemHeight = (int)(16 * scaleFactor);  // Match drawDropdownMenu (scaled)
        
        int currentY = startY;
        int itemSpacing = 45;  // Increased gap between UIs (not scaled, it's spacing)
        
        // Up to date button click detection - only check if visible (matches search filter)
        if (showUpToDate) {
            int buttonWidth = (int)(80 * scaleFactor);  // Scaled
            int buttonHeight = (int)(16 * scaleFactor);  // Scaled
            int scrollbarWidth = 3;
            int scrollbarGap = 8;
            int buttonX = panelX + infoWidth - 10 - scrollbarWidth - scrollbarGap - buttonWidth - 3;  // Left of scrollbar, moved 3px left
            int buttonY = currentY - 5 - 3 - 2;  // Moved up a tiny bit more (2px)
            
            if (mouseX >= buttonX - 1 && mouseX <= buttonX + buttonWidth + 1 && 
                mouseY >= buttonY - 1 && mouseY <= buttonY + buttonHeight + 1) {
                // Handle "Up to date" button click - TODO: implement functionality
                return;
            }
        }
        
        // Check for updates switch - only check if visible (matches search filter)
        if (showCheckForUpdates) {
            int switchY = currentY + itemSpacing + 20 - 3;  // Moved up 3px
            int switchX = panelX + 12 + (boxWidth / 2 - switchWidth) / 2;  // panelX + 12 (moved right 2px), centered in left half
            int switchClickY = switchY + (int)(25 * scaleFactor);  // y + 25 from drawToggleSwitch (gap added, scaled)
            
            if (mouseX >= switchX && mouseX <= switchX + switchWidth && mouseY >= switchClickY && mouseY <= switchClickY + switchHeight) {
                checkForUpdates = !checkForUpdates;
                lastCheckForUpdatesToggleTime = System.currentTimeMillis();
                saveConfig();  // Save config when value changes
                return;
            }
            currentY = switchY + getToggleSwitchHeight("Check for updates", "Automatically check for updates on each startup") + 15;
        }
        
        // Auto updates switch - only check if visible (matches search filter)
        if (showAutoUpdates) {
            int autoSwitchY = currentY - 3;  // Moved up 3px
            int switchX = panelX + 12 + (boxWidth / 2 - switchWidth) / 2;
            int autoSwitchClickY = autoSwitchY + (int)(25 * scaleFactor);  // y + 25 from drawToggleSwitch (gap added, scaled)
            
            if (mouseX >= switchX && mouseX <= switchX + switchWidth && mouseY >= autoSwitchClickY && mouseY <= autoSwitchClickY + switchHeight) {
                autoUpdates = !autoUpdates;
                lastAutoUpdatesToggleTime = System.currentTimeMillis();
                saveConfig();  // Save config when value changes
                return;
            }
            currentY = autoSwitchY + getToggleSwitchHeight("Auto updates", "Automatically download new version on each startup") + 15;
        }
        
        // Escape Menu Button switch - only check if visible (matches search filter)
        if (showEscapeMenuButton) {
            int escapeSwitchY = currentY - 3;  // Moved up 3px
            int switchX = panelX + 12 + (boxWidth / 2 - switchWidth) / 2;
            int escapeSwitchClickY = escapeSwitchY + (int)(25 * scaleFactor);  // y + 25 from drawToggleSwitch (gap added, scaled)
            
            if (mouseX >= switchX && mouseX <= switchX + switchWidth && mouseY >= escapeSwitchClickY && mouseY <= escapeSwitchClickY + switchHeight) {
                escapeMenuButton = !escapeMenuButton;
                lastEscapeMenuButtonToggleTime = System.currentTimeMillis();
                saveConfig();  // Save config when value changes
                return;
            }
            currentY = escapeSwitchY + getToggleSwitchHeight("Escape Menu Button", "Adds a WestClient button in the escape menu right next to options") + 15;
        }
        
        // Updating Mod Versions dropdown - only check if visible (matches search filter)
        if (showModVersions) {
            int modVersionsDropdownWidth = (int)(100 * scaleFactor);  // Match drawDropdownMenu (scaled)
            int modVersionsDropdownY = currentY - 3;  // Same gap as drawAboutCategoryContent
            int modVersionsDropdownX = panelX + 12 + (boxWidth / 2 - modVersionsDropdownWidth) / 2;  // panelX + 12, centered in left half
            int modVersionsDropdownClickY = modVersionsDropdownY + (int)(25 * scaleFactor);  // y + 25 from drawDropdownMenu (gap added, scaled)
            
            // Need to account for actual dropdown button width (may be smaller than 100 if constrained)
            int scrollbarSpace = 11;
            int maxDropdownButtonWidth = infoWidth - (modVersionsDropdownX - panelX) - 10 - scrollbarSpace - 2;
            int actualDropdownButtonWidth = Math.min(modVersionsDropdownWidth, maxDropdownButtonWidth);
            
            // Mod Versions dropdown button - EXACT bounds matching drawDropdownMenu
            if (mouseX >= modVersionsDropdownX && mouseX <= modVersionsDropdownX + actualDropdownButtonWidth && mouseY >= modVersionsDropdownClickY && mouseY <= modVersionsDropdownClickY + itemHeight) {
                modVersionsExpanded = !modVersionsExpanded;
                return;
            }
            
            // Mod Versions dropdown options - EXACT bounds (account for scroll offset)
            if (modVersionsExpanded) {
                String[] modVersionsOptions = {"Beta", "Full Release"};
                int optionsStartY = modVersionsDropdownClickY + itemHeight + 1;  // Same as drawDropdownMenu (1px gap)
                for (int i = 0; i < modVersionsOptions.length; i++) {
                    int optionY = optionsStartY + (i * itemHeight);
                    if (mouseX >= modVersionsDropdownX && mouseX <= modVersionsDropdownX + actualDropdownButtonWidth && mouseY >= optionY && mouseY <= optionY + itemHeight) {
                        modVersionsDropdown = i;
                        modVersionsExpanded = false;
                        saveConfig();  // Save config when value changes
                        return;
                    }
                }
            }
            currentY = modVersionsDropdownY + getDropdownMenuHeight("Updating Mod Versions", "Select which version type to update to", 2, modVersionsExpanded) + 15;
        }
        
        // Themes dropdown - only check if visible (matches search filter)
        if (showThemes) {
            int themesDropdownWidth = (int)(100 * scaleFactor);  // Match drawDropdownMenu (scaled)
            int themesDropdownY = currentY - 3;  // Same gap as drawAboutCategoryContent
            int themesDropdownX = panelX + 12 + (boxWidth / 2 - themesDropdownWidth) / 2;  // panelX + 12, centered in left half
            int themesDropdownClickY = themesDropdownY + (int)(25 * scaleFactor);  // y + 25 from drawDropdownMenu (gap added, scaled)
            
            // Need to account for actual dropdown button width (may be smaller than 100 if constrained)
            int scrollbarSpace = 11;
            int maxDropdownButtonWidth = infoWidth - (themesDropdownX - panelX) - 10 - scrollbarSpace - 2;
            int actualThemesDropdownButtonWidth = Math.min(themesDropdownWidth, maxDropdownButtonWidth);
            
            // Themes dropdown button - EXACT bounds matching drawDropdownMenu
            if (mouseX >= themesDropdownX && mouseX <= themesDropdownX + actualThemesDropdownButtonWidth && mouseY >= themesDropdownClickY && mouseY <= themesDropdownClickY + itemHeight) {
                themesExpanded = !themesExpanded;
                return;
            }
            
            // Themes dropdown options - EXACT bounds (account for scroll offset)
            if (themesExpanded) {
                String[] themesOptions = {"Default", "Grey", "Blue", "Red", "Purple", "Halloween", "Christmas", "Custom"};
                int optionsStartY = themesDropdownClickY + itemHeight + 1;  // Same as drawDropdownMenu (1px gap)
                for (int i = 0; i < themesOptions.length; i++) {
                    int optionY = optionsStartY + (i * itemHeight);
                    if (mouseX >= themesDropdownX && mouseX <= themesDropdownX + actualThemesDropdownButtonWidth && mouseY >= optionY && mouseY <= optionY + itemHeight) {
                        themesDropdown = i;
                        themesExpanded = false;
                        applyTheme();  // Apply theme when selection changes
                        saveConfig();  // Save config when value changes
                        return;
                    }
                }
            }
            currentY = themesDropdownY + getDropdownMenuHeight("Themes", "Select your preferred theme", 8, themesExpanded) + 15;
            
            // Custom theme UI click handling - show when Custom theme is selected
            if (themesDropdown == 7) {  // Custom is index 7
                int customThemeY = currentY - 3;
                int customBoxWidth = getBoxWidth(infoWidth) - 6;
                
                // Calculate textbox layout (same as drawCustomThemeUI)
                int usableWidth = customBoxWidth - 20;  // Subtract padding on each side
                int textboxWidth = (int)(usableWidth * 0.25f);  // 25% of usable width
                int totalTextboxWidth = textboxWidth * 3;
                int totalGapWidth = usableWidth - totalTextboxWidth;
                int gapSize = totalGapWidth / 4;  // 4 gaps: before first, between 1-2, between 2-3, after third
                
                int labelY = customThemeY + (int)(8 * scaleFactor);  // Start labels at top (removed title, scaled)
                int textboxY = labelY + (int)(10 * scaleFactor) + (int)(5 * scaleFactor);  // labelHeight + gap (scaled)
                int textboxHeight = (int)(16 * scaleFactor);  // Scaled
                int startX = panelX + 12 + (int)(10 * scaleFactor) + gapSize;
                
                // Primary color textbox
                int primaryX = startX;
                if (mouseX >= primaryX - 1 && mouseX <= primaryX + textboxWidth + 1 && mouseY >= textboxY - 1 && mouseY <= textboxY + textboxHeight + 1) {
                    customThemePrimaryFocused = true;
                    customThemeSecondaryFocused = false;
                    customThemeAccentFocused = false;
                    return;
                }
                
                // Secondary color textbox
                int secondaryX = primaryX + textboxWidth + gapSize;
                if (mouseX >= secondaryX - 1 && mouseX <= secondaryX + textboxWidth + 1 && mouseY >= textboxY - 1 && mouseY <= textboxY + textboxHeight + 1) {
                    customThemePrimaryFocused = false;
                    customThemeSecondaryFocused = true;
                    customThemeAccentFocused = false;
                    return;
                }
                
                // Accent color textbox
                int accentX = secondaryX + textboxWidth + gapSize;
                if (mouseX >= accentX - 1 && mouseX <= accentX + textboxWidth + 1 && mouseY >= textboxY - 1 && mouseY <= textboxY + textboxHeight + 1) {
                    customThemePrimaryFocused = false;
                    customThemeSecondaryFocused = false;
                    customThemeAccentFocused = true;
                    return;
                }
                
                // Click outside textboxes - unfocus all
                customThemePrimaryFocused = false;
                customThemeSecondaryFocused = false;
                customThemeAccentFocused = false;
            }
        }
        
        // External software dropdown - only check if visible (matches search filter)
        if (showExternalSoftware) {
            int dropdownY = currentY - 3;  // Moved up 3px
            int externalDropdownX = panelX + 12;  // panelX + 12
            // Calculate box height (EXACT same as drawExternalSoftwareDropdown - boxHeight = 25)
            int externalBoxHeight = 25;  // EXACT match to drawExternalSoftwareDropdown boxHeight
            int externalBoxWidth = getBoxWidth(infoWidth) - 6;  // Use getBoxWidth for responsive sizing (2px less wide to the right)
            
            // Entire external software UI box is clickable to toggle expanded state - EXACT bounds matching drawExternalSoftwareDropdown
            if (mouseX >= externalDropdownX && mouseX <= externalDropdownX + externalBoxWidth && 
                mouseY >= dropdownY && mouseY <= dropdownY + externalBoxHeight) {
                externalSoftwareExpanded = !externalSoftwareExpanded;
                return;
            }
            
            // External software nested UIs - click handling for source buttons (when expanded) - same structure as Credits dropdown
            if (externalSoftwareExpanded) {
                String[] options = {"Nothing", "TBD", "Hypixel API"};
                int nestedUIsStartY = dropdownY + externalBoxHeight + 10;  // 10px gap below main UI (same as Credits dropdown)
                int nestedUIGap = 10;
                int nestedUIWidth = (int)(externalBoxWidth * 0.9f);
                int nestedUIHeight = 50;
                int scrollbarSpace = 11;
                int maxNestedUIWidth = infoWidth - (externalDropdownX - panelX) - 20 - scrollbarSpace;
                if (nestedUIWidth > maxNestedUIWidth) {
                    nestedUIWidth = maxNestedUIWidth;
                }
                int nestedUIX = externalDropdownX + (externalBoxWidth - nestedUIWidth) / 2;
                if (nestedUIX + nestedUIWidth > panelX + infoWidth - 10 - scrollbarSpace) {
                    nestedUIX = panelX + infoWidth - 10 - scrollbarSpace - nestedUIWidth;
                }
                
                for (int i = 0; i < options.length; i++) {
                    int nestedUIYScreen = nestedUIsStartY + (i * (nestedUIHeight + nestedUIGap));
                    // Check if click is on button (same structure as Credits nested UI)
                    int buttonWidth = (int)(70 * scaleFactor);
                    int buttonHeight = (int)(16 * scaleFactor);
                    int buttonX = nestedUIX + (nestedUIWidth / 2 - buttonWidth) / 2;
                    int titleY = nestedUIYScreen + (int)(8 * scaleFactor);
                    int buttonY = titleY + (int)(16 * scaleFactor);  // Moved down 4px more (same as Credits)
                    if (mouseX >= buttonX - 1 && mouseX <= buttonX + buttonWidth + 1 && 
                        mouseY >= buttonY - 1 && mouseY <= buttonY + buttonHeight + 1) {
                        // Source button clicked - handle here if needed
                        return;
                    }
                }
            }
        }
    }

    private boolean handleCategoryClick(int mouseX, int mouseY) {
        // Use same scaling logic as drawCategoryPanel
        int borderThickness = getBorderThickness();
        int topBorderThickness = getTopBorderThickness();
        int categoryWidth = getCategoryWidth();
        int infoWidth = getInfoWidth();
        int gap = getGap();
        int totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        // Add minimum margins to prevent UI from touching screen edges
        int margin = Math.max(MIN_MARGIN, (int)(MIN_MARGIN * getScaleFactor()));
        int maxWidth = field_146294_l - (margin * 2);
        // If UI is too wide, scale it down
        if (totalWidth > maxWidth) {
            float scale = (float)maxWidth / totalWidth;
            categoryWidth = (int)(categoryWidth * scale);
            infoWidth = (int)(infoWidth * scale);
            gap = (int)(gap * scale);
            totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        }
        int baseX = Math.max(margin, (field_146294_l - totalWidth) / 2);
        int panelWidth = categoryWidth;
        int fullHeight = field_146295_m - getFullHeightOffset();
        int minPanelHeight = scale(40);
        int panelHeight = Math.max(minPanelHeight, (int) (fullHeight * Math.max(0.05f, openProgress))) - borderThickness - topBorderThickness;
        int panelX = baseX + borderThickness;
        int totalPanelHeight = panelHeight + borderThickness + topBorderThickness;
        int panelY = (field_146295_m - totalPanelHeight) / 2 + topBorderThickness;

        // Include border in click detection
        if (mouseX < panelX - borderThickness || mouseX > panelX + panelWidth + borderThickness || 
            mouseY < panelY - topBorderThickness || mouseY > panelY + panelHeight + borderThickness) {
            return false;
        }

        int contentPadding = 10;
        int contentTop = panelY + contentPadding;
        int contentBottom = panelY + panelHeight - contentPadding;
        int rowHeight = 20;
        // Use filtered list if searching
        List<CategoryEntry> categoriesToCheck = searchText.isEmpty() ? categories : filteredCategories;
        int startY = contentTop - (int)scrollOffset;  // Account for scroll offset
        int rowY = startY;
        
        for (int i = 0; i < categoriesToCheck.size(); i++) {
            CategoryEntry entry = categoriesToCheck.get(i);
            // Find original index
            int originalIndex = categories.indexOf(entry);
            
            // Check if clicking on main category (within content bounds)
            // Only check if mouseY is within the row bounds AND within content area
            if (mouseY >= contentTop && mouseY <= contentBottom) {
                if (mouseY >= rowY && mouseY < rowY + rowHeight) {
                    // Always select the main category
                    selectedCategory = originalIndex;
                    selectedSubCategory = "";
                    if (entry.hasChildren()) {
                        // If it has children, toggle the dropdown
                        entry.expanded = !entry.expanded;
                }
                return true;
                }
            }
            rowY += rowHeight;
            
            // Check if clicking on subcategory (within content bounds)
            if (entry.expanded && entry.hasChildren()) {
                for (String sub : entry.children) {
                    if (mouseY >= contentTop && mouseY <= contentBottom) {
                        if (mouseY >= rowY && mouseY < rowY + rowHeight) {
                            selectedCategory = originalIndex;
                        selectedSubCategory = sub;
                        return true;
                        }
                    }
                    rowY += rowHeight;
                }
            }
        }
        return false;
    }

    @Override
    protected void func_73869_a(char typedChar, int keyCode) throws IOException {
        // Handle custom theme textbox input
        if (customThemePrimaryFocused || customThemeSecondaryFocused || customThemeAccentFocused) {
            String currentValue = customThemePrimaryFocused ? customPrimaryColor : (customThemeSecondaryFocused ? customSecondaryColor : customAccentColor);
            
        if (keyCode == Keyboard.KEY_ESCAPE) {
                customThemePrimaryFocused = false;
                customThemeSecondaryFocused = false;
                customThemeAccentFocused = false;
                return;
            } else if (keyCode == Keyboard.KEY_BACK) {
                if (currentValue.length() > 0) {
                    String newValue = currentValue.substring(0, currentValue.length() - 1);
                    if (customThemePrimaryFocused) {
                        customPrimaryColor = newValue;
                    } else if (customThemeSecondaryFocused) {
                        customSecondaryColor = newValue;
                    } else {
                        customAccentColor = newValue;
                    }
                    applyTheme();  // Apply theme when color changes
                    saveConfig();
                }
                return;
            } else if ((typedChar >= '0' && typedChar <= '9') || (typedChar >= 'a' && typedChar <= 'f') || (typedChar >= 'A' && typedChar <= 'F')) {
                if (currentValue.length() < 6) {  // Hex color is 6 characters
                    String newValue = currentValue + typedChar;
                    if (customThemePrimaryFocused) {
                        customPrimaryColor = newValue;
                    } else if (customThemeSecondaryFocused) {
                        customSecondaryColor = newValue;
                    } else {
                        customAccentColor = newValue;
                    }
                    applyTheme();  // Apply theme when color changes
                    saveConfig();
                }
                return;
            }
        }
        
        if (searchbarFocused) {
            // Handle Ctrl+A (Select All) - check for Ctrl+A combo
            boolean ctrlPressed = Keyboard.isKeyDown(Keyboard.KEY_LCONTROL) || Keyboard.isKeyDown(Keyboard.KEY_RCONTROL);
            if (ctrlPressed && (keyCode == Keyboard.KEY_A || typedChar == 1)) {
                // Select all functionality - for now just keep the text, selection highlighting would require more complex implementation
                return;
            }
            // Handle Ctrl+C (Copy) - check for Ctrl+C combo
            if (ctrlPressed && (keyCode == Keyboard.KEY_C || typedChar == 3)) {
                if (!searchText.isEmpty()) {
                    GuiScreen.func_146275_d(searchText);
                }
                return;
            }
            // Handle Ctrl+V (Paste) - check for Ctrl+V combo
            if (ctrlPressed && (keyCode == Keyboard.KEY_V || typedChar == 22)) {
                String clipboard = GuiScreen.func_146277_j();
                if (clipboard != null && !clipboard.isEmpty()) {
                    // Limit pasted text to 50 characters
                    String textToPaste = clipboard;
                    if (textToPaste.length() > 50) {
                        textToPaste = textToPaste.substring(0, 50);
                    }
                    // Only allow valid characters (letters, digits, spaces, and common symbols)
                    StringBuilder filtered = new StringBuilder();
                    for (char c : textToPaste.toCharArray()) {
                        if (Character.isLetterOrDigit(c) || Character.isSpaceChar(c) || c == '_' || c == '-' || c == '.') {
                            filtered.append(c);
                        }
                    }
                    searchText = filtered.toString();
                    filterCategories();  // Update filtered categories
                    // Reset scroll offset when search changes so items start at top
                    infoScrollOffset = 0f;
                    targetInfoScrollOffset = 0f;
                }
                return;
            }
            if (keyCode == Keyboard.KEY_ESCAPE) {
                searchbarFocused = false;
                return;
            } else if (keyCode == Keyboard.KEY_BACK) {
                if (searchText.length() > 0) {
                    searchText = searchText.substring(0, searchText.length() - 1);
                    filterCategories();  // Update filtered categories
                    // Reset scroll offset when search changes so items start at top
                    infoScrollOffset = 0f;
                    targetInfoScrollOffset = 0f;
                }
                return;
            } else if (keyCode == Keyboard.KEY_RETURN || keyCode == Keyboard.KEY_NUMPADENTER) {
                searchbarFocused = false;
                return;
            } else if (Character.isLetterOrDigit(typedChar) || Character.isSpaceChar(typedChar) || 
                       typedChar == '_' || typedChar == '-' || typedChar == '.') {
                if (searchText.length() < 50) {  // Limit search text length
                    searchText += typedChar;
                    filterCategories();  // Update filtered categories
                    // Reset scroll offset when search changes so items start at top
                    infoScrollOffset = 0f;
                    targetInfoScrollOffset = 0f;
                }
                return;
            }
        }
        
        if (keyCode == Keyboard.KEY_ESCAPE) {
            if (searchbarFocused || customThemePrimaryFocused || customThemeSecondaryFocused || customThemeAccentFocused) {
                searchbarFocused = false;
                customThemePrimaryFocused = false;
                customThemeSecondaryFocused = false;
                customThemeAccentFocused = false;
            } else {
            field_146297_k.func_147108_a(null);
            field_146297_k.func_71381_h();
            }
        }
    }
    
    @Override
    public void func_146274_d() throws IOException {
        super.func_146274_d();
        int wheel = org.lwjgl.input.Mouse.getEventDWheel();
        
        // Get mouse position
        int mouseX = org.lwjgl.input.Mouse.getEventX() * field_146294_l / field_146297_k.field_71443_c;
        int mouseY = field_146295_m - org.lwjgl.input.Mouse.getEventY() * field_146295_m / field_146297_k.field_71440_d - 1;
        
        // Handle scroll for info panel - only if mouse is over info panel
        if (wheel != 0 && ((selectedCategory == 0 && !categories.isEmpty() && categories.get(0).name.equals("About")) || 
                           (selectedCategory == 18 && !categories.isEmpty() && categories.get(18).name.equals("Dev")) ||
                           (selectedCategory == 16 && !categories.isEmpty() && categories.get(16).name.equals("Inventory")) ||
                           (selectedCategory == 1 && !categories.isEmpty() && categories.get(1).name.equals("GUI")))) {
            // Use same scaling logic as drawInfoPanel
            int borderThickness = getBorderThickness();
            int topBorderThickness = getTopBorderThickness();
            int categoryWidth = getCategoryWidth();
            int infoWidth = getInfoWidth();
            int gap = getGap();
            int totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
            int margin = Math.max(MIN_MARGIN, (int)(MIN_MARGIN * getScaleFactor()));
            int maxWidth = field_146294_l - (margin * 2);
            if (totalWidth > maxWidth) {
                float scale = (float)maxWidth / totalWidth;
                categoryWidth = (int)(categoryWidth * scale);
                infoWidth = (int)(infoWidth * scale);
                gap = (int)(gap * scale);
                totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
            }
            int baseX = Math.max(margin, (field_146294_l - totalWidth) / 2);
            int panelX = baseX + categoryWidth + gap + (borderThickness * 2);
            int panelWidth = infoWidth;
            int fullHeight = field_146295_m - getFullHeightOffset();
            int minPanelHeight = scale(40);
            int panelHeight = Math.max(minPanelHeight, (int) (fullHeight * Math.max(0.05f, openProgress))) - borderThickness - topBorderThickness;
            int totalPanelHeight = panelHeight + borderThickness + topBorderThickness;
            int panelY = (field_146295_m - totalPanelHeight) / 2 + topBorderThickness;
            
            // Only scroll if mouse is over info panel (including border and searchbar area)
            // Allow scrolling even when searchbar is focused - check if mouse is over panel or searchbar area
            int searchBarWidth = scale(120);
            int searchBarPadding = 10;
            int searchBarX = panelX + panelWidth - searchBarWidth - searchBarPadding;
            int searchBarHeight = 13;
            int searchBarY = panelY - topBorderThickness + (topBorderThickness - searchBarHeight) / 2;
            boolean mouseOverSearchbar = mouseX >= searchBarX && mouseX <= searchBarX + searchBarWidth && 
                                        mouseY >= searchBarY && mouseY <= searchBarY + searchBarHeight;
            if ((mouseX >= panelX - borderThickness && mouseX <= panelX + panelWidth + borderThickness && 
                mouseY >= panelY - topBorderThickness && mouseY <= panelY + panelHeight + borderThickness) ||
                mouseOverSearchbar) {
                int contentPadding = 10;
                int contentTop = panelY + contentPadding;
                int contentBottom = panelY + panelHeight - 10;
                int contentHeight = contentBottom - contentTop;
                
                // Calculate total content height based on filtered elements (same logic as scrollbar calculation)
                String searchLower = searchText.toLowerCase();
                boolean showCheckForUpdates = searchText.isEmpty() || "check for updates".toLowerCase().contains(searchLower) || "check".contains(searchLower) || "update".contains(searchLower);
                boolean showAutoUpdates = searchText.isEmpty() || "auto updates".toLowerCase().contains(searchLower) || "auto".contains(searchLower) || "update".contains(searchLower);
                boolean showEscapeMenuButton = searchText.isEmpty() || "escape menu button".toLowerCase().contains(searchLower) || "escape".contains(searchLower) || "menu".contains(searchLower) || "button".contains(searchLower);
                boolean showModVersions = searchText.isEmpty() || "updating mod versions".toLowerCase().contains(searchLower) || "mod versions".contains(searchLower) || "versions".contains(searchLower) || "beta".contains(searchLower) || "full release".contains(searchLower);
                boolean showThemes = searchText.isEmpty() || "themes".toLowerCase().contains(searchLower) || "theme".contains(searchLower);
                boolean showExternalSoftware = searchText.isEmpty() || "used external software".toLowerCase().contains(searchLower) || "external".contains(searchLower) || "software".contains(searchLower);
                
                int startY = contentTop + contentPadding + 10;  // Moved up 10px (was +20)
                int itemSpacing = 46;  // Increased gap between UIs
                // Calculate totalContentHeight based only on visible element heights, not Y positions
                int totalContentHeight = 20;  // Top padding for version/button area
                
                if (showCheckForUpdates) {
                    totalContentHeight += 25 + 20;  // itemSpacing + initial gap
                    totalContentHeight += getToggleSwitchHeight("Check for updates", "Automatically check for updates on each startup");
                }
                
                if (showAutoUpdates) {
                    totalContentHeight += 15;  // Gap between elements
                    totalContentHeight += getToggleSwitchHeight("Auto updates", "Automatically download new version on each startup");
                }
                
                if (showEscapeMenuButton) {
                    totalContentHeight += 15;  // Gap between elements
                    totalContentHeight += getToggleSwitchHeight("Escape Menu Button", "Adds a WestClient button in the escape menu right next to options");
                }
                
                if (showModVersions) {
                    totalContentHeight += 15;  // Gap between elements
                    totalContentHeight += getDropdownMenuHeight("Updating Mod Versions", "Select which version type to update to", 2, modVersionsExpanded);
                }
                
                if (showThemes) {
                    totalContentHeight += 15;  // Gap between elements
                    totalContentHeight += getDropdownMenuHeight("Themes", "Select your preferred theme", 8, themesExpanded);
                    // Custom theme UI - show when Custom theme is selected
                    if (themesDropdown == 7) {  // Custom is index 7
                        totalContentHeight += 15;  // Gap
                        totalContentHeight += getCustomThemeUIHeight();
                    }
                }
                
                if (showExternalSoftware) {
                    totalContentHeight += 15;  // Gap between elements
                    int externalBoxHeight = 25;  // Base height of external software dropdown box
                    totalContentHeight += externalBoxHeight;
                    if (externalSoftwareExpanded) {
                        int nestedUIHeight = 50;
                        int nestedUIGap = 10;
                        totalContentHeight += 10;  // Gap below main UI (same as Credits dropdown)
                        totalContentHeight += nestedUIHeight * 3 + nestedUIGap * 2;  // 3 options (Nothing, TBD, Hypixel API)
                    }
                }
                
                // Add bottom padding
                totalContentHeight += 10;
                
                if (totalContentHeight <= 20) {
                    totalContentHeight = contentHeight;
                }
                
                int maxScroll = Math.max(0, totalContentHeight - contentHeight);
                targetInfoScrollOffset -= wheel / 120 * 15;  // Reduced scroll amount for smoother scrolling
                targetInfoScrollOffset = Math.max(0, Math.min(targetInfoScrollOffset, maxScroll));
                return;
            }
        }
        
        // Handle scroll for category panel - only if mouse is over category panel
        if (wheel != 0) {
            // Use same scaling logic as drawCategoryPanel
            int borderThickness = getBorderThickness();
            int topBorderThickness = getTopBorderThickness();
            int categoryWidth = getCategoryWidth();
            int infoWidth = getInfoWidth();
            int gap = getGap();
            int totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
            int margin = Math.max(MIN_MARGIN, (int)(MIN_MARGIN * getScaleFactor()));
            int maxWidth = field_146294_l - (margin * 2);
            if (totalWidth > maxWidth) {
                float scale = (float)maxWidth / totalWidth;
                categoryWidth = (int)(categoryWidth * scale);
                infoWidth = (int)(infoWidth * scale);
                gap = (int)(gap * scale);
                totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
            }
            int baseX = Math.max(margin, (field_146294_l - totalWidth) / 2);
            int panelWidth = categoryWidth;
            int fullHeight = field_146295_m - getFullHeightOffset();
            int minPanelHeight = scale(40);
            int panelHeight = Math.max(minPanelHeight, (int) (fullHeight * Math.max(0.05f, openProgress))) - borderThickness - topBorderThickness;
            int panelX = baseX + borderThickness;
            int totalPanelHeight = panelHeight + borderThickness + topBorderThickness;
            int panelY = (field_146295_m - totalPanelHeight) / 2 + topBorderThickness;
            
            // Only scroll if mouse is over category panel (including border)
            if (mouseX >= panelX - borderThickness && mouseX <= panelX + panelWidth + borderThickness && 
                mouseY >= panelY - topBorderThickness && mouseY <= panelY + panelHeight + borderThickness) {
                targetScrollOffset -= wheel / 120 * 15;  // Reduced scroll amount for smoother scrolling
                int contentPadding = 10;
                int contentTop = panelY + contentPadding;
                int contentBottom = panelY + panelHeight - contentPadding;
                int contentHeight = contentBottom - contentTop;
                
                int rowHeight = 20;
                // Calculate total content height using filtered list (when searching)
                List<CategoryEntry> categoriesToCalculate = searchText.isEmpty() ? categories : filteredCategories;
                int totalContentHeight = 0;
                for (CategoryEntry entry : categoriesToCalculate) {
                    totalContentHeight += rowHeight;
                    if (entry.expanded && entry.hasChildren()) {
                        totalContentHeight += entry.children.size() * rowHeight;
                    }
                }
                
                int maxScroll = Math.max(0, totalContentHeight - contentHeight);
                // Reset scroll if filtered content is smaller than current scroll position
                if (targetScrollOffset > maxScroll) {
                    targetScrollOffset = maxScroll;
                }
                if (scrollOffset > maxScroll) {
                    scrollOffset = maxScroll;
                }
                targetScrollOffset = Math.max(0, Math.min(targetScrollOffset, maxScroll));
            }
        }
    }

    @Override
    public boolean func_73868_f() {
        return false;
    }

    private int getToggleSwitchHeight(String label, String description) {
        FontRenderer fr = field_146289_q;
        List<String> descLines = fr.func_78271_c(description, 140);
        int descHeight = Math.min(descLines.size(), 2) * 10;
        return Math.max(35, 15 + 18 + descHeight + 5);  // switchHeight = 18
    }
    
    private int getDropdownMenuHeight(String label, String description, int optionCount, boolean expanded) {
        FontRenderer fr = field_146289_q;
        List<String> descLines = fr.func_78271_c(description, 140);
        int descHeight = Math.min(descLines.size(), 2) * 10;
        int itemHeight = 16;
        int baseHeight = Math.max(35, 15 + itemHeight + descHeight + 5);
        // If expanded, add height for options (moved down 1px + options height)
        if (expanded && optionCount > 0) {
            int optionsHeight = optionCount * itemHeight;
            int gap = 1;  // Gap between button and options (1px)
            return baseHeight + gap + optionsHeight;
        }
        return baseHeight;
    }
    
    private void drawAboutCategoryContent(int panelX, int panelY, int panelWidth, int panelHeight, int mouseX, int mouseY) {
        int contentPadding = 10;
        int contentTop = panelY + 10;
        int contentBottom = panelY + panelHeight - 10;
        int contentHeight = contentBottom - contentTop;
        int startY = contentTop - (int)infoScrollOffset + contentPadding + 10;  // Moved up 10px (was +20)
        int itemSpacing = 45;  // Increased gap between UIs
        FontRenderer fr = field_146289_q;
        
        // Ensure content fits within panel bounds
        int maxContentWidth = panelWidth - 20;
        int maxContentX = panelX + panelWidth - 10;
        
        // Filter UI elements based on search text
        String searchLower = searchText.toLowerCase();
        boolean showVersion = searchText.isEmpty() || "1.0.0".toLowerCase().contains(searchLower) || "version".contains(searchLower);
        boolean showUpToDate = searchText.isEmpty() || "up to date".toLowerCase().contains(searchLower) || "update".contains(searchLower);
        boolean showCheckForUpdates = searchText.isEmpty() || "check for updates".toLowerCase().contains(searchLower) || "check".contains(searchLower) || "update".contains(searchLower);
        boolean showAutoUpdates = searchText.isEmpty() || "auto updates".toLowerCase().contains(searchLower) || "auto".contains(searchLower) || "update".contains(searchLower);
        boolean showModVersions = searchText.isEmpty() || "updating mod versions".toLowerCase().contains(searchLower) || "mod versions".contains(searchLower) || "versions".contains(searchLower) || "beta".contains(searchLower) || "full release".contains(searchLower);
        boolean showThemes = searchText.isEmpty() || "themes".toLowerCase().contains(searchLower) || "theme".contains(searchLower);
        boolean showExternalSoftware = searchText.isEmpty() || "used external software".toLowerCase().contains(searchLower) || "external".contains(searchLower) || "software".contains(searchLower);
        
        int currentY = startY;
        
        // Version text - make it BIGGER using GL scaling (scrolls with content) - only show if matches search
        if (showVersion) {
            // Extract version number from VERSION (e.g., "0.0.1-mc1.8.9" -> "0.0.1")
            String versionText = WestClientMod.VERSION.split("-")[0];
            int versionX = panelX + (panelWidth - fr.func_78256_a(versionText)) / 2 - 15;  // More to the left
            int versionY = currentY - 5;  // currentY already accounts for scroll offset, just move up 5px
            // Use GL scaling to make text bigger (2x scale - bigger font size)
            org.lwjgl.opengl.GL11.glPushMatrix();
            org.lwjgl.opengl.GL11.glScalef(2.0f, 2.0f, 1.0f);  // Scale up 2x (bigger font size)
            int scaledX = (int)(versionX / 2.0f);
            int scaledY = (int)(versionY / 2.0f);
            fr.func_78276_b(versionText, scaledX, scaledY, 0xFF00FF00);  // Bright green
            org.lwjgl.opengl.GL11.glPopMatrix();
            // Don't add space - version text doesn't take up vertical space
        }
        
        // Up to date button - far right at the top, moved left of scrollbar (scrolls with content) - moved up and 3px left - only show if matches search
        if (showUpToDate) {
            float scaleFactor = getScaleFactor();
            // Determine button text to calculate width
            String buttonText = "Up to date";
            if (updateStatus == UpdateStatus.OUT_OF_DATE) {
                buttonText = "Out of date";
            }
            int buttonTextWidth = (int)(fr.func_78256_a(buttonText) * scaleFactor);
            int buttonWidth = Math.max((int)(80 * scaleFactor), buttonTextWidth + (int)(10 * scaleFactor));  // Scale for smaller screens, ensure it fits text
            int buttonHeight = (int)(16 * scaleFactor);  // Scale for smaller screens
            int scrollbarWidth = 3;
            int scrollbarGap = 8;
            int buttonX = panelX + panelWidth - 10 - scrollbarWidth - scrollbarGap - buttonWidth - 3;  // Left of scrollbar, moved 3px left
            int buttonY = currentY - 5 - 3 - 2;  // Moved up a tiny bit more (2px)
            // Button outer shadow (1px dark) - draw right and bottom FIRST, then top and left lighter border
            // Draw outer shadow right side (1px dark) - added 1px at top, removed bottom px, no gap
            Gui.func_73734_a(buttonX + buttonWidth + 1, buttonY - 1, buttonX + buttonWidth + 2, buttonY + buttonHeight + 1, SHADOW_OUTER_DARK);
            // Draw outer shadow bottom side (1px dark) - full length, no gap, add 1px on left, extends 3px more to right
            Gui.func_73734_a(buttonX - 1, buttonY + buttonHeight + 1, buttonX + buttonWidth + 5, buttonY + buttonHeight + 2, SHADOW_OUTER_DARK);
            // Draw 2px shadow offset 2px to the right (on right side) - removed bottom px
            Gui.func_73734_a(buttonX + buttonWidth + 2, buttonY, buttonX + buttonWidth + 4, buttonY + buttonHeight + 1, SHADOW_OUTER_DARK);
            // Draw 1px shadow offset 4px to the right (follows pattern of 2px shadow) - removed bottom px
            Gui.func_73734_a(buttonX + buttonWidth + 4, buttonY, buttonX + buttonWidth + 5, buttonY + buttonHeight + 1, SHADOW_OUTER_DARK);
            // Draw 2px shadow offset 2px down (on bottom side) - extends 3px more to right
            Gui.func_73734_a(buttonX, buttonY + buttonHeight + 2, buttonX + buttonWidth + 5, buttonY + buttonHeight + 4, SHADOW_OUTER_DARK);
            // Draw 1px shadow offset 4px down (follows pattern of 2px shadow) - extends 3px more to right for corner
            Gui.func_73734_a(buttonX, buttonY + buttonHeight + 4, buttonX + buttonWidth + 5, buttonY + buttonHeight + 5, SHADOW_OUTER_DARK);
            // Draw outer lighter border (top and left) - top shadow starts 1px less to the left
            Gui.func_73734_a(buttonX - 1, buttonY - 2, buttonX + buttonWidth + 2, buttonY - 1, ACCENT_COLOR);
            Gui.func_73734_a(buttonX - 2, buttonY - 2, buttonX - 1, buttonY + buttonHeight + 2, ACCENT_COLOR);
            // Button border (drawn first) - draw all sides explicitly
            Gui.func_73734_a(buttonX - 1, buttonY - 1, buttonX + buttonWidth + 1, buttonY, PANEL_BORDER);  // Top border
            Gui.func_73734_a(buttonX - 1, buttonY + buttonHeight, buttonX + buttonWidth + 1, buttonY + buttonHeight + 1, PANEL_BORDER);  // Bottom border
            Gui.func_73734_a(buttonX - 1, buttonY - 1, buttonX, buttonY + buttonHeight + 1, PANEL_BORDER);  // Left border
            Gui.func_73734_a(buttonX + buttonWidth, buttonY - 1, buttonX + buttonWidth + 1, buttonY + buttonHeight + 1, PANEL_BORDER);  // Right border
            // Button background (using border color)
            Gui.func_73734_a(buttonX, buttonY, buttonX + buttonWidth, buttonY + buttonHeight, PANEL_BORDER);
            // Button text - show "Up to date" or "Out of date" based on status (already determined above for width calculation)
            int textColor = TEXT_BASE;
            if (updateStatus == UpdateStatus.OUT_OF_DATE) {
                textColor = 0xFFFF5555;  // Red color for out of date
            }
            
            org.lwjgl.opengl.GL11.glPushMatrix();
            org.lwjgl.opengl.GL11.glScalef(scaleFactor, scaleFactor, 1.0f);
            int scaledButtonX = (int)(buttonX / scaleFactor);
            int scaledButtonY = (int)(buttonY / scaleFactor);
            int scaledButtonTextWidth = fr.func_78256_a(buttonText);  // Unscaled width for drawing (will be scaled by GL)
            fr.func_78276_b(buttonText, scaledButtonX + (int)((buttonWidth / scaleFactor - scaledButtonTextWidth) / 2), scaledButtonY + (int)(4 / scaleFactor), textColor);
            org.lwjgl.opengl.GL11.glPopMatrix();
            // Don't add space - button is at top, doesn't affect positioning
        }
        
        // Update status UI - only show when updating (CHECKING, DOWNLOADING, or DOWNLOADED)
        if (showUpToDate && (updateStatus == UpdateStatus.CHECKING || updateStatus == UpdateStatus.DOWNLOADING || updateStatus == UpdateStatus.DOWNLOADED)) {
            float scaleFactor = getScaleFactor();
            int statusBoxWidth = (int)(100 * scaleFactor);
            int statusBoxHeight = (int)(16 * scaleFactor);
            int scrollbarWidth = 3;
            int scrollbarGap = 8;
            int statusBoxX = panelX + panelWidth - 10 - scrollbarWidth - scrollbarGap - statusBoxWidth - 3;
            int statusBoxY = currentY - 5 - 3 - 2 + (int)(20 * scaleFactor);  // Below the "Up to date" button
            
            String statusText = "";
            int statusTextColor = TEXT_BASE;
            if (updateStatus == UpdateStatus.CHECKING) {
                statusText = "Checking...";
                statusTextColor = 0xFFFFFF55;  // Yellow
            } else if (updateStatus == UpdateStatus.DOWNLOADING) {
                statusText = "Updating...";
                statusTextColor = 0xFF55FFFF;  // Cyan
            } else if (updateStatus == UpdateStatus.DOWNLOADED) {
                statusText = "Updated";
                statusTextColor = 0xFF55FF55;  // Green
            }
            
            // Draw status box background and border (same style as button)
            Gui.func_73734_a(statusBoxX + statusBoxWidth + 1, statusBoxY - 1, statusBoxX + statusBoxWidth + 2, statusBoxY + statusBoxHeight + 1, SHADOW_OUTER_DARK);
            Gui.func_73734_a(statusBoxX - 1, statusBoxY + statusBoxHeight + 1, statusBoxX + statusBoxWidth + 5, statusBoxY + statusBoxHeight + 2, SHADOW_OUTER_DARK);
            Gui.func_73734_a(statusBoxX + statusBoxWidth + 2, statusBoxY, statusBoxX + statusBoxWidth + 4, statusBoxY + statusBoxHeight + 1, SHADOW_OUTER_DARK);
            Gui.func_73734_a(statusBoxX + statusBoxWidth + 4, statusBoxY, statusBoxX + statusBoxWidth + 5, statusBoxY + statusBoxHeight + 1, SHADOW_OUTER_DARK);
            Gui.func_73734_a(statusBoxX, statusBoxY + statusBoxHeight + 2, statusBoxX + statusBoxWidth + 5, statusBoxY + statusBoxHeight + 4, SHADOW_OUTER_DARK);
            Gui.func_73734_a(statusBoxX, statusBoxY + statusBoxHeight + 4, statusBoxX + statusBoxWidth + 5, statusBoxY + statusBoxHeight + 5, SHADOW_OUTER_DARK);
            Gui.func_73734_a(statusBoxX - 1, statusBoxY - 2, statusBoxX + statusBoxWidth + 2, statusBoxY - 1, ACCENT_COLOR);
            Gui.func_73734_a(statusBoxX - 2, statusBoxY - 2, statusBoxX - 1, statusBoxY + statusBoxHeight + 2, ACCENT_COLOR);
            Gui.func_73734_a(statusBoxX - 1, statusBoxY - 1, statusBoxX + statusBoxWidth + 1, statusBoxY, PANEL_BORDER);
            Gui.func_73734_a(statusBoxX - 1, statusBoxY + statusBoxHeight, statusBoxX + statusBoxWidth + 1, statusBoxY + statusBoxHeight + 1, PANEL_BORDER);
            Gui.func_73734_a(statusBoxX - 1, statusBoxY - 1, statusBoxX, statusBoxY + statusBoxHeight + 1, PANEL_BORDER);
            Gui.func_73734_a(statusBoxX + statusBoxWidth, statusBoxY - 1, statusBoxX + statusBoxWidth + 1, statusBoxY + statusBoxHeight + 1, PANEL_BORDER);
            Gui.func_73734_a(statusBoxX, statusBoxY, statusBoxX + statusBoxWidth, statusBoxY + statusBoxHeight, PANEL_BORDER);
            
            // Draw status text
            org.lwjgl.opengl.GL11.glPushMatrix();
            org.lwjgl.opengl.GL11.glScalef(scaleFactor, scaleFactor, 1.0f);
            int scaledStatusBoxX = (int)(statusBoxX / scaleFactor);
            int scaledStatusBoxY = (int)(statusBoxY / scaleFactor);
            int statusTextWidth = fr.func_78256_a(statusText);
            fr.func_78276_b(statusText, scaledStatusBoxX + (int)((statusBoxWidth / scaleFactor - statusTextWidth) / 2), scaledStatusBoxY + (int)(4 / scaleFactor), statusTextColor);
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
        
        // Check for updates switch - below button (with gap, moved down) - moved 3px up and 2px right - only show if matches search
        if (showCheckForUpdates) {
            int switchY = currentY + itemSpacing + 20 - 3;  // Moved up 3px
            drawToggleSwitch(panelX + 12, switchY, "Check for updates", "Automatically check for updates on each startup", checkForUpdates, true);
            currentY = switchY + getToggleSwitchHeight("Check for updates", "Automatically check for updates on each startup") + 15;
        }
        
        // Auto updates switch - below check for updates (with gap) - moved 3px up and 2px right - only show if matches search
        if (showAutoUpdates) {
            int autoSwitchY = currentY - 3;  // Gap between elements, moved up 3px
            drawToggleSwitch(panelX + 12, autoSwitchY, "Auto updates", "Automatically download new version on each startup", autoUpdates, false);
            currentY = autoSwitchY + getToggleSwitchHeight("Auto updates", "Automatically download new version on each startup") + 15;
        }
        
        // Escape Menu Button switch - below auto updates (with gap) - moved 3px up and 2px right - only show if matches search
        boolean showEscapeMenuButton = searchText.isEmpty() || "escape menu button".toLowerCase().contains(searchLower) || "escape".contains(searchLower) || "menu".contains(searchLower) || "button".contains(searchLower);
        if (showEscapeMenuButton) {
            int escapeSwitchY = currentY - 3;  // Gap between elements, moved up 3px
            drawToggleSwitch(panelX + 12, escapeSwitchY, "Escape Menu Button", "Adds a WestClient button in the escape menu right next to options", escapeMenuButton, false);
            currentY = escapeSwitchY + getToggleSwitchHeight("Escape Menu Button", "Adds a WestClient button in the escape menu right next to options") + 15;
        }
        
        // Updating Mod Versions dropdown - below escape menu button (with gap) - moved 3px up and 2px right - only show if matches search
        if (showModVersions) {
            int modVersionsDropdownY = currentY - 3;  // Same gap as other UIs
            String[] modVersionsOptions = {"Beta", "Full Release"};
            drawDropdownMenu(panelX + 12, modVersionsDropdownY, "Updating Mod Versions", "Select which version type to update to", modVersionsOptions, modVersionsDropdown, modVersionsExpanded, mouseX, mouseY);
            currentY = modVersionsDropdownY + getDropdownMenuHeight("Updating Mod Versions", "Select which version type to update to", modVersionsOptions.length, modVersionsExpanded) + 15;  // Use modVersionsExpanded to push UIs down
        }
        
        // Themes dropdown - below mod versions (with gap) - moved 3px up and 2px right - only show if matches search
        if (showThemes) {
            int themesDropdownY = currentY - 3;  // Same gap as other UIs
            String[] themesOptions = {"Default", "Grey", "Blue", "Red", "Purple", "Halloween", "Christmas", "Custom"};
            drawDropdownMenu(panelX + 12, themesDropdownY, "Themes", "Select your preferred theme", themesOptions, themesDropdown, themesExpanded, mouseX, mouseY);
            currentY = themesDropdownY + getDropdownMenuHeight("Themes", "Select your preferred theme", themesOptions.length, themesExpanded) + 15;  // Use themesExpanded to push UIs down
            
            // Custom theme management UI - show when Custom theme is selected
            if (themesDropdown == 7) {  // Custom is index 7
                int customThemeY = currentY - 3;
                drawCustomThemeUI(panelX + 12, customThemeY, mouseX, mouseY);
                currentY = customThemeY + getCustomThemeUIHeight() + 15;
            }
        }
        
        // External software dropdown - below themes (with gap) - moved 3px up and 2px right - only show if matches search
        if (showExternalSoftware) {
            int dropdownY = currentY - 3;  // Gap between elements, moved up 3px
            String[] externalSoftwareOptions = {"Nothing", "TBD", "Hypixel API"};
            drawExternalSoftwareDropdown(panelX + 12, dropdownY, "Used external software", externalSoftwareOptions, externalSoftwareDropdown, externalSoftwareExpanded, mouseX, mouseY);
        }
    }
    
    private void drawToggleSwitch(int x, int y, String label, String description, boolean enabled, boolean isCheckForUpdates) {
        FontRenderer fr = field_146289_q;
        float scaleFactor = getScaleFactor();
        int switchWidth = (int)(46 * scaleFactor);  // Scale for smaller screens
        int switchHeight = (int)(18 * scaleFactor);  // Scale for smaller screens
        // Note: switchX will be calculated to center the switch
        
        // Update animation progress for the specific switch
        long currentTime = System.currentTimeMillis();
        float animDuration = 200f;  // 200ms animation
        float animationProgress;
        if (isCheckForUpdates) {
            if (lastCheckForUpdatesToggleTime == 0) {
                // First time - instantly set to correct position based on enabled state (no animation on first load)
                lastCheckForUpdatesToggleTime = currentTime - (long)animDuration;  // Set to past so animation completes immediately
                checkForUpdatesAnimationProgress = enabled ? 1.0f : 0.0f;  // Instantly set to correct position
            }
            float elapsed = currentTime - lastCheckForUpdatesToggleTime;
            float targetProgress = enabled ? 1.0f : 0.0f;
            // Smooth animation from current position to target
            if (elapsed < animDuration) {
                // Get the previous progress (opposite of target)
                float startProgress = enabled ? 0.0f : 1.0f;  // Start from opposite position
                // Smooth interpolation
                float t = elapsed / animDuration;
                checkForUpdatesAnimationProgress = startProgress + (targetProgress - startProgress) * t;
            } else {
                // Animation complete - set to target
                checkForUpdatesAnimationProgress = targetProgress;
            }
            animationProgress = checkForUpdatesAnimationProgress;
        } else if (label.equals("Auto updates")) {
            if (lastAutoUpdatesToggleTime == 0) {
                // First time - instantly set to correct position based on enabled state (no animation on first load)
                lastAutoUpdatesToggleTime = currentTime - (long)animDuration;  // Set to past so animation completes immediately
                autoUpdatesAnimationProgress = enabled ? 1.0f : 0.0f;  // Instantly set to correct position
            }
            float elapsed = currentTime - lastAutoUpdatesToggleTime;
            float targetProgress = enabled ? 1.0f : 0.0f;
            // Smooth animation from current position to target
            if (elapsed < animDuration) {
                // Get the previous progress (opposite of target)
                float startProgress = enabled ? 0.0f : 1.0f;  // Start from opposite position
                // Smooth interpolation
                float t = elapsed / animDuration;
                autoUpdatesAnimationProgress = startProgress + (targetProgress - startProgress) * t;
            } else {
                // Animation complete - set to target
                autoUpdatesAnimationProgress = targetProgress;
            }
            animationProgress = autoUpdatesAnimationProgress;
        } else if (label.equals("Escape Menu Button")) {
            // Escape Menu Button switch
            if (lastEscapeMenuButtonToggleTime == 0) {
                // First time - instantly set to correct position based on enabled state (no animation on first load)
                lastEscapeMenuButtonToggleTime = currentTime - (long)animDuration;  // Set to past so animation completes immediately
                escapeMenuButtonAnimationProgress = enabled ? 1.0f : 0.0f;  // Instantly set to correct position
            }
            float elapsed = currentTime - lastEscapeMenuButtonToggleTime;
            float targetProgress = enabled ? 1.0f : 0.0f;
            // Smooth animation from current position to target
            if (elapsed < animDuration) {
                // Get the previous progress (opposite of target)
                float startProgress = enabled ? 0.0f : 1.0f;  // Start from opposite position
                // Smooth interpolation
                float t = elapsed / animDuration;
                escapeMenuButtonAnimationProgress = startProgress + (targetProgress - startProgress) * t;
            } else {
                // Animation complete - set to target
                escapeMenuButtonAnimationProgress = targetProgress;
            }
            animationProgress = escapeMenuButtonAnimationProgress;
        } else if (label.equals("Show bazaar prices")) {
            // Show bazaar prices switch
            if (lastShowBazaarPricesToggleTime == 0) {
                lastShowBazaarPricesToggleTime = currentTime - (long)animDuration;
                showBazaarPricesAnimationProgress = enabled ? 1.0f : 0.0f;
            }
            float elapsed = currentTime - lastShowBazaarPricesToggleTime;
            float targetProgress = enabled ? 1.0f : 0.0f;
            if (elapsed < animDuration) {
                float startProgress = enabled ? 0.0f : 1.0f;
                float t = elapsed / animDuration;
                showBazaarPricesAnimationProgress = startProgress + (targetProgress - startProgress) * t;
            } else {
                showBazaarPricesAnimationProgress = targetProgress;
            }
            animationProgress = showBazaarPricesAnimationProgress;
        } else if (label.equals("Show AH prices")) {
            // Show auction house prices switch
            if (lastShowAuctionHousePricesToggleTime == 0) {
                lastShowAuctionHousePricesToggleTime = currentTime - (long)animDuration;
                showAuctionHousePricesAnimationProgress = enabled ? 1.0f : 0.0f;
            }
            float elapsed = currentTime - lastShowAuctionHousePricesToggleTime;
            float targetProgress = enabled ? 1.0f : 0.0f;
            if (elapsed < animDuration) {
                float startProgress = enabled ? 0.0f : 1.0f;
                float t = elapsed / animDuration;
                showAuctionHousePricesAnimationProgress = startProgress + (targetProgress - startProgress) * t;
            } else {
                showAuctionHousePricesAnimationProgress = targetProgress;
            }
            animationProgress = showAuctionHousePricesAnimationProgress;
        } else {
            // Default fallback
            animationProgress = enabled ? 1.0f : 0.0f;
        }
        
        // Calculate panel dimensions for bounds checking (use scaled values for responsive UI)
        int borderThickness = getBorderThickness();
        int categoryWidth = getCategoryWidth();
        int infoWidth = getInfoWidth();
        int gap = getGap();
        int totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        int margin = Math.max(MIN_MARGIN, (int)(MIN_MARGIN * getScaleFactor()));
        int maxWidth = field_146294_l - (margin * 2);
        if (totalWidth > maxWidth) {
            float scale = (float)maxWidth / totalWidth;
            categoryWidth = (int)(categoryWidth * scale);
            infoWidth = (int)(infoWidth * scale);
            gap = (int)(gap * scale);
            totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        }
        int baseX = Math.max(margin, (field_146294_l - totalWidth) / 2);
        int panelX = baseX + categoryWidth + gap + (borderThickness * 2);
        int panelWidth = infoWidth;
        
        // Calculate box size based on content - 2px less wide to the right (6px total reduction)
        // Scale description width for smaller screens
        int descWidth = (int)(140 * scaleFactor);
        List<String> descLines = fr.func_78271_c(description, descWidth);
        int lineHeight = (int)(10 * scaleFactor);
        int descHeight = Math.min(descLines.size(), 2) * lineHeight;
        int boxWidth = getBoxWidth(panelWidth) - 6;  // 2px less wide to the right (6px total: 4px from before + 2px more)
        int boxHeight = Math.max((int)(35 * scaleFactor), (int)(15 * scaleFactor) + switchHeight + descHeight + (int)(5 * scaleFactor));  // Tall enough for content (not including expanded dropdown)
        
        // Ensure box fits within panel bounds - leave space for scrollbar (11px: 3px scrollbar + 8px gap)
        int scrollbarSpace = 11;
        int maxBoxWidth = panelWidth - (x - panelX) - 10 - scrollbarSpace;
        if (boxWidth > maxBoxWidth) {
            boxWidth = maxBoxWidth;
        }
        // Ensure box doesn't extend past panel bounds (leave space for scrollbar AND right border)
        // Right border is 1px, shadows extend 5px to the right (1px + 2px + 1px + 1px), so we need 5px extra space
        if (x + boxWidth + 5 > panelX + panelWidth - 10 - scrollbarSpace) {
            boxWidth = (panelX + panelWidth - 10 - scrollbarSpace - 5) - x;  // Subtract 5px for shadows
        }
        
        // Draw outer shadow (1px dark) - draw right and bottom FIRST, then top and left lighter border
        // Draw outer shadow right side (1px dark) - added 1px at top, removed bottom px
        Gui.func_73734_a(x + boxWidth + 1, y - 1, x + boxWidth + 2, y + boxHeight + 1, SHADOW_OUTER_DARK);
        // Draw outer shadow bottom side (1px dark) - full length, extends 3px more to right
        Gui.func_73734_a(x - 2, y + boxHeight + 1, x + boxWidth + 5, y + boxHeight + 2, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px to the right (on right side) - removed bottom px
        Gui.func_73734_a(x + boxWidth + 2, y, x + boxWidth + 4, y + boxHeight + 1, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px to the right (follows pattern of 2px shadow) - removed bottom px
        Gui.func_73734_a(x + boxWidth + 4, y, x + boxWidth + 5, y + boxHeight + 1, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px down (on bottom side) - removed far left 2px, extends 3px more to right
        Gui.func_73734_a(x, y + boxHeight + 2, x + boxWidth + 5, y + boxHeight + 4, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px down (follows pattern of 2px shadow) - extends 3px more to right for corner
        Gui.func_73734_a(x, y + boxHeight + 4, x + boxWidth + 5, y + boxHeight + 5, SHADOW_OUTER_DARK);
        // Draw outer lighter border (top and left) - top shadow starts 1px less to the left (x - 1 instead of x - 2)
        // Left side uses same lighter border as top
        Gui.func_73734_a(x - 1, y - 2, x + boxWidth + 2, y - 1, ACCENT_COLOR);
        Gui.func_73734_a(x - 2, y - 2, x - 1, y + boxHeight + 2, ACCENT_COLOR);
        // Draw background box with border color (dark outline)
        // Draw border outline (all sides) - RIGHT BORDER MUST BE VISIBLE
        Gui.func_73734_a(x - 1, y - 1, x + boxWidth + 1, y, PANEL_BORDER);  // Top border
        Gui.func_73734_a(x - 1, y + boxHeight, x + boxWidth + 1, y + boxHeight + 1, PANEL_BORDER);  // Bottom border
        Gui.func_73734_a(x - 1, y - 1, x, y + boxHeight + 1, PANEL_BORDER);  // Left border
        Gui.func_73734_a(x + boxWidth, y - 1, x + boxWidth + 1, y + boxHeight + 1, PANEL_BORDER);  // Right border - CRITICAL: must be visible
        // Draw background fill
        Gui.func_73734_a(x, y, x + boxWidth, y + boxHeight, PANEL_BORDER);
        // NO inner lighter border on right and bottom - outer shadow is enough
        
        // Draw title (centered horizontally in left half, moved down) - with bounds checking and scaling
        int titleY = y + (int)(8 * scaleFactor);
        // Scale title font size for smaller screens
        org.lwjgl.opengl.GL11.glPushMatrix();
        org.lwjgl.opengl.GL11.glScalef(scaleFactor, scaleFactor, 1.0f);
        int scaledTitleX = (int)(x / scaleFactor);
        int scaledTitleY = (int)(titleY / scaleFactor);
        int titleX = scaledTitleX + (int)((boxWidth / scaleFactor / 2 - fr.func_78256_a(label)) / 2);  // Centered in left half
        // Ensure title doesn't extend past left half boundary
        int leftHalfRight = scaledTitleX + (int)(boxWidth / scaleFactor / 2);
        int padding = (int)(5 / scaleFactor);
        if (titleX + fr.func_78256_a(label) > leftHalfRight - padding) {
            titleX = leftHalfRight - fr.func_78256_a(label) - padding;
        }
        if (titleX < scaledTitleX + padding) {
            titleX = scaledTitleX + padding;
        }
        fr.func_78276_b(label, titleX, scaledTitleY, TEXT_BASE);
        org.lwjgl.opengl.GL11.glPopMatrix();
        
        // Draw switch (below title, with gap, centered horizontally in left half)
        // switchWidth already defined at method start
        int switchX = x + (boxWidth / 2 - switchWidth) / 2;  // Centered in left half
        int switchY = y + (int)(25 * scaleFactor);  // Gap between title and switch (scaled)
        // Switch outer shadow (1px)
        Gui.func_73734_a(switchX - 2, switchY - 2, switchX + switchWidth + 2, switchY + switchHeight + 2, SHADOW_OUTER_DARK);
        // Switch border (draw first) - subtle lighter dark gray border
        Gui.func_73734_a(switchX - 1, switchY - 1, switchX + switchWidth + 1, switchY + switchHeight + 1, 0xFF333338);
        
        // Switch background - RED when OFF, dark green when ON (like image) - 1px bigger to fit properly
        int trackColor = enabled ? 0xFF3D6B3D : 0xFFFF0000;  // Dark green when ON, RED when OFF
        Gui.func_73734_a(switchX - 1, switchY - 1, switchX + switchWidth + 1, switchY + switchHeight + 1, trackColor);
        
        // Switch thumb with animation - white square slider (like image) - scaled for smaller screens
        int thumbWidth = (int)(14 * scaleFactor);  // Scaled
        int thumbHeight = (int)(14 * scaleFactor);  // Scaled
        int thumbPadding = (int)(2 * scaleFactor);  // Scaled padding
        // Smooth interpolation (animation progress already calculated above)
        // OFF (enabled=false) = thumb on LEFT, ON (enabled=true) = thumb on RIGHT
        float leftX = switchX + thumbPadding;
        float rightX = switchX + switchWidth - thumbWidth - thumbPadding;
        // animationProgress: 0.0 = left (OFF), 1.0 = right (ON)
        float currentX = leftX + (rightX - leftX) * animationProgress;
        int thumbX = (int) currentX;
        
        // Thumb - white square with 3D shading effect (like image) - centered vertically
        int thumbTop = switchY + (switchHeight - thumbHeight) / 2;
        int thumbBottom = thumbTop + thumbHeight;
        // Main white thumb
        Gui.func_73734_a(thumbX, thumbTop, thumbX + thumbWidth, thumbBottom, 0xFFFFFFFF);  // Pure white
        // 3D shading - lighter top edge, darker bottom edge
        Gui.func_73734_a(thumbX, thumbTop, thumbX + thumbWidth, thumbTop + 1, 0xFFFFFFFF);  // Bright top edge
        Gui.func_73734_a(thumbX, thumbBottom - 1, thumbX + thumbWidth, thumbBottom, 0xFFCCCCCC);  // Slightly darker bottom edge
        Gui.func_73734_a(thumbX, thumbTop + 1, thumbX + 1, thumbBottom - 1, 0xFFF0F0F0);  // Lighter left edge
        Gui.func_73734_a(thumbX + thumbWidth - 1, thumbTop + 1, thumbX + thumbWidth, thumbBottom - 1, 0xFFE0E0E0);  // Slightly darker right edge
        // Thumb border - subtle dark border
        Gui.func_73734_a(thumbX - 1, thumbTop - 1, thumbX + thumbWidth + 1, thumbBottom + 1, 0xFF1A1A1A);  // Dark border
        
        // Draw description - half UI width, starts top left of its area, ends bottom right, moved left a bit - with bounds checking and scaling
        int descAreaWidth = boxWidth / 2;  // Half UI width
        int descAreaX = x + boxWidth / 2 - (int)(10 * scaleFactor);  // Right half, moved left (scaled)
        int descAreaY = y + (int)(5 * scaleFactor);  // Top left of description area (scaled)
        int maxDescHeight = boxHeight - (int)(10 * scaleFactor);  // Bottom right constraint (scaled)
        int maxLines = Math.min(descLines.size(), maxDescHeight / lineHeight);
        int descRightBound = x + boxWidth - (int)(5 * scaleFactor);  // Right boundary with padding (scaled)
        int descPadding = (int)(5 * scaleFactor);
        for (int i = 0; i < maxLines && (descAreaY + (i * lineHeight)) < (y + boxHeight - descPadding); i++) {
            String line = descLines.get(i);
            // Scale description font size for smaller screens
            org.lwjgl.opengl.GL11.glPushMatrix();
            org.lwjgl.opengl.GL11.glScalef(scaleFactor, scaleFactor, 1.0f);
            int scaledDescAreaX = (int)(descAreaX / scaleFactor);
            int scaledDescAreaY = (int)((descAreaY + (i * lineHeight)) / scaleFactor);
            int lineX = scaledDescAreaX + (int)(descPadding / scaleFactor);
            int scaledDescRightBound = (int)(descRightBound / scaleFactor);
            // Ensure text doesn't extend past right boundary
            if (lineX + fr.func_78256_a(line) > scaledDescRightBound) {
                // Truncate text if needed
                String truncated = fr.func_78269_a(line, scaledDescRightBound - lineX - (int)(3 / scaleFactor)) + "...";
                fr.func_78276_b(truncated, lineX, scaledDescAreaY, TEXT_MUTED);
            } else {
                fr.func_78276_b(line, lineX, scaledDescAreaY, TEXT_MUTED);
            }
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }
    
    private void drawDropdownMenu(int x, int y, String label, String description, String[] options, int selectedIndex, boolean expanded, int mouseX, int mouseY) {
        FontRenderer fr = field_146289_q;
        float scaleFactor = getScaleFactor();
        int itemHeight = (int)(16 * scaleFactor);  // Scale for smaller screens
        
        // Calculate panel dimensions for bounds checking (use scaled values for responsive UI)
        int borderThickness = getBorderThickness();
        int categoryWidth = getCategoryWidth();
        int infoWidth = getInfoWidth();
        int gap = getGap();
        int totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        int margin = Math.max(MIN_MARGIN, (int)(MIN_MARGIN * getScaleFactor()));
        int maxWidth = field_146294_l - (margin * 2);
        if (totalWidth > maxWidth) {
            float scale = (float)maxWidth / totalWidth;
            categoryWidth = (int)(categoryWidth * scale);
            infoWidth = (int)(infoWidth * scale);
            gap = (int)(gap * scale);
            totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        }
        int baseX = Math.max(margin, (field_146294_l - totalWidth) / 2);
        int panelX = baseX + categoryWidth + gap + (borderThickness * 2);
        int panelWidth = infoWidth;
        
        // Calculate box size based on content (NOT including expanded dropdown options - they draw outside) - 2px less wide to the right
        // Scale description width for smaller screens
        int descWidth = (int)(140 * scaleFactor);
        List<String> descLines = fr.func_78271_c(description, descWidth);
        int lineHeight = (int)(10 * scaleFactor);
        int descHeight = Math.min(descLines.size(), 2) * lineHeight;
        int boxWidth = getBoxWidth(panelWidth) - (int)(6 * scaleFactor);  // Same width as toggle switch UI boxes (scaled)
        int boxHeight = Math.max((int)(35 * scaleFactor), (int)(15 * scaleFactor) + itemHeight + descHeight + (int)(5 * scaleFactor));  // Fixed height, doesn't change when expanded (scaled)
        
        // Ensure box fits within panel bounds - leave space for scrollbar AND right border
        int scrollbarSpace = 11;
        int maxBoxWidth = panelWidth - (x - panelX) - 10 - scrollbarSpace - 1;  // Subtract scrollbar space and 1px for right border
        if (boxWidth > maxBoxWidth) {
            boxWidth = maxBoxWidth;
        }
        // Ensure box doesn't extend past panel bounds (leave space for scrollbar AND right border)
        // Right border is 1px, so we need 1px extra space
        // Shadows extend 5px to the right (1px + 2px + 1px + 1px), so we need 5px extra space
        if (x + boxWidth + 5 > panelX + panelWidth - 10 - scrollbarSpace) {
            boxWidth = (panelX + panelWidth - 10 - scrollbarSpace - 5) - x;  // Subtract 5px for shadows
        }
        
        // Draw outer shadow (1px dark) - draw right and bottom FIRST, then top and left lighter border
        // Draw outer shadow right side (1px dark) - added 1px at top, removed bottom px
        Gui.func_73734_a(x + boxWidth + 1, y - 1, x + boxWidth + 2, y + boxHeight + 1, SHADOW_OUTER_DARK);
        // Draw outer shadow bottom side (1px dark) - full length, extends 3px more to right
        Gui.func_73734_a(x - 2, y + boxHeight + 1, x + boxWidth + 5, y + boxHeight + 2, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px to the right (on right side) - removed bottom px
        Gui.func_73734_a(x + boxWidth + 2, y, x + boxWidth + 4, y + boxHeight + 1, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px to the right (follows pattern of 2px shadow) - removed bottom px
        Gui.func_73734_a(x + boxWidth + 4, y, x + boxWidth + 5, y + boxHeight + 1, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px down (on bottom side) - removed far left 2px, extends 3px more to right
        Gui.func_73734_a(x, y + boxHeight + 2, x + boxWidth + 5, y + boxHeight + 4, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px down (follows pattern of 2px shadow) - extends 3px more to right for corner
        Gui.func_73734_a(x, y + boxHeight + 4, x + boxWidth + 5, y + boxHeight + 5, SHADOW_OUTER_DARK);
        // Draw outer lighter border (top and left) - top shadow starts 1px less to the left (x - 1 instead of x - 2)
        // Left side uses same lighter border as top
        Gui.func_73734_a(x - 1, y - 2, x + boxWidth + 2, y - 1, ACCENT_COLOR);
        Gui.func_73734_a(x - 2, y - 2, x - 1, y + boxHeight + 2, ACCENT_COLOR);
        // Draw background box with border color (dark outline)
        // Draw border outline (all sides) - RIGHT BORDER MUST BE VISIBLE
        Gui.func_73734_a(x - 1, y - 1, x + boxWidth + 1, y, PANEL_BORDER);  // Top border
        Gui.func_73734_a(x - 1, y + boxHeight, x + boxWidth + 1, y + boxHeight + 1, PANEL_BORDER);  // Bottom border
        Gui.func_73734_a(x - 1, y - 1, x, y + boxHeight + 1, PANEL_BORDER);  // Left border
        Gui.func_73734_a(x + boxWidth, y - 1, x + boxWidth + 1, y + boxHeight + 1, PANEL_BORDER);  // Right border - CRITICAL: must be visible
        // Draw background fill
        Gui.func_73734_a(x, y, x + boxWidth, y + boxHeight, PANEL_BORDER);
        // NO inner lighter border on right and bottom - outer shadow is enough
        
        // Draw title (moved right and up more) - with bounds checking and scaling
        int titleY = y + (int)(4 * scaleFactor);  // Moved up 4px more (was 8)
        // Scale title font size for smaller screens
        org.lwjgl.opengl.GL11.glPushMatrix();
        org.lwjgl.opengl.GL11.glScalef(scaleFactor, scaleFactor, 1.0f);
        int scaledTitleX = (int)(x / scaleFactor);
        int scaledTitleY = (int)(titleY / scaleFactor);
        int titleWidth = (int)(fr.func_78256_a(label) * scaleFactor);
        int titleX = scaledTitleX + (int)((boxWidth / scaleFactor / 2 - fr.func_78256_a(label)) / 2) + (int)(8 / scaleFactor);  // Moved right 8px more
        // Ensure title doesn't extend past left half boundary
        int leftHalfRight = scaledTitleX + (int)(boxWidth / scaleFactor / 2);
        int padding = (int)(5 / scaleFactor);
        if (titleX + fr.func_78256_a(label) > leftHalfRight - padding) {
            titleX = leftHalfRight - fr.func_78256_a(label) - padding;
        }
        if (titleX < scaledTitleX + padding) {
            titleX = scaledTitleX + padding;
        }
        fr.func_78276_b(label, titleX, scaledTitleY, TEXT_BASE);
        org.lwjgl.opengl.GL11.glPopMatrix();
        
        // Dropdown button (below title, with gap, centered horizontally in left half)
        // Make dropdown 2x wider for better visibility, scaled for smaller screens
        int dropdownWidth = (int)(100 * scaleFactor);  // 2x wider (was 50), scaled
        int dropdownX = x + (boxWidth / 2 - dropdownWidth) / 2;  // Centered in left half
        int dropdownY = y + (int)(25 * scaleFactor);  // Gap between title and dropdown (scaled)
        
        // Ensure dropdown button doesn't extend past panel bounds (leave space for scrollbar AND right border)
        // scrollbarSpace already defined above
        // Leave more space to ensure right border is always visible
        int maxDropdownButtonWidth = panelWidth - (dropdownX - panelX) - 10 - scrollbarSpace - 2;  // Subtract 2px for right border visibility
        int actualDropdownButtonWidth = Math.min(dropdownWidth, maxDropdownButtonWidth);
        
        // Store actualDropdownButtonWidth for use in options drawing
        // (This will be used when drawing expanded options)
        
        // NO shadow around dropdown button - shadow is only on the UI box behind it
        // Button border - ALWAYS draw full border (including bottom) - black outline for themes and mod versions dropdowns
        int borderColor = (label.equals("Themes") || label.equals("Updating Mod Versions")) ? 0xFF000000 : PANEL_BORDER;  // Black for themes and mod versions, normal for others
        // Top border
        Gui.func_73734_a(dropdownX - 1, dropdownY - 1, dropdownX + actualDropdownButtonWidth + 1, dropdownY, borderColor);
        // Left border (full height, will extend to options when expanded)
        Gui.func_73734_a(dropdownX - 1, dropdownY - 1, dropdownX, dropdownY + itemHeight, borderColor);
        // Right border (full height, will extend to options when expanded) - MUST BE VISIBLE
        Gui.func_73734_a(dropdownX + actualDropdownButtonWidth, dropdownY - 1, dropdownX + actualDropdownButtonWidth + 1, dropdownY + itemHeight, borderColor);
        // ALWAYS draw bottom border (even when expanded, it will be covered by options border but keeps consistency)
        // Always draw bottom border - when expanded, options border will draw over it seamlessly
        Gui.func_73734_a(dropdownX - 1, dropdownY + itemHeight, dropdownX + actualDropdownButtonWidth + 1, dropdownY + itemHeight + 1, borderColor);  // Bottom border
        // Button background (using border color)
        Gui.func_73734_a(dropdownX, dropdownY, dropdownX + actualDropdownButtonWidth, dropdownY + itemHeight, PANEL_BORDER);
        // Selected option text - with bounds checking and scaling
        String optionText = options[selectedIndex];
        int optionTextX = dropdownX + (int)(6 * scaleFactor);  // Moved right 3px more (was 3)
        int optionTextRightBound = dropdownX + actualDropdownButtonWidth - (int)(15 * scaleFactor);  // Leave space for arrow (scaled)
        // Scale option text font size for smaller screens
        org.lwjgl.opengl.GL11.glPushMatrix();
        org.lwjgl.opengl.GL11.glScalef(scaleFactor, scaleFactor, 1.0f);
        int scaledOptionTextX = (int)(optionTextX / scaleFactor);
        int scaledDropdownY = (int)(dropdownY / scaleFactor);
        int scaledOptionTextRightBound = (int)(optionTextRightBound / scaleFactor);
        int optionTextWidth = (int)(fr.func_78256_a(optionText) * scaleFactor);
        if (scaledOptionTextX + fr.func_78256_a(optionText) > scaledOptionTextRightBound) {
            // Truncate text if needed
            optionText = fr.func_78269_a(optionText, scaledOptionTextRightBound - scaledOptionTextX - (int)(3 / scaleFactor)) + "...";
        }
        fr.func_78276_b(optionText, scaledOptionTextX, scaledDropdownY + (int)(2 / scaleFactor), TEXT_BASE);  // Moved up 2px (was 4)
        org.lwjgl.opengl.GL11.glPopMatrix();
        // Dropdown arrow (right arrow when collapsed, down arrow when expanded) - centered vertically in dropdown line
        int arrowX = dropdownX + actualDropdownButtonWidth - 12;  // Moved right 3px
        // Center arrow vertically: dropdownY is top, itemHeight is 16, center = dropdownY + 8
        // Arrow functions center at y, so arrowY should be dropdownY + 8
        int arrowYLeft = dropdownY + itemHeight / 2 + 2;  // Left arrow position (when expanded) - keep same
        int arrowYDown = dropdownY + itemHeight / 2 - 1;  // Down arrow position (when collapsed) - moved down a tiny bit (was -2)
        // Dropdown menus: closed = down arrow, open = left arrow
        if (expanded) {
            drawArrowLeft(arrowX, arrowYLeft, 0xFFFFFFFF);  // Open = left arrow (keep position)
        } else {
            drawArrowDown(arrowX, arrowYDown, 0xFFFFFFFF);  // Closed = down arrow (moved up)
        }
        
        // Draw description - half UI width, starts top left of its area, ends bottom right, moved left a bit - with bounds checking and scaling
        int descAreaWidth = boxWidth / 2;  // Half UI width
        int descAreaX = x + boxWidth / 2 - (int)(10 * scaleFactor);  // Right half, moved left (scaled)
        int descAreaY = y + (int)(5 * scaleFactor);  // Top left of description area (scaled)
        int maxDescHeight = boxHeight - (int)(10 * scaleFactor);  // Bottom right constraint (scaled)
        int maxLines = Math.min(descLines.size(), maxDescHeight / lineHeight);
        int descRightBound = x + boxWidth - (int)(5 * scaleFactor);  // Right boundary with padding (scaled)
        int descPadding = (int)(5 * scaleFactor);
        for (int i = 0; i < maxLines && (descAreaY + (i * lineHeight)) < (y + boxHeight - descPadding); i++) {
            String line = descLines.get(i);
            // Scale description font size for smaller screens
            org.lwjgl.opengl.GL11.glPushMatrix();
            org.lwjgl.opengl.GL11.glScalef(scaleFactor, scaleFactor, 1.0f);
            int scaledDescAreaX = (int)(descAreaX / scaleFactor);
            int scaledDescAreaY = (int)((descAreaY + (i * lineHeight)) / scaleFactor);
            int lineX = scaledDescAreaX + (int)(descPadding / scaleFactor);
            int scaledDescRightBound = (int)(descRightBound / scaleFactor);
            // Ensure text doesn't extend past right boundary
            if (lineX + fr.func_78256_a(line) > scaledDescRightBound) {
                // Truncate text if needed
                String truncated = fr.func_78269_a(line, scaledDescRightBound - lineX - (int)(3 / scaleFactor)) + "...";
                fr.func_78276_b(truncated, lineX, scaledDescAreaY, TEXT_MUTED);
            } else {
                fr.func_78276_b(line, lineX, scaledDescAreaY, TEXT_MUTED);
            }
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
        
        // Draw dropdown options if expanded - positioned directly below dropdown button, moves with UI when scrolling
        if (expanded && options.length > 0) {
            // Options start directly below dropdown button - 1px gap
            // dropdownY is y + 25, where y already accounts for scroll offset
            // So dropdownY already accounts for scroll, and optionsStartY should too
            int optionsStartY = dropdownY + itemHeight + 1;  // 1px gap below dropdown button
            
            // Use same width and X position as button to ensure borders align
            int actualDropdownWidth = actualDropdownButtonWidth;
            int actualDropdownX = dropdownX;
            // Ensure dropdown doesn't extend past panel bounds (leave space for scrollbar AND right border)
            // scrollbarSpace already defined above
            if (actualDropdownX + actualDropdownWidth + 1 > panelX + panelWidth - 10 - scrollbarSpace) {
                actualDropdownX = panelX + panelWidth - 10 - scrollbarSpace - actualDropdownWidth - 1;  // Subtract 1px for right border
            }
            
            // Calculate total height of all options
            int totalOptionsHeight = options.length * itemHeight;
            int firstOptionY = optionsStartY;
            int lastOptionY = optionsStartY + totalOptionsHeight - itemHeight;
            
            // Draw all options with proper backgrounds FIRST (scissor will clip them, so draw all)
            // Options move with the UI when scrolling - y already accounts for scroll, so use optionsStartY directly
            for (int i = 0; i < options.length; i++) {
                // optionsStartY already accounts for scroll offset (since y does), so use it directly
                int optionYScreen = optionsStartY + (i * itemHeight);
                // Check if mouse is hovering over this option
                boolean isHovered = mouseX >= actualDropdownX && mouseX <= actualDropdownX + actualDropdownWidth && 
                                   mouseY >= optionYScreen && mouseY <= optionYScreen + itemHeight;
                // Option background (highlight selected or hovered)
                if (i == selectedIndex) {
                    Gui.func_73734_a(actualDropdownX, optionYScreen, actualDropdownX + actualDropdownWidth, optionYScreen + itemHeight, PANEL_BORDER);
                } else if (isHovered) {
                    Gui.func_73734_a(actualDropdownX, optionYScreen, actualDropdownX + actualDropdownWidth, optionYScreen + itemHeight, ACCENT_COLOR);  // Accent color for hover
                } else {
                    Gui.func_73734_a(actualDropdownX, optionYScreen, actualDropdownX + actualDropdownWidth, optionYScreen + itemHeight, 0xFF1A1A1A);
                }
                // Option text - scaled for smaller screens
                org.lwjgl.opengl.GL11.glPushMatrix();
                org.lwjgl.opengl.GL11.glScalef(scaleFactor, scaleFactor, 1.0f);
                int scaledOptionX = (int)((actualDropdownX + (int)(3 * scaleFactor)) / scaleFactor);
                int scaledOptionY = (int)((optionYScreen + (int)(4 * scaleFactor)) / scaleFactor);
                fr.func_78276_b(options[i], scaledOptionX, scaledOptionY, i == selectedIndex ? TEXT_BASE : (isHovered ? TEXT_BASE : TEXT_MUTED));
                org.lwjgl.opengl.GL11.glPopMatrix();
            }
            
            // Draw ONE continuous border around button + all options (like the image) - DRAW AFTER OPTIONS SO IT'S VISIBLE
            // The border connects seamlessly from button to options
            // Use black border for themes dropdown, normal for others (same as button border)
            int optionsBorderColor = borderColor;  // Use same border color as button (black for themes, normal for others)
            // Top border (connects to button top border) - ensure it's visible
            Gui.func_73734_a(actualDropdownX - 1, dropdownY - 1, actualDropdownX + actualDropdownWidth + 1, dropdownY, optionsBorderColor);
            // Left border (full height from button top to options bottom) - ensure it's visible
            Gui.func_73734_a(actualDropdownX - 1, dropdownY - 1, actualDropdownX, lastOptionY + itemHeight, optionsBorderColor);
            // Right border (full height from button top to options bottom) - ensure it's visible
            Gui.func_73734_a(actualDropdownX + actualDropdownWidth, dropdownY - 1, actualDropdownX + actualDropdownWidth + 1, lastOptionY + itemHeight, optionsBorderColor);
            // Bottom border (only at the very bottom of all options) - ensure it's visible
            Gui.func_73734_a(actualDropdownX - 1, lastOptionY + itemHeight, actualDropdownX + actualDropdownWidth + 1, lastOptionY + itemHeight + 1, optionsBorderColor);
        }
    }
    
    private void drawExternalSoftwareDropdown(int x, int y, String label, String[] options, int selectedIndex, boolean expanded, int mouseX, int mouseY) {
        FontRenderer fr = field_146289_q;
        float scaleFactor = getScaleFactor();
        
        // Calculate panel dimensions for bounds checking (use scaled values for responsive UI)
        int borderThickness = getBorderThickness();
        int categoryWidth = getCategoryWidth();
        int infoWidth = getInfoWidth();
        int gap = getGap();
        int totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        int margin = Math.max(MIN_MARGIN, (int)(MIN_MARGIN * getScaleFactor()));
        int maxWidth = field_146294_l - (margin * 2);
        if (totalWidth > maxWidth) {
            float scale = (float)maxWidth / totalWidth;
            categoryWidth = (int)(categoryWidth * scale);
            infoWidth = (int)(infoWidth * scale);
            gap = (int)(gap * scale);
            totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        }
        int baseX = Math.max(margin, (field_146294_l - totalWidth) / 2);
        int panelX = baseX + categoryWidth + gap + (borderThickness * 2);
        int panelWidth = infoWidth;
        
        // Calculate box size - taller, no description, 2px less wide to the right
        int boxWidth = getBoxWidth(panelWidth) - 6;  // 2px less wide to the right (6px total: 4px from before + 2px more)
        int boxHeight = 25;  // Taller (was 18)
        
        // Ensure box fits within panel bounds - leave space for scrollbar AND right border
        int scrollbarSpace = 11;
        int maxBoxWidth = panelWidth - (x - panelX) - 10 - scrollbarSpace - 1;  // Subtract scrollbar space and 1px for right border
        if (boxWidth > maxBoxWidth) {
            boxWidth = maxBoxWidth;
        }
        // Ensure box doesn't extend past panel bounds (leave space for scrollbar AND right border)
        // Right border is 1px, so we need 1px extra space
        // Shadows extend 5px to the right (1px + 2px + 1px + 1px), so we need 5px extra space
        if (x + boxWidth + 5 > panelX + panelWidth - 10 - scrollbarSpace) {
            boxWidth = (panelX + panelWidth - 10 - scrollbarSpace - 5) - x;  // Subtract 5px for shadows
        }
        
        // Draw outer shadow (1px dark) - draw right and bottom FIRST, then top and left lighter border
        // Draw outer shadow right side (1px dark) - added 1px at top, removed bottom px
        Gui.func_73734_a(x + boxWidth + 1, y - 1, x + boxWidth + 2, y + boxHeight + 1, SHADOW_OUTER_DARK);
        // Draw outer shadow bottom side (1px dark) - full length, extends 3px more to right
        Gui.func_73734_a(x - 2, y + boxHeight + 1, x + boxWidth + 5, y + boxHeight + 2, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px to the right (on right side) - removed bottom px
        Gui.func_73734_a(x + boxWidth + 2, y, x + boxWidth + 4, y + boxHeight + 1, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px to the right (follows pattern of 2px shadow) - removed bottom px
        Gui.func_73734_a(x + boxWidth + 4, y, x + boxWidth + 5, y + boxHeight + 1, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px down (on bottom side) - removed far left 2px, extends 3px more to right
        Gui.func_73734_a(x, y + boxHeight + 2, x + boxWidth + 5, y + boxHeight + 4, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px down (follows pattern of 2px shadow) - extends 3px more to right for corner
        Gui.func_73734_a(x, y + boxHeight + 4, x + boxWidth + 5, y + boxHeight + 5, SHADOW_OUTER_DARK);
        // Draw outer lighter border (top and left) - top shadow starts 1px less to the left (x - 1 instead of x - 2)
        // Left side uses same lighter border as top
        Gui.func_73734_a(x - 1, y - 2, x + boxWidth + 2, y - 1, ACCENT_COLOR);
        Gui.func_73734_a(x - 2, y - 2, x - 1, y + boxHeight + 2, ACCENT_COLOR);
        // Draw background box with border color (dark outline)
        // Draw border outline (all sides) - RIGHT BORDER MUST BE VISIBLE
        Gui.func_73734_a(x - 1, y - 1, x + boxWidth + 1, y, PANEL_BORDER);  // Top border
        Gui.func_73734_a(x - 1, y + boxHeight, x + boxWidth + 1, y + boxHeight + 1, PANEL_BORDER);  // Bottom border
        Gui.func_73734_a(x - 1, y - 1, x, y + boxHeight + 1, PANEL_BORDER);  // Left border
        Gui.func_73734_a(x + boxWidth, y - 1, x + boxWidth + 1, y + boxHeight + 1, PANEL_BORDER);  // Right border - CRITICAL: must be visible
        // Draw background fill
        Gui.func_73734_a(x, y, x + boxWidth, y + boxHeight, PANEL_BORDER);
        // NO inner lighter border on right and bottom - outer shadow is enough
        
        // Draw arrow on left side (far left) - CENTERED VERTICALLY in box (boxHeight = 25, center = 12.5)
        int arrowX = x + 7;  // Moved right 2px
        int arrowY = y + boxHeight / 2;  // Centered vertically: boxHeight 25 / 2 = 12.5 (will be 12 as int)
        // Software dropdown: closed = right arrow, open = down arrow
        if (expanded) {
            drawArrowDown(arrowX, arrowY, 0xFFFFFFFF);  // Open = down arrow
        } else {
            drawArrowRight(arrowX, arrowY, 0xFFFFFFFF);  // Closed = right arrow
        }
        
        // Draw title on left side (tiny bit to the right of arrow) - EXACT same as Credits dropdown - scaled for smaller screens
        int titleX = x + 18;  // Tiny bit to the right of arrow (fixed position, doesn't scale to prevent overlap) - EXACT same as Credits dropdown
        // Center text vertically: arrowY is y + boxHeight / 2 = y + 12, font height is 8px
        // To center text at same height as arrow, text top should be at arrowY - 4 = y + 8
        int textY = arrowY - 4;  // Center text vertically to match arrow (fixed position) - EXACT same as Credits
        // Scale title font size for smaller screens (but keep position fixed to prevent overlap) - EXACT same as Credits dropdown
        // Use minimum scale of 0.85 so text stays readable on small screens
        float textScale = Math.max(scaleFactor, 0.85f);
        org.lwjgl.opengl.GL11.glPushMatrix();
        org.lwjgl.opengl.GL11.glScalef(textScale, textScale, 1.0f);
        int scaledTitleX = (int)(titleX / textScale);
        int scaledTextY = (int)(textY / textScale);
        fr.func_78276_b(label, scaledTitleX, scaledTextY, TEXT_BASE);
        org.lwjgl.opengl.GL11.glPopMatrix();
        
        // No description for software dropdown
        
        // Draw nested UIs if expanded - positioned directly below main UI, moves with UI when scrolling (same structure as Credits dropdown)
        if (expanded && options.length > 0) {
            // Nested UIs start directly below main UI
            int nestedUIsStartY = y + boxHeight + 10;  // 10px gap below main UI (same as Credits dropdown)
            int nestedUIGap = 10;
            int nestedUIWidth = (int)(boxWidth * 0.9f);
            int nestedUIHeight = 50;
            
            int maxNestedUIWidth = panelWidth - (x - panelX) - 20 - scrollbarSpace;
            if (nestedUIWidth > maxNestedUIWidth) {
                nestedUIWidth = maxNestedUIWidth;
            }
            int nestedUIX = x + (boxWidth - nestedUIWidth) / 2;
            if (nestedUIX + nestedUIWidth > panelX + panelWidth - 10 - scrollbarSpace) {
                nestedUIX = panelX + panelWidth - 10 - scrollbarSpace - nestedUIWidth;
            }
            
            // Draw nested UIs using same structure as Credits dropdown
            for (int i = 0; i < options.length; i++) {
                int nestedUIYScreen = nestedUIsStartY + (i * (nestedUIHeight + nestedUIGap));
                // Use drawCreditsNestedUI structure but with "Source" button
                drawCreditsNestedUI(nestedUIX, nestedUIYScreen, nestedUIWidth, nestedUIHeight, options[i], "", mouseX, mouseY, "Source", "");
            }
        }
    }

    private static class CategoryEntry {
        private final String name;
        private final List<String> children;
        private boolean expanded;

        private CategoryEntry(String name) {
            this(name, null);
        }

        private CategoryEntry(String name, List<String> children) {
            this.name = name;
            this.children = children == null ? new ArrayList<>() : new ArrayList<>(children);
            this.expanded = false;
        }

        private boolean hasChildren() {
            return !children.isEmpty();
        }
    }
    
    // Config save/load methods
    private File getConfigDir() {
        File mcDir = Minecraft.func_71410_x().field_71412_D;
        File configDir = new File(mcDir, "config");
        File westClientDir = new File(configDir, "WestClient");
        if (!westClientDir.exists()) {
            westClientDir.mkdirs();
        }
        return westClientDir;
    }
    
    private File getCategoryConfigFile(String categoryName) {
        File categoryDir = new File(getConfigDir(), categoryName);
        if (!categoryDir.exists()) {
            categoryDir.mkdirs();
        }
        return new File(categoryDir, "config.properties");
    }
    
    private void loadConfig() {
        // Load About category config
        File aboutConfigFile = getCategoryConfigFile("About");
        if (aboutConfigFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(aboutConfigFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }
                    String[] parts = line.split("=", 2);
                    if (parts.length == 2) {
                        String key = parts[0].trim();
                        String value = parts[1].trim();
                        
                        switch (key) {
                            case "checkForUpdates":
                                checkForUpdates = Boolean.parseBoolean(value);
                                checkForUpdatesAnimationProgress = checkForUpdates ? 1f : 0f;
                                break;
                            case "autoUpdates":
                                autoUpdates = Boolean.parseBoolean(value);
                                autoUpdatesAnimationProgress = autoUpdates ? 1f : 0f;
                                break;
                            case "escapeMenuButton":
                                escapeMenuButton = Boolean.parseBoolean(value);
                                escapeMenuButtonAnimationProgress = escapeMenuButton ? 1f : 0f;
                                break;
                            case "modVersionsDropdown":
                                modVersionsDropdown = Integer.parseInt(value);
                                break;
                            case "themesDropdown":
                                themesDropdown = Integer.parseInt(value);
                                break;
                            case "activeDefaultTheme":
                                activeDefaultThemeName = value;
                                break;
                            case "customPrimaryColor":
                                customPrimaryColor = value;
                                break;
                            case "customSecondaryColor":
                                customSecondaryColor = value;
                                break;
                            case "customAccentColor":
                                customAccentColor = value;
                                break;
                            case "externalSoftwareDropdown":
                                externalSoftwareDropdown = Integer.parseInt(value);
                                break;
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        // Load Inventory category config
        File inventoryConfigFile = getCategoryConfigFile("Inventory");
        if (inventoryConfigFile.exists()) {
            try (BufferedReader reader = new BufferedReader(new FileReader(inventoryConfigFile))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    line = line.trim();
                    if (line.isEmpty() || line.startsWith("#")) {
                        continue;
                    }
                    String[] parts = line.split("=", 2);
                    if (parts.length == 2) {
                        String key = parts[0].trim();
                        String value = parts[1].trim();
                        
                        switch (key) {
                            case "showBazaarPrices":
                                showBazaarPrices = Boolean.parseBoolean(value);
                                showBazaarPricesAnimationProgress = showBazaarPrices ? 1f : 0f;
                                break;
                            case "showAuctionHousePrices":
                                showAuctionHousePrices = Boolean.parseBoolean(value);
                                showAuctionHousePricesAnimationProgress = showAuctionHousePrices ? 1f : 0f;
                                break;
                        }
                    }
                }
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        
        // Create config files for other categories (even if empty)
        for (CategoryEntry category : categories) {
            if (!category.name.equals("About")) {
                getCategoryConfigFile(category.name);  // Creates folder and empty file if needed
            }
        }
    }
    
    private void applyTheme() {
        String[] themesOptions = {"Default", "Grey", "Blue", "Red", "Purple", "Halloween", "Christmas", "Custom"};
        if (themesDropdown < 0 || themesDropdown >= themesOptions.length) {
            themesDropdown = 0;  // Default to Default
        }
        String selectedTheme = themesOptions[themesDropdown];
        
        switch (selectedTheme) {
            case "Default":
                // Use active default theme from ThemesConfig
                ThemesConfig.DefaultTheme defaultTheme = ThemesConfig.getDefaultTheme(activeDefaultThemeName);
                PANEL_BORDER = defaultTheme.primaryColor;
                PANEL_BG = defaultTheme.secondaryColor;
                ACCENT_COLOR = defaultTheme.accentColor;
                break;
            case "Grey":
                PANEL_BORDER = 0xFF2A2A2A;  // Primary
                PANEL_BG = 0xFF1A1A1A;  // Secondary
                ACCENT_COLOR = 0xFF535353;
                break;
            case "Blue":
                PANEL_BORDER = 0xFF2A3A5A;  // Blue-tinted primary
                PANEL_BG = 0xFF1A2A3A;  // Blue-tinted secondary
                ACCENT_COLOR = 0xFF4A6A9A;
                break;
            case "Red":
                PANEL_BORDER = 0xFF5A2A2A;  // Red-tinted primary
                PANEL_BG = 0xFF3A1A1A;  // Red-tinted secondary
                ACCENT_COLOR = 0xFF9A4A4A;
                break;
            case "Purple":
                PANEL_BORDER = 0xFF4A2A5A;  // Purple-tinted primary
                PANEL_BG = 0xFF2A1A3A;  // Purple-tinted secondary
                ACCENT_COLOR = 0xFF7A4A9A;
                break;
            case "Halloween":
                PANEL_BORDER = 0xFF5A3A1A;  // Orange-tinted primary
                PANEL_BG = 0xFF2A1A0A;  // Dark orange-tinted secondary
                ACCENT_COLOR = 0xFF9A6A2A;
                break;
            case "Christmas":
                PANEL_BORDER = 0xFF2A5A2A;  // Green-tinted primary
                PANEL_BG = 0xFF1A3A1A;  // Green-tinted secondary
                ACCENT_COLOR = 0xFF4A9A4A;
                break;
            case "Custom":
                // Parse custom colors
                try {
                    PANEL_BORDER = 0xFF000000 | Integer.parseInt(customPrimaryColor, 16);
                    PANEL_BG = 0xFF000000 | Integer.parseInt(customSecondaryColor, 16);
                    ACCENT_COLOR = 0xFF000000 | Integer.parseInt(customAccentColor, 16);
                } catch (NumberFormatException e) {
                    // Invalid color, use defaults
                    PANEL_BORDER = 0xFF2A2A2A;
                    PANEL_BG = 0xFF1A1A1A;
                    ACCENT_COLOR = 0xFF535353;
                }
                break;
        }
    }
    
    private void saveConfig() {
        // Save About category config
        File aboutConfigFile = getCategoryConfigFile("About");
        try (FileWriter writer = new FileWriter(aboutConfigFile)) {
            writer.write("# WestClient About Category Configuration\n");
            writer.write("# Generated automatically - do not edit manually\n\n");
            writer.write("checkForUpdates=" + checkForUpdates + "\n");
            writer.write("autoUpdates=" + autoUpdates + "\n");
            writer.write("escapeMenuButton=" + escapeMenuButton + "\n");
            writer.write("modVersionsDropdown=" + modVersionsDropdown + "\n");
            writer.write("themesDropdown=" + themesDropdown + "\n");
            writer.write("externalSoftwareDropdown=" + externalSoftwareDropdown + "\n");
            writer.write("activeDefaultTheme=" + activeDefaultThemeName + "\n");
            writer.write("customPrimaryColor=" + customPrimaryColor + "\n");
            writer.write("customSecondaryColor=" + customSecondaryColor + "\n");
            writer.write("customAccentColor=" + customAccentColor + "\n");
        
        // Save themes config (active default theme)
        ThemesConfig.saveActiveDefaultTheme(getConfigDir(), activeDefaultThemeName);
        } catch (IOException e) {
            e.printStackTrace();
        }
        
        // Save Inventory category config
        File inventoryConfigFile = getCategoryConfigFile("Inventory");
        try (FileWriter writer = new FileWriter(inventoryConfigFile)) {
            writer.write("# WestClient Inventory Category Configuration\n");
            writer.write("# Generated automatically - do not edit manually\n\n");
            writer.write("showBazaarPrices=" + showBazaarPrices + "\n");
            writer.write("showAuctionHousePrices=" + showAuctionHousePrices + "\n");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    private void drawGuiCategoryContent(int panelX, int panelY, int panelWidth, int panelHeight, int mouseX, int mouseY) {
        int contentPadding = 10;
        int contentTop = panelY + 10;
        int contentBottom = panelY + panelHeight - 10;
        int contentHeight = contentBottom - contentTop;
        int startY = contentTop - (int)infoScrollOffset + 5;  // 15px from top border (contentTop is panelY + 10, so +5 = 15px)
        int itemSpacing = 45;  // Increased gap between UIs
        FontRenderer fr = field_146289_q;
        
        // Filter UI elements based on search text
        String searchLower = searchText.toLowerCase();
        boolean showEditGuis = searchText.isEmpty() || "edit guis".toLowerCase().contains(searchLower) || "edit".contains(searchLower) || "gui".contains(searchLower);
        
        int currentY = startY;
        
        // Edit GUIs button - at the top (startY is already 10px from top border)
        if (showEditGuis) {
            int buttonY = currentY;
            drawEditButton(panelX + 12, buttonY, "Edit GUIs", "edit and move all guis", mouseX, mouseY);
            currentY = buttonY + getEditButtonHeight("Edit GUIs", "edit and move all guis") + 15;
        }
    }
    
    private void drawEditButton(int x, int y, String label, String description, int mouseX, int mouseY) {
        FontRenderer fr = field_146289_q;
        float scaleFactor = getScaleFactor();
        int buttonWidth = (int)(60 * scaleFactor);  // Scale for smaller screens
        int buttonHeight = (int)(18 * scaleFactor);  // Scale for smaller screens
        
        // Calculate panel dimensions for bounds checking (use scaled values for responsive UI)
        int borderThickness = getBorderThickness();
        int categoryWidth = getCategoryWidth();
        int infoWidth = getInfoWidth();
        int gap = getGap();
        int totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        int margin = Math.max(MIN_MARGIN, (int)(MIN_MARGIN * getScaleFactor()));
        int maxWidth = field_146294_l - (margin * 2);
        if (totalWidth > maxWidth) {
            float scale = (float)maxWidth / totalWidth;
            categoryWidth = (int)(categoryWidth * scale);
            infoWidth = (int)(infoWidth * scale);
            gap = (int)(gap * scale);
            totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        }
        int baseX = Math.max(margin, (field_146294_l - totalWidth) / 2);
        int panelX = baseX + categoryWidth + gap + (borderThickness * 2);
        int panelWidth = infoWidth;
        
        // Calculate box size based on content - same as toggle switch
        // Scale description width for smaller screens
        int descWidth = (int)(140 * scaleFactor);
        List<String> descLines = fr.func_78271_c(description, descWidth);
        int lineHeight = (int)(10 * scaleFactor);
        int descHeight = Math.min(descLines.size(), 2) * lineHeight;
        int boxWidth = getBoxWidth(panelWidth) - (int)(6 * scaleFactor);
        int boxHeight = Math.max((int)(35 * scaleFactor), (int)(15 * scaleFactor) + buttonHeight + descHeight + (int)(5 * scaleFactor));
        
        // Ensure box fits within panel bounds
        int scrollbarSpace = 11;
        int maxBoxWidth = panelWidth - (x - panelX) - 10 - scrollbarSpace - 5;  // Subtract 5px for shadows
        if (boxWidth > maxBoxWidth) {
            boxWidth = maxBoxWidth;
        }
        // Shadows extend 5px to the right (1px + 2px + 1px + 1px), so we need 5px extra space
        if (x + boxWidth + 5 > panelX + panelWidth - 10 - scrollbarSpace) {
            boxWidth = (panelX + panelWidth - 10 - scrollbarSpace - 5) - x;  // Subtract 5px for shadows
        }
        
        // Draw outer shadow (same as toggle switch)
        // Draw outer shadow (1px dark) - draw right and bottom FIRST, then top and left lighter border
        // Draw outer shadow right side (1px dark) - added 1px at top, removed bottom px
        Gui.func_73734_a(x + boxWidth + 1, y - 1, x + boxWidth + 2, y + boxHeight + 1, SHADOW_OUTER_DARK);
        // Draw outer shadow bottom side (1px dark) - full length, extends 3px more to right
        Gui.func_73734_a(x - 2, y + boxHeight + 1, x + boxWidth + 5, y + boxHeight + 2, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px to the right (on right side) - removed bottom px
        Gui.func_73734_a(x + boxWidth + 2, y, x + boxWidth + 4, y + boxHeight + 1, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px to the right (follows pattern of 2px shadow) - removed bottom px
        Gui.func_73734_a(x + boxWidth + 4, y, x + boxWidth + 5, y + boxHeight + 1, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px down (on bottom side) - removed far left 2px, extends 3px more to right
        Gui.func_73734_a(x, y + boxHeight + 2, x + boxWidth + 5, y + boxHeight + 4, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px down (follows pattern of 2px shadow) - extends 3px more to right for corner
        Gui.func_73734_a(x, y + boxHeight + 4, x + boxWidth + 5, y + boxHeight + 5, SHADOW_OUTER_DARK);
        Gui.func_73734_a(x - 1, y - 2, x + boxWidth + 2, y - 1, ACCENT_COLOR);
        Gui.func_73734_a(x - 2, y - 2, x - 1, y + boxHeight + 2, ACCENT_COLOR);
        
        // Draw border outline (all sides)
        Gui.func_73734_a(x - 1, y - 1, x + boxWidth + 1, y, PANEL_BORDER);
        Gui.func_73734_a(x - 1, y + boxHeight, x + boxWidth + 1, y + boxHeight + 1, PANEL_BORDER);
        Gui.func_73734_a(x - 1, y - 1, x, y + boxHeight + 1, PANEL_BORDER);
        Gui.func_73734_a(x + boxWidth, y - 1, x + boxWidth + 1, y + boxHeight + 1, PANEL_BORDER);
        Gui.func_73734_a(x, y, x + boxWidth, y + boxHeight, PANEL_BORDER);
        
        // Draw title (centered horizontally in left half) - with bounds checking and scaling
        int titleY = y + (int)(8 * scaleFactor);
        // Scale title font size for smaller screens
        org.lwjgl.opengl.GL11.glPushMatrix();
        org.lwjgl.opengl.GL11.glScalef(scaleFactor, scaleFactor, 1.0f);
        int scaledTitleX = (int)(x / scaleFactor);
        int scaledTitleY = (int)(titleY / scaleFactor);
        int titleX = scaledTitleX + (int)((boxWidth / scaleFactor / 2 - fr.func_78256_a(label)) / 2);
        // Ensure title doesn't extend past left half boundary
        int leftHalfRight = scaledTitleX + (int)(boxWidth / scaleFactor / 2);
        int padding = (int)(5 / scaleFactor);
        if (titleX + fr.func_78256_a(label) > leftHalfRight - padding) {
            titleX = leftHalfRight - fr.func_78256_a(label) - padding;
        }
        if (titleX < scaledTitleX + padding) {
            titleX = scaledTitleX + padding;
        }
        fr.func_78276_b(label, titleX, scaledTitleY, TEXT_BASE);
        org.lwjgl.opengl.GL11.glPopMatrix();
        
        // Draw button (below title, centered horizontally in left half) - use same button drawing as credits buttons
        int buttonX = x + (boxWidth / 2 - buttonWidth) / 2;
        int buttonY = y + (int)(25 * scaleFactor);  // Scaled gap
        
        // Check if mouse is hovering over button
        boolean hovered = mouseX >= buttonX - 1 && mouseX <= buttonX + buttonWidth + 1 && mouseY >= buttonY - 1 && mouseY <= buttonY + buttonHeight + 1;
        int buttonBgColor = hovered ? ACCENT_COLOR : PANEL_BORDER;
        
        // Button outer shadow (1px dark) - draw right and bottom FIRST, then top and left lighter border
        // Draw outer shadow right side (1px dark) - added 1px at top, removed bottom px, no gap
        Gui.func_73734_a(buttonX + buttonWidth + 1, buttonY - 1, buttonX + buttonWidth + 2, buttonY + buttonHeight + 1, SHADOW_OUTER_DARK);
        // Draw outer shadow bottom side (1px dark) - full length, no gap, add 1px on left, extends 3px more to right
        Gui.func_73734_a(buttonX - 1, buttonY + buttonHeight + 1, buttonX + buttonWidth + 5, buttonY + buttonHeight + 2, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px to the right (on right side) - removed bottom px
        Gui.func_73734_a(buttonX + buttonWidth + 2, buttonY, buttonX + buttonWidth + 4, buttonY + buttonHeight + 1, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px to the right (follows pattern of 2px shadow) - removed bottom px
        Gui.func_73734_a(buttonX + buttonWidth + 4, buttonY, buttonX + buttonWidth + 5, buttonY + buttonHeight + 1, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px down (on bottom side) - extends 3px more to right
        Gui.func_73734_a(buttonX, buttonY + buttonHeight + 2, buttonX + buttonWidth + 5, buttonY + buttonHeight + 4, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px down (follows pattern of 2px shadow) - extends 3px more to right for corner
        Gui.func_73734_a(buttonX, buttonY + buttonHeight + 4, buttonX + buttonWidth + 5, buttonY + buttonHeight + 5, SHADOW_OUTER_DARK);
        // Draw outer lighter border (top and left) - top shadow starts 1px less to the left
        Gui.func_73734_a(buttonX - 1, buttonY - 2, buttonX + buttonWidth + 2, buttonY - 1, SHADOW_OUTER_LIGHT_COLOR);
        Gui.func_73734_a(buttonX - 2, buttonY - 2, buttonX - 1, buttonY + buttonHeight + 2, SHADOW_OUTER_LIGHT_COLOR);
        // Button border
        Gui.func_73734_a(buttonX - 1, buttonY - 1, buttonX + buttonWidth + 1, buttonY + buttonHeight + 1, PANEL_BORDER);
        // Button background
        Gui.func_73734_a(buttonX, buttonY, buttonX + buttonWidth, buttonY + buttonHeight, buttonBgColor);
        // Button text - scaled for smaller screens
        org.lwjgl.opengl.GL11.glPushMatrix();
        org.lwjgl.opengl.GL11.glScalef(scaleFactor, scaleFactor, 1.0f);
        int scaledButtonX = (int)(buttonX / scaleFactor);
        int scaledButtonY = (int)(buttonY / scaleFactor);
        int buttonTextWidth = fr.func_78256_a("Edit");
        fr.func_78276_b("Edit", scaledButtonX + (int)((buttonWidth / scaleFactor - buttonTextWidth) / 2), scaledButtonY + (int)(5 / scaleFactor), TEXT_BASE);
        org.lwjgl.opengl.GL11.glPopMatrix();
        
        // Draw description (right half) - with bounds checking and scaling
        int descAreaWidth = boxWidth / 2;
        int descAreaX = x + boxWidth / 2 - (int)(10 * scaleFactor);
        int descAreaY = y + (int)(5 * scaleFactor);
        int maxDescHeight = boxHeight - (int)(10 * scaleFactor);
        int maxLines = Math.min(descLines.size(), maxDescHeight / lineHeight);
        int descRightBound = x + boxWidth - (int)(5 * scaleFactor);
        int descPadding = (int)(5 * scaleFactor);
        for (int i = 0; i < maxLines && (descAreaY + (i * lineHeight)) < (y + boxHeight - descPadding); i++) {
            String line = descLines.get(i);
            // Scale description font size for smaller screens
            org.lwjgl.opengl.GL11.glPushMatrix();
            org.lwjgl.opengl.GL11.glScalef(scaleFactor, scaleFactor, 1.0f);
            int scaledDescAreaX = (int)(descAreaX / scaleFactor);
            int scaledDescAreaY = (int)((descAreaY + (i * lineHeight)) / scaleFactor);
            int lineX = scaledDescAreaX + (int)(descPadding / scaleFactor);
            int scaledDescRightBound = (int)(descRightBound / scaleFactor);
            // Ensure text doesn't extend past right boundary
            if (lineX + fr.func_78256_a(line) > scaledDescRightBound) {
                // Truncate text if needed
                String truncated = fr.func_78269_a(line, scaledDescRightBound - lineX - (int)(3 / scaleFactor)) + "...";
                fr.func_78276_b(truncated, lineX, scaledDescAreaY, TEXT_MUTED);
            } else {
                fr.func_78276_b(line, lineX, scaledDescAreaY, TEXT_MUTED);
            }
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }
    
    private int getEditButtonHeight(String label, String description) {
        FontRenderer fr = field_146289_q;
        List<String> descLines = fr.func_78271_c(description, 140);
        int descHeight = Math.min(descLines.size(), 2) * 10;
        return Math.max(35, 15 + 18 + descHeight + 5);  // buttonHeight = 18
    }
    
    private void handleGuiCategoryClicks(int mouseX, int mouseY) {
        // Use same scaling logic as drawInfoPanel
        int borderThickness = getBorderThickness();
        int topBorderThickness = getTopBorderThickness();
        int categoryWidth = getCategoryWidth();
        int infoWidth = getInfoWidth();
        int gap = getGap();
        int totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        int margin = Math.max(MIN_MARGIN, (int)(MIN_MARGIN * getScaleFactor()));
        int maxWidth = field_146294_l - (margin * 2);
        if (totalWidth > maxWidth) {
            float scale = (float)maxWidth / totalWidth;
            categoryWidth = (int)(categoryWidth * scale);
            infoWidth = (int)(infoWidth * scale);
            gap = (int)(gap * scale);
            totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        }
        int baseX = Math.max(margin, (field_146294_l - totalWidth) / 2);
        int panelX = baseX + categoryWidth + gap + (borderThickness * 2);
        int fullHeight = field_146295_m - getFullHeightOffset();
        int minPanelHeight = scale(40);
        int panelHeight = Math.max(minPanelHeight, (int) (fullHeight * Math.max(0.05f, openProgress))) - borderThickness - topBorderThickness;
        int totalPanelHeight = panelHeight + borderThickness + topBorderThickness;
        int panelY = (field_146295_m - totalPanelHeight) / 2 + topBorderThickness;
        
        int contentPadding = 10;
        int contentTop = panelY + 10;
        int startY = contentTop - (int)infoScrollOffset;  // 10px from top border (matches drawing)
        
        float scaleFactor = getScaleFactor();
        int boxWidth = getBoxWidth(infoWidth);
        int buttonWidth = (int)(60 * scaleFactor);  // Scaled
        int buttonHeight = (int)(18 * scaleFactor);  // Scaled
        int itemSpacing = 45;  // Increased gap between UIs
        
        int currentY = startY;
        
        // Filter UI elements based on search text
        String searchLower = searchText.toLowerCase();
        boolean showEditGuis = searchText.isEmpty() || "edit guis".toLowerCase().contains(searchLower) || "edit".contains(searchLower) || "gui".contains(searchLower);
        
        // Edit GUIs button click detection
        if (showEditGuis) {
            int buttonY = currentY;  // startY is already 10px from top border
            int buttonX = panelX + 12 + (boxWidth / 2 - buttonWidth) / 2;
            int buttonClickY = buttonY + (int)(25 * scaleFactor);  // y + 25 from drawEditButton (gap added, scaled)
            
            if (mouseX >= buttonX && mouseX <= buttonX + buttonWidth && mouseY >= buttonClickY && mouseY <= buttonClickY + buttonHeight) {
                // Handle edit button click - TODO: implement edit GUI functionality
                System.out.println("Edit GUIs button clicked!");
            }
        }
    }
    
    private void drawDevCategoryContent(int panelX, int panelY, int panelWidth, int panelHeight, int mouseX, int mouseY) {
        int contentPadding = 10;
        int contentTop = panelY + 10;
        int contentBottom = panelY + panelHeight - 10;
        int contentHeight = contentBottom - contentTop;
        int startY = contentTop - (int)infoScrollOffset + 5;  // 15px from top border (contentTop is panelY + 10, so +5 = 15px)
        int itemSpacing = 45;  // Increased gap between UIs
        FontRenderer fr = field_146289_q;
        
        // Filter UI elements based on search text
        String searchLower = searchText.toLowerCase();
        boolean showCredits = searchText.isEmpty() || "credits".toLowerCase().contains(searchLower) || "files".toLowerCase().contains(searchLower) || "creator".toLowerCase().contains(searchLower) || "developer".toLowerCase().contains(searchLower) || "github".toLowerCase().contains(searchLower) || "discord".toLowerCase().contains(searchLower);
        
        int currentY = startY;
        
        // Credits & files dropdown - at the top (startY is already 10px from top border)
        if (showCredits) {
            int dropdownY = currentY;
            drawCreditsDropdown(panelX + 12, dropdownY, "Credits & files", "Credits and source files", creditsExpanded, mouseX, mouseY);
            currentY = dropdownY + getCreditsDropdownHeight(creditsExpanded) + 15;
        }
    }
    
    private void drawCreditsDropdown(int x, int y, String label, String description, boolean expanded, int mouseX, int mouseY) {
        FontRenderer fr = field_146289_q;
        float scaleFactor = getScaleFactor();
        
        // Calculate panel dimensions for bounds checking (use scaled values for responsive UI)
        int borderThickness = getBorderThickness();
        int categoryWidth = getCategoryWidth();
        int infoWidth = getInfoWidth();
        int gap = getGap();
        int totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        int margin = Math.max(MIN_MARGIN, (int)(MIN_MARGIN * getScaleFactor()));
        int maxWidth = field_146294_l - (margin * 2);
        if (totalWidth > maxWidth) {
            float scale = (float)maxWidth / totalWidth;
            categoryWidth = (int)(categoryWidth * scale);
            infoWidth = (int)(infoWidth * scale);
            gap = (int)(gap * scale);
            totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        }
        int baseX = Math.max(margin, (field_146294_l - totalWidth) / 2);
        int panelX = baseX + categoryWidth + gap + (borderThickness * 2);
        int panelWidth = infoWidth;
        
        // Calculate box size - same as external software dropdown
        int boxWidth = Math.min(360, panelWidth - 20) - 6;
        int boxHeight = 25;
        
        // Ensure box fits within panel bounds - leave space for scrollbar AND right border
        int scrollbarSpace = 11;
        int maxBoxWidth = panelWidth - (x - panelX) - 10 - scrollbarSpace - 1;  // Subtract scrollbar space and 1px for right border
        if (boxWidth > maxBoxWidth) {
            boxWidth = maxBoxWidth;
        }
        // Ensure box doesn't extend past panel bounds (leave space for scrollbar AND right border)
        // Right border is 1px, so we need 1px extra space
        // Shadows extend 5px to the right (1px + 2px + 1px + 1px), so we need 5px extra space
        if (x + boxWidth + 5 > panelX + panelWidth - 10 - scrollbarSpace) {
            boxWidth = (panelX + panelWidth - 10 - scrollbarSpace - 5) - x;  // Subtract 5px for shadows
        }
        
        // Draw outer shadow (1px dark) - draw right and bottom FIRST, then top and left lighter border
        // Draw outer shadow right side (1px dark) - added 1px at top, removed bottom px
        Gui.func_73734_a(x + boxWidth + 1, y - 1, x + boxWidth + 2, y + boxHeight + 1, SHADOW_OUTER_DARK);
        // Draw outer shadow bottom side (1px dark) - full length, extends 3px more to right
        Gui.func_73734_a(x - 2, y + boxHeight + 1, x + boxWidth + 5, y + boxHeight + 2, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px to the right (on right side) - removed bottom px
        Gui.func_73734_a(x + boxWidth + 2, y, x + boxWidth + 4, y + boxHeight + 1, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px to the right (follows pattern of 2px shadow) - removed bottom px
        Gui.func_73734_a(x + boxWidth + 4, y, x + boxWidth + 5, y + boxHeight + 1, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px down (on bottom side) - removed far left 2px, extends 3px more to right
        Gui.func_73734_a(x, y + boxHeight + 2, x + boxWidth + 5, y + boxHeight + 4, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px down (follows pattern of 2px shadow) - extends 3px more to right for corner
        Gui.func_73734_a(x, y + boxHeight + 4, x + boxWidth + 5, y + boxHeight + 5, SHADOW_OUTER_DARK);
        // Draw outer lighter border (top and left) - top shadow starts 1px less to the left (x - 1 instead of x - 2)
        // Left side uses same lighter border as top
        Gui.func_73734_a(x - 1, y - 2, x + boxWidth + 2, y - 1, ACCENT_COLOR);
        Gui.func_73734_a(x - 2, y - 2, x - 1, y + boxHeight + 2, ACCENT_COLOR);
        // Draw background box with border color (dark outline)
        // Draw border outline (all sides) - RIGHT BORDER MUST BE VISIBLE
        Gui.func_73734_a(x - 1, y - 1, x + boxWidth + 1, y, PANEL_BORDER);  // Top border
        Gui.func_73734_a(x - 1, y + boxHeight, x + boxWidth + 1, y + boxHeight + 1, PANEL_BORDER);  // Bottom border
        Gui.func_73734_a(x - 1, y - 1, x, y + boxHeight + 1, PANEL_BORDER);  // Left border
        Gui.func_73734_a(x + boxWidth, y - 1, x + boxWidth + 1, y + boxHeight + 1, PANEL_BORDER);  // Right border - CRITICAL: must be visible
        // Draw background fill
        Gui.func_73734_a(x, y, x + boxWidth, y + boxHeight, PANEL_BORDER);
        // NO inner lighter border on right and bottom - outer shadow is enough
        
        // Draw arrow on left side (far left) - CENTERED VERTICALLY in box (boxHeight = 25, center = 12.5)
        int arrowX = x + 7;  // Moved right 2px
        int arrowY = y + boxHeight / 2;  // Centered vertically: boxHeight 25 / 2 = 12.5 (will be 12 as int)
        // Credits dropdown: closed = right arrow, open = down arrow
        if (expanded) {
            drawArrowDown(arrowX, arrowY, 0xFFFFFFFF);  // Open = down arrow
        } else {
            drawArrowRight(arrowX, arrowY, 0xFFFFFFFF);  // Closed = right arrow
        }
        
        // Draw title on left side (tiny bit to the right of arrow) - CENTERED VERTICALLY to match arrow - scaled for smaller screens
        int titleX = x + 18;  // Tiny bit to the right of arrow (fixed position, doesn't scale to prevent overlap)
        // Center text vertically: arrowY is y + boxHeight / 2 = y + 12, font height is 8px
        // To center text at same height as arrow, text top should be at arrowY - 4 = y + 8
        int textY = arrowY - 4;  // Center text vertically to match arrow (fixed position)
        // Scale title font size for smaller screens (but keep position fixed to prevent overlap)
        // Use minimum scale of 0.85 so text stays readable on small screens
        float textScale = Math.max(scaleFactor, 0.85f);
        org.lwjgl.opengl.GL11.glPushMatrix();
        org.lwjgl.opengl.GL11.glScalef(textScale, textScale, 1.0f);
        int scaledTitleX = (int)(titleX / textScale);
        int scaledTextY = (int)(textY / textScale);
        fr.func_78276_b(label, scaledTitleX, scaledTextY, TEXT_BASE);
        org.lwjgl.opengl.GL11.glPopMatrix();
        
        // No description for credits dropdown
        
        // Draw nested UIs if expanded - positioned directly below main UI, moves with UI when scrolling
        if (expanded) {
            // Nested UIs start directly below main UI
            int nestedUIsStartY = y + boxHeight + 10;  // 10px gap below main UI (5px + 5px lower for first option)
            int nestedUIGap = 10;
            int nestedUIWidth = (int)(boxWidth * 0.9f);
            int nestedUIHeight = 50;
            
            int maxNestedUIWidth = panelWidth - (x - panelX) - 20 - scrollbarSpace;
            if (nestedUIWidth > maxNestedUIWidth) {
                nestedUIWidth = maxNestedUIWidth;
            }
            int nestedUIX = x + (boxWidth - nestedUIWidth) / 2;
            if (nestedUIX + nestedUIWidth > panelX + panelWidth - 10 - scrollbarSpace) {
                nestedUIX = panelX + panelWidth - 10 - scrollbarSpace - nestedUIWidth;
            }
            
            // First nested UI: Developer & Help
            int nestedUIY1 = nestedUIsStartY;
            drawCreditsNestedUI(nestedUIX, nestedUIY1, nestedUIWidth, nestedUIHeight, "Developer & Help", "The Creator and Developer of WestClient", mouseX, mouseY, "GitHub", "https://github.com/WestDevsHypixel");
            
            // Second nested UI: West Client Github
            int nestedUIY2 = nestedUIsStartY + nestedUIHeight + nestedUIGap;
            drawCreditsNestedUI(nestedUIX, nestedUIY2, nestedUIWidth, nestedUIHeight, "West Client Github", "The Offical WestClient Github", mouseX, mouseY, "GitHub", "https://github.com/WestDevsHypixel/WestClient");
            
            // Third nested UI: Discord Server
            int nestedUIY3 = nestedUIsStartY + (nestedUIHeight + nestedUIGap) * 2;
            drawCreditsNestedUI(nestedUIX, nestedUIY3, nestedUIWidth, nestedUIHeight, "Discord Server", "the offical discord server of WestClient", mouseX, mouseY, "Discord", "https://discord.gg/j5wAu66W6F");
        }
    }
    
    private void drawCreditsNestedUI(int x, int y, int width, int height, String title, String description, int mouseX, int mouseY, String buttonText, String url) {
        FontRenderer fr = field_146289_q;
        float scaleFactor = getScaleFactor();
        
        // Draw outer shadow
        // Draw outer shadow right side (1px dark) - added 1px at top, removed bottom px
        Gui.func_73734_a(x + width + 1, y - 1, x + width + 2, y + height + 1, SHADOW_OUTER_DARK);
        // Draw outer shadow bottom side (1px dark) - full length, extends 3px more to right
        Gui.func_73734_a(x - 2, y + height + 1, x + width + 5, y + height + 2, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px to the right (on right side) - removed bottom px
        Gui.func_73734_a(x + width + 2, y, x + width + 4, y + height + 1, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px to the right (follows pattern of 2px shadow) - removed bottom px
        Gui.func_73734_a(x + width + 4, y, x + width + 5, y + height + 1, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px down (on bottom side) - removed far left 2px, extends 3px more to right
        Gui.func_73734_a(x, y + height + 2, x + width + 5, y + height + 4, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px down (follows pattern of 2px shadow) - extends 3px more to right for corner
        Gui.func_73734_a(x, y + height + 4, x + width + 5, y + height + 5, SHADOW_OUTER_DARK);
        Gui.func_73734_a(x - 1, y - 2, x + width + 2, y - 1, ACCENT_COLOR);
        Gui.func_73734_a(x - 2, y - 2, x - 1, y + height + 2, ACCENT_COLOR);
        
        // Draw border and background
        Gui.func_73734_a(x - 1, y - 1, x + width + 1, y + height + 1, PANEL_BORDER);
        Gui.func_73734_a(x, y, x + width, y + height, PANEL_BORDER);
        
        // Draw title (left side, centered horizontally in left half) - scaled for smaller screens
        int titleY = y + (int)(8 * scaleFactor);
        org.lwjgl.opengl.GL11.glPushMatrix();
        org.lwjgl.opengl.GL11.glScalef(scaleFactor, scaleFactor, 1.0f);
        int scaledTitleX = (int)(x / scaleFactor);
        int scaledTitleY = (int)(titleY / scaleFactor);
        int titleX = scaledTitleX + (int)((width / scaleFactor / 2 - fr.func_78256_a(title)) / 2);  // Centered in left half
        fr.func_78276_b(title, titleX, scaledTitleY, TEXT_BASE);
        org.lwjgl.opengl.GL11.glPopMatrix();
        
        // Draw button (below title, centered horizontally in left half) - scaled for smaller screens
        int buttonWidth = (int)(70 * scaleFactor);
        int buttonHeight = (int)(16 * scaleFactor);
        int buttonX = x + (width / 2 - buttonWidth) / 2;  // Centered in left half
        int buttonY = titleY + (int)(16 * scaleFactor);  // Below title (scaled) - moved down 4px more
        
        // Check if mouse is hovering
        boolean hovered = mouseX >= buttonX - 1 && mouseX <= buttonX + buttonWidth + 1 && mouseY >= buttonY - 1 && mouseY <= buttonY + buttonHeight + 1;
        int buttonBgColor = hovered ? ACCENT_COLOR : PANEL_BORDER;
        
        // Button outer shadow (1px dark) - draw right and bottom FIRST, then top and left lighter border
        // Draw outer shadow right side (1px dark) - starts directly at border edge, added 1px at top, removed bottom px
        Gui.func_73734_a(buttonX + buttonWidth + 1, buttonY - 1, buttonX + buttonWidth + 2, buttonY + buttonHeight + 1, SHADOW_OUTER_DARK);
        // Draw outer shadow bottom side (1px dark) - starts directly at border edge, full length, add 1px on left, extends 3px more to right
        Gui.func_73734_a(buttonX - 1, buttonY + buttonHeight + 1, buttonX + buttonWidth + 5, buttonY + buttonHeight + 2, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px to the right (on right side) - removed bottom px
        Gui.func_73734_a(buttonX + buttonWidth + 2, buttonY, buttonX + buttonWidth + 4, buttonY + buttonHeight + 1, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px to the right (follows pattern of 2px shadow) - removed bottom px
        Gui.func_73734_a(buttonX + buttonWidth + 4, buttonY, buttonX + buttonWidth + 5, buttonY + buttonHeight + 1, SHADOW_OUTER_DARK);
        // Draw 2px shadow offset 2px down (on bottom side) - extends 3px more to right
        Gui.func_73734_a(buttonX, buttonY + buttonHeight + 2, buttonX + buttonWidth + 5, buttonY + buttonHeight + 4, SHADOW_OUTER_DARK);
        // Draw 1px shadow offset 4px down (follows pattern of 2px shadow) - extends 3px more to right for corner
        Gui.func_73734_a(buttonX, buttonY + buttonHeight + 4, buttonX + buttonWidth + 5, buttonY + buttonHeight + 5, SHADOW_OUTER_DARK);
        // Draw outer lighter border (top and left) - connects directly to border edges
        Gui.func_73734_a(buttonX - 1, buttonY - 2, buttonX + buttonWidth + 2, buttonY - 1, SHADOW_OUTER_LIGHT_COLOR);
        Gui.func_73734_a(buttonX - 2, buttonY - 2, buttonX - 1, buttonY + buttonHeight + 2, SHADOW_OUTER_LIGHT_COLOR);
        // Button border
        Gui.func_73734_a(buttonX - 1, buttonY - 1, buttonX + buttonWidth + 1, buttonY + buttonHeight + 1, PANEL_BORDER);
        // Button background
        Gui.func_73734_a(buttonX, buttonY, buttonX + buttonWidth, buttonY + buttonHeight, buttonBgColor);
        // Button text - scaled for smaller screens
        org.lwjgl.opengl.GL11.glPushMatrix();
        org.lwjgl.opengl.GL11.glScalef(scaleFactor, scaleFactor, 1.0f);
        int scaledButtonX = (int)(buttonX / scaleFactor);
        int scaledButtonY = (int)(buttonY / scaleFactor);
        int buttonTextWidth = fr.func_78256_a(buttonText);
        fr.func_78276_b(buttonText, scaledButtonX + (int)((buttonWidth / scaleFactor - buttonTextWidth) / 2), scaledButtonY + (int)(4 / scaleFactor), TEXT_BASE);
        org.lwjgl.opengl.GL11.glPopMatrix();
        
        // Draw description (right side, half UI width) - scaled for smaller screens
        int descAreaWidth = width / 2;  // Half UI width
        int descAreaX = x + width / 2 - (int)(10 * scaleFactor);  // Right half, moved left (scaled)
        int descAreaY = y + (int)(5 * scaleFactor);  // Top left of description area (scaled)
        int descWidth = (int)((descAreaWidth - 20) * scaleFactor);
        List<String> descLines = fr.func_78271_c(description, descWidth);
        int maxDescHeight = height - (int)(10 * scaleFactor);  // Bottom right constraint (scaled)
        int lineHeight = (int)(10 * scaleFactor);
        int maxLines = Math.min(descLines.size(), maxDescHeight / lineHeight);
        int descPadding = (int)(5 * scaleFactor);
        for (int i = 0; i < maxLines && (descAreaY + (i * lineHeight)) < (y + height - descPadding); i++) {
            org.lwjgl.opengl.GL11.glPushMatrix();
            org.lwjgl.opengl.GL11.glScalef(scaleFactor, scaleFactor, 1.0f);
            int scaledDescAreaX = (int)(descAreaX / scaleFactor);
            int scaledDescAreaY = (int)((descAreaY + (i * lineHeight)) / scaleFactor);
            fr.func_78276_b(descLines.get(i), scaledDescAreaX + (int)(descPadding / scaleFactor), scaledDescAreaY, TEXT_MUTED);
            org.lwjgl.opengl.GL11.glPopMatrix();
        }
    }
    
    private int getCreditsDropdownHeight(boolean expanded) {
        int baseHeight = 25;
        if (expanded) {
            int nestedUIHeight = 50;
            int nestedUIGap = 10;
            return baseHeight + 10 + nestedUIHeight * 3 + nestedUIGap * 2;  // 10px gap (5px + 5px lower for first option) + 3 nested UIs + 2 gaps between them
        }
        return baseHeight;
    }
    
    private void drawCustomThemeUI(int x, int y, int mouseX, int mouseY) {
        FontRenderer fr = field_146289_q;
        
        // Calculate panel dimensions for bounds checking (use scaled values)
        int borderThickness = getBorderThickness();
        int categoryWidth = getCategoryWidth();
        int infoWidth = getInfoWidth();
        int gap = getGap();
        int totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        int margin = Math.max(MIN_MARGIN, (int)(MIN_MARGIN * getScaleFactor()));
        int maxWidth = field_146294_l - (margin * 2);
        if (totalWidth > maxWidth) {
            float scale = (float)maxWidth / totalWidth;
            categoryWidth = (int)(categoryWidth * scale);
            infoWidth = (int)(infoWidth * scale);
            gap = (int)(gap * scale);
            totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        }
        int baseX = Math.max(margin, (field_146294_l - totalWidth) / 2);
        int panelX = baseX + categoryWidth + gap + (borderThickness * 2);
        int panelWidth = infoWidth;
        
        // Calculate box size (use getBoxWidth for responsive sizing)
        int boxWidth = getBoxWidth(panelWidth) - 6;
        int textboxHeight = 16;
        int labelHeight = 10;
        int gapBetweenTextboxes = scale(10);
        int boxHeight = 8 + labelHeight + 5 + textboxHeight + 5;  // Top padding + label + gap + textbox + padding (removed title)
        
        // Ensure box fits within panel bounds
        int scrollbarSpace = 11;
        int maxBoxWidth = panelWidth - (x - panelX) - 10 - scrollbarSpace - 5;
        if (boxWidth > maxBoxWidth) {
            boxWidth = maxBoxWidth;
        }
        if (x + boxWidth + 5 > panelX + panelWidth - 10 - scrollbarSpace) {
            boxWidth = (panelX + panelWidth - 10 - scrollbarSpace - 5) - x;
        }
        
        // Draw outer shadow (same as other UIs)
        Gui.func_73734_a(x + boxWidth + 1, y - 1, x + boxWidth + 2, y + boxHeight + 1, SHADOW_OUTER_DARK);
        Gui.func_73734_a(x - 2, y + boxHeight + 1, x + boxWidth + 5, y + boxHeight + 2, SHADOW_OUTER_DARK);
        Gui.func_73734_a(x + boxWidth + 2, y, x + boxWidth + 4, y + boxHeight + 1, SHADOW_OUTER_DARK);
        Gui.func_73734_a(x + boxWidth + 4, y, x + boxWidth + 5, y + boxHeight + 1, SHADOW_OUTER_DARK);
        Gui.func_73734_a(x, y + boxHeight + 2, x + boxWidth + 5, y + boxHeight + 4, SHADOW_OUTER_DARK);
        Gui.func_73734_a(x, y + boxHeight + 4, x + boxWidth + 5, y + boxHeight + 5, SHADOW_OUTER_DARK);
        Gui.func_73734_a(x - 1, y - 2, x + boxWidth + 2, y - 1, ACCENT_COLOR);
        Gui.func_73734_a(x - 2, y - 2, x - 1, y + boxHeight + 2, ACCENT_COLOR);
        
        // Draw border and background
        Gui.func_73734_a(x - 1, y - 1, x + boxWidth + 1, y, PANEL_BORDER);
        Gui.func_73734_a(x - 1, y + boxHeight, x + boxWidth + 1, y + boxHeight + 1, PANEL_BORDER);
        Gui.func_73734_a(x - 1, y - 1, x, y + boxHeight + 1, PANEL_BORDER);
        Gui.func_73734_a(x + boxWidth, y - 1, x + boxWidth + 1, y + boxHeight + 1, PANEL_BORDER);
        Gui.func_73734_a(x, y, x + boxWidth, y + boxHeight, PANEL_BORDER);
        
        // Calculate textbox layout: 3 textboxes on one line, each 25% width with gaps
        int usableWidth = boxWidth - 20;  // Subtract padding on each side
        int textboxWidth = (int)(usableWidth * 0.25f);  // 25% of usable width
        int totalTextboxWidth = textboxWidth * 3;
        int totalGapWidth = usableWidth - totalTextboxWidth;
        int gapSize = totalGapWidth / 4;  // 4 gaps: before first, between 1-2, between 2-3, after third
        
        int labelY = y + 8;  // Start labels at top (removed title)
        int textboxY = labelY + labelHeight + 5;
        int startX = x + 10 + gapSize;
        
        // Primary color textbox
        int primaryX = startX;
        drawColorTextBox(primaryX, textboxY, textboxWidth, textboxHeight, "Primary", customPrimaryColor, customThemePrimaryFocused, mouseX, mouseY, labelY);
        
        // Secondary color textbox
        int secondaryX = primaryX + textboxWidth + gapSize;
        drawColorTextBox(secondaryX, textboxY, textboxWidth, textboxHeight, "Secondary", customSecondaryColor, customThemeSecondaryFocused, mouseX, mouseY, labelY);
        
        // Accent color textbox
        int accentX = secondaryX + textboxWidth + gapSize;
        drawColorTextBox(accentX, textboxY, textboxWidth, textboxHeight, "Accent", customAccentColor, customThemeAccentFocused, mouseX, mouseY, labelY);
    }
    
    private void drawColorTextBox(int x, int y, int width, int height, String label, String value, boolean focused, int mouseX, int mouseY, int labelY) {
        FontRenderer fr = field_146289_q;
        
        // Check if hovering
        boolean hovered = mouseX >= x - 1 && mouseX <= x + width + 1 && mouseY >= y - 1 && mouseY <= y + height + 1;
        
        // Draw label above textbox
        fr.func_78276_b(label + ":", x, labelY, TEXT_MUTED);
        
        // Draw textbox background
        int bgColor = hovered ? ACCENT_COLOR : 0xFF0F0F0F;
        Gui.func_73734_a(x, y, x + width, y + height, bgColor);
        
        // Draw textbox border
        int borderColor = focused ? ACCENT_COLOR : (hovered ? ACCENT_COLOR : PANEL_BORDER);
        Gui.func_73734_a(x - 1, y - 1, x + width + 1, y, borderColor);
        Gui.func_73734_a(x - 1, y + height, x + width + 1, y + height + 1, borderColor);
        Gui.func_73734_a(x - 1, y - 1, x, y + height + 1, borderColor);
        Gui.func_73734_a(x + width, y - 1, x + width + 1, y + height + 1, borderColor);
        
        // Draw text
        String displayText = value + (focused && (System.currentTimeMillis() / 500) % 2 == 0 ? "_" : "");
        fr.func_78276_b(displayText, x + 3, y + 4, TEXT_BASE);
    }
    
    private int getCustomThemeUIHeight() {
        int textboxHeight = 16;
        int labelHeight = 10;
        return 8 + labelHeight + 5 + textboxHeight + 5;  // Top padding + label + gap + textbox + padding (removed title)
    }
    
    private void drawInventoryCategoryContent(int panelX, int panelY, int panelWidth, int panelHeight, int mouseX, int mouseY) {
        int contentPadding = 10;
        int contentTop = panelY + 10;
        int contentBottom = panelY + panelHeight - 10;
        int contentHeight = contentBottom - contentTop;
        int startY = contentTop - (int)infoScrollOffset + 5;  // 15px from top border (contentTop is panelY + 10, so +5 = 15px)
        int itemSpacing = 45;  // Increased gap between UIs
        FontRenderer fr = field_146289_q;
        
        // Filter UI elements based on search text and selected subcategory
        String searchLower = searchText.toLowerCase();
        boolean showBazaarSwitch = (selectedSubCategory.equals("Bazaar") || searchText.isEmpty()) && 
                                    (searchText.isEmpty() || "show bazaar prices".toLowerCase().contains(searchLower) || "bazaar".contains(searchLower) || "prices".contains(searchLower));
        boolean showAuctionHouseSwitch = (selectedSubCategory.equals("Auction House") || searchText.isEmpty()) && 
                                         (searchText.isEmpty() || "show auction house prices".toLowerCase().contains(searchLower) || "auction house".toLowerCase().contains(searchLower) || "prices".contains(searchLower));
        
        int currentY = startY;
        
        // Show bazaar prices switch - only show if Bazaar subcategory is selected
        if (showBazaarSwitch && selectedSubCategory.equals("Bazaar")) {
            int switchY = currentY;
            drawToggleSwitch(panelX + 12, switchY, "Show bazaar prices", "Display bazaar prices on items", showBazaarPrices, false);
            currentY = switchY + getToggleSwitchHeight("Show bazaar prices", "Display bazaar prices on items") + 15;
        }
        
        // Show auction house prices switch - only show if Auction House subcategory is selected
        if (showAuctionHouseSwitch && selectedSubCategory.equals("Auction House")) {
            int switchY = currentY;
            drawToggleSwitch(panelX + 12, switchY, "Show AH prices", "Display auction house prices on items", showAuctionHousePrices, false);
            currentY = switchY + getToggleSwitchHeight("Show AH prices", "Display auction house prices on items") + 15;
        }
    }
    
    private void handleInventoryCategoryClicks(int mouseX, int mouseY) {
        // Use same scaling logic as drawInfoPanel
        int borderThickness = getBorderThickness();
        int topBorderThickness = getTopBorderThickness();
        int categoryWidth = getCategoryWidth();
        int infoWidth = getInfoWidth();
        int gap = getGap();
        int totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        int margin = Math.max(MIN_MARGIN, (int)(MIN_MARGIN * getScaleFactor()));
        int maxWidth = field_146294_l - (margin * 2);
        if (totalWidth > maxWidth) {
            float scale = (float)maxWidth / totalWidth;
            categoryWidth = (int)(categoryWidth * scale);
            infoWidth = (int)(infoWidth * scale);
            gap = (int)(gap * scale);
            totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        }
        int baseX = Math.max(margin, (field_146294_l - totalWidth) / 2);
        int panelX = baseX + categoryWidth + gap + (borderThickness * 2);
        int fullHeight = field_146295_m - getFullHeightOffset();
        int minPanelHeight = scale(40);
        int panelHeight = Math.max(minPanelHeight, (int) (fullHeight * Math.max(0.05f, openProgress))) - borderThickness - topBorderThickness;
        int totalPanelHeight = panelHeight + borderThickness + topBorderThickness;
        int panelY = (field_146295_m - totalPanelHeight) / 2 + topBorderThickness;
        
        int contentPadding = 10;
        int contentTop = panelY + 10;
        int startY = contentTop - (int)infoScrollOffset + 5;  // 15px from top border (matches drawing)
        
        float scaleFactor = getScaleFactor();
        int boxWidth = getBoxWidth(infoWidth);
        int switchWidth = (int)(46 * scaleFactor);  // Scaled (match drawToggleSwitch)
        int switchHeight = (int)(18 * scaleFactor);  // Scaled (match drawToggleSwitch)
        int itemSpacing = 45;  // Increased gap between UIs
        
        int currentY = startY;
        
        // Filter UI elements based on search text and selected subcategory
        String searchLower = searchText.toLowerCase();
        boolean showBazaarSwitch = (selectedSubCategory.equals("Bazaar") || searchText.isEmpty()) && 
                                    (searchText.isEmpty() || "show bazaar prices".toLowerCase().contains(searchLower) || "bazaar".contains(searchLower) || "prices".contains(searchLower));
        boolean showAuctionHouseSwitch = (selectedSubCategory.equals("Auction House") || searchText.isEmpty()) && 
                                         (searchText.isEmpty() || "show auction house prices".toLowerCase().contains(searchLower) || "auction house".toLowerCase().contains(searchLower) || "prices".contains(searchLower));
        
        // Show bazaar prices switch click detection
        if (showBazaarSwitch && selectedSubCategory.equals("Bazaar")) {
            int switchY = currentY;
            int switchX = panelX + 12 + (boxWidth / 2 - switchWidth) / 2;
            int switchClickY = switchY + (int)(25 * scaleFactor);  // y + 25 from drawToggleSwitch (gap added, scaled)
            
            if (mouseX >= switchX && mouseX <= switchX + switchWidth && mouseY >= switchClickY && mouseY <= switchClickY + switchHeight) {
                showBazaarPrices = !showBazaarPrices;
                lastShowBazaarPricesToggleTime = System.currentTimeMillis();
                saveConfig();  // Save config when value changes
                return;
            }
            currentY = switchY + getToggleSwitchHeight("Show bazaar prices", "Display bazaar prices on items") + 15;
        }
        
        // Show auction house prices switch click detection
        if (showAuctionHouseSwitch && selectedSubCategory.equals("Auction House")) {
            int switchY = currentY;
            int switchX = panelX + 12 + (boxWidth / 2 - switchWidth) / 2;
            int switchClickY = switchY + (int)(25 * scaleFactor);  // y + 25 from drawToggleSwitch (gap added, scaled)
            
            if (mouseX >= switchX && mouseX <= switchX + switchWidth && mouseY >= switchClickY && mouseY <= switchClickY + switchHeight) {
                showAuctionHousePrices = !showAuctionHousePrices;
                lastShowAuctionHousePricesToggleTime = System.currentTimeMillis();
                saveConfig();  // Save config when value changes
                return;
            }
            currentY = switchY + getToggleSwitchHeight("Show AH prices", "Display auction house prices on items") + 15;
        }
    }
    
    private void handleDevCategoryClicks(int mouseX, int mouseY) {
        // Use same scaling logic as drawInfoPanel
        int borderThickness = getBorderThickness();
        int topBorderThickness = getTopBorderThickness();
        int categoryWidth = getCategoryWidth();
        int infoWidth = getInfoWidth();
        int gap = getGap();
        int totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        int margin = Math.max(MIN_MARGIN, (int)(MIN_MARGIN * getScaleFactor()));
        int maxWidth = field_146294_l - (margin * 2);
        if (totalWidth > maxWidth) {
            float scale = (float)maxWidth / totalWidth;
            categoryWidth = (int)(categoryWidth * scale);
            infoWidth = (int)(infoWidth * scale);
            gap = (int)(gap * scale);
            totalWidth = categoryWidth + gap + infoWidth + (borderThickness * 4);
        }
        int baseX = Math.max(margin, (field_146294_l - totalWidth) / 2);
        int panelX = baseX + categoryWidth + gap + (borderThickness * 2);
        int fullHeight = field_146295_m - getFullHeightOffset();
        int minPanelHeight = scale(40);
        int panelHeight = Math.max(minPanelHeight, (int) (fullHeight * Math.max(0.05f, openProgress))) - borderThickness - topBorderThickness;
        int totalPanelHeight = panelHeight + borderThickness + topBorderThickness;
        int panelY = (field_146295_m - totalPanelHeight) / 2 + topBorderThickness;
        
        int contentPadding = 10;
        int contentTop = panelY + 10;
        int startY = contentTop - (int)infoScrollOffset;  // 10px from top border (matches drawing)
        
        float scaleFactor = getScaleFactor();
        int boxWidth = getBoxWidth(infoWidth) - (int)(6 * scaleFactor);
        int itemSpacing = 45;  // Increased gap between UIs
        
        int currentY = startY;
        
        // Filter UI elements based on search text
        String searchLower = searchText.toLowerCase();
        boolean showCredits = searchText.isEmpty() || "credits".toLowerCase().contains(searchLower) || "files".toLowerCase().contains(searchLower) || "creator".toLowerCase().contains(searchLower) || "developer".toLowerCase().contains(searchLower) || "github".toLowerCase().contains(searchLower) || "discord".toLowerCase().contains(searchLower);
        
        // Credits dropdown click detection
        if (showCredits) {
            int dropdownY = currentY;  // startY is already 10px from top border
            int dropdownX = panelX + 12;
            int dropdownBoxHeight = 25;  // Not scaled (box height)
            
            // Toggle expanded state when clicking the dropdown box
            if (mouseX >= dropdownX && mouseX <= dropdownX + boxWidth && mouseY >= dropdownY && mouseY <= dropdownY + dropdownBoxHeight) {
                creditsExpanded = !creditsExpanded;
                return;
            }
            
            // Handle button clicks when expanded
            if (creditsExpanded) {
                int nestedUIsStartY = dropdownY + dropdownBoxHeight + 10;  // 10px gap below main UI (5px + 5px lower for first option)
                int nestedUIGap = 10;
                int nestedUIWidth = (int)(boxWidth * 0.9f);
                int nestedUIHeight = 50;
                int nestedUIX = dropdownX + (boxWidth - nestedUIWidth) / 2;
                int buttonWidth = (int)(70 * scaleFactor);  // Scaled
                int buttonHeight = (int)(16 * scaleFactor);  // Scaled
                
                // First nested UI GitHub button (below title, centered in left half)
                int nestedUIY1 = nestedUIsStartY;
                int titleY1 = nestedUIY1 + (int)(8 * scaleFactor);  // Title Y position (scaled)
                int buttonY1 = titleY1 + (int)(12 * scaleFactor);  // Button below title (scaled)
                int buttonX1 = nestedUIX + (nestedUIWidth / 2 - buttonWidth) / 2;  // Centered in left half
                
                if (mouseX >= buttonX1 && mouseX <= buttonX1 + buttonWidth && mouseY >= buttonY1 && mouseY <= buttonY1 + buttonHeight) {
                    openURL("https://github.com/WestDevsHypixel");
                    return;
                }
                
                // Second nested UI GitHub button (below title, centered in left half)
                int nestedUIY2 = nestedUIsStartY + nestedUIHeight + nestedUIGap;
                int titleY2 = nestedUIY2 + (int)(8 * scaleFactor);  // Title Y position (scaled)
                int buttonY2 = titleY2 + (int)(12 * scaleFactor);  // Button below title (scaled)
                int buttonX2 = nestedUIX + (nestedUIWidth / 2 - buttonWidth) / 2;  // Centered in left half
                
                if (mouseX >= buttonX2 && mouseX <= buttonX2 + buttonWidth && mouseY >= buttonY2 && mouseY <= buttonY2 + buttonHeight) {
                    openURL("https://github.com/WestDevsHypixel/WestClient");
                    return;
                }
                
                // Third nested UI Discord button (below title, centered in left half)
                int nestedUIY3 = nestedUIsStartY + (nestedUIHeight + nestedUIGap) * 2;
                int titleY3 = nestedUIY3 + (int)(8 * scaleFactor);  // Title Y position (scaled)
                int buttonY3 = titleY3 + (int)(12 * scaleFactor);  // Button below title (scaled)
                int buttonX3 = nestedUIX + (nestedUIWidth / 2 - buttonWidth) / 2;  // Centered in left half
                
                if (mouseX >= buttonX3 && mouseX <= buttonX3 + buttonWidth && mouseY >= buttonY3 && mouseY <= buttonY3 + buttonHeight) {
                    openURL("https://discord.gg/j5wAu66W6F");
                    return;
                }
            }
        }
    }
    
    private void openURL(String url) {
        try {
            java.awt.Desktop.getDesktop().browse(new java.net.URI(url));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}













































