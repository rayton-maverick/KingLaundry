package com.example.kinglaundry.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

/**
 * Configuration model for app-wide settings and personalization.
 * Persisted in Room database to remember user preferences.
 */
@Entity(tableName = "app_config")
public class AppConfig {
    @PrimaryKey
    public int id = 1; // Single row configuration
    
    /** Background color for the order cards in the main list */
    public int cardBackgroundColor = 0xFFFFFFFF;
    
    /** Color for the text inside order cards */
    public int cardTextColor = 0xFF000000;
    
    /** Active theme: "LIGHT" or "DARK" */
    public String appTheme = "LIGHT";
    
    /** Scale factor for text size (e.g., 0.8 for small, 1.2 for large) */
    public float fontSizeMultiplier = 1.0f;
    
    /** Toggle to show/hide the estimated completion date on cards */
    public boolean showEstimatedDate = true;
    
    /** Color for the toolbar, floating action buttons, and primary actions */
    public int primaryBrandColor = 0xFF2196F3;
}
