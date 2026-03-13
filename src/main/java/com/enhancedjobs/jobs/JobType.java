package com.enhancedjobs.jobs;

import org.bukkit.ChatColor;
import org.bukkit.Material;

public enum JobType {
    MINER(
        "Miner",
        ChatColor.GRAY,
        Material.IRON_PICKAXE,
        "Mine ores and stone deep underground",
        ChatColor.DARK_GRAY + "⛏"
    ),
    FARMER(
        "Farmer",
        ChatColor.GREEN,
        Material.WHEAT,
        "Harvest crops and tend the land",
        ChatColor.GREEN + "🌾"
    ),
    WOODCUTTER(
        "Woodcutter",
        ChatColor.DARK_GREEN,
        Material.IRON_AXE,
        "Chop trees and gather wood",
        ChatColor.DARK_GREEN + "🪓"
    ),
    HUNTER(
        "Hunter",
        ChatColor.RED,
        Material.BOW,
        "Hunt mobs and gather their drops",
        ChatColor.RED + "🏹"
    ),
    FISHER(
        "Fisher",
        ChatColor.AQUA,
        Material.FISHING_ROD,
        "Cast your line and catch fish",
        ChatColor.AQUA + "🎣"
    );

    private final String displayName;
    private final ChatColor color;
    private final Material icon;
    private final String description;
    private final String emoji;

    JobType(String displayName, ChatColor color, Material icon, String description, String emoji) {
        this.displayName = displayName;
        this.color = color;
        this.icon = icon;
        this.description = description;
        this.emoji = emoji;
    }

    public String getDisplayName() { return displayName; }
    public ChatColor getColor() { return color; }
    public Material getIcon() { return icon; }
    public String getDescription() { return description; }
    public String getEmoji() { return emoji; }
    public String getColoredName() { return color + displayName; }
    public String getFullName() { return color + "" + ChatColor.BOLD + displayName; }
}
