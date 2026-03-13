package com.enhancedjobs.jobs;

import com.enhancedjobs.EnhancedJobsPlugin;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class JobManager {
    private final EnhancedJobsPlugin plugin;

    public JobManager(EnhancedJobsPlugin plugin) {
        this.plugin = plugin;
    }

    /** Returns user-facing perk description lines for a job at an even level. */
    public List<String> getPerksForLevel(JobType job, int level) {
        return switch (job) {
            case MINER -> switch (level) {
                case 2  -> Arrays.asList("Night Vision while below Y=60");
                case 4  -> Arrays.asList("10% chance for double ore drops");
                case 6  -> Arrays.asList("Haste I effect while mining");
                case 8  -> Arrays.asList("20% chance for triple ore drops");
                case 10 -> Arrays.asList("Haste II  |  Night Vision  |  25% triple drops");
                default -> Collections.emptyList();
            };
            case FARMER -> switch (level) {
                case 2  -> Arrays.asList("10% bonus crop drops on harvest");
                case 4  -> Arrays.asList("20% chance for seed bonus on harvest");
                case 6  -> Arrays.asList("20% bonus crop drops on harvest");
                case 8  -> Arrays.asList("Auto-replant harvested crops");
                case 10 -> Arrays.asList("30% bonus drops  |  Auto-replant");
                default -> Collections.emptyList();
            };
            case WOODCUTTER -> switch (level) {
                case 2  -> Arrays.asList("10% bonus log drops");
                case 4  -> Arrays.asList("Leaves drop extra saplings (+30%)");
                case 6  -> Arrays.asList("20% bonus log drops");
                case 8  -> Arrays.asList("Tree Feller: chop one log to fell whole tree");
                case 10 -> Arrays.asList("25% bonus drops  |  Tree Feller enabled");
                default -> Collections.emptyList();
            };
            case HUNTER -> switch (level) {
                case 2  -> Arrays.asList("10% bonus mob drops");
                case 4  -> Arrays.asList("Strength I while fighting mobs");
                case 6  -> Arrays.asList("20% bonus mob drops");
                case 8  -> Arrays.asList("Extra rare drop chance (+Looting bonus)");
                case 10 -> Arrays.asList("Strength II  |  30% bonus drops  |  Rare drops+");
                default -> Collections.emptyList();
            };
            case FISHER -> switch (level) {
                case 2  -> Arrays.asList("10% chance for double fish catch");
                case 4  -> Arrays.asList("Improved treasure chance while fishing");
                case 6  -> Arrays.asList("20% chance for double fish catch");
                case 8  -> Arrays.asList("Luck of the Sea I bonus passively");
                case 10 -> Arrays.asList("Luck of the Sea II  |  30% double catch");
                default -> Collections.emptyList();
            };
        };
    }

    /** Returns a brief name for the perk at a given level (for GUI). */
    public String getPerkName(JobType job, int level) {
        return switch (job) {
            case MINER -> switch (level) {
                case 2  -> "Underground Sight";
                case 4  -> "Double Drop I";
                case 6  -> "Haste I";
                case 8  -> "Double Drop II";
                case 10 -> "Master Miner";
                default -> "Perk Lv" + level;
            };
            case FARMER -> switch (level) {
                case 2  -> "Bountiful Harvest I";
                case 4  -> "Seed Saver";
                case 6  -> "Bountiful Harvest II";
                case 8  -> "Auto-Replant";
                case 10 -> "Master Farmer";
                default -> "Perk Lv" + level;
            };
            case WOODCUTTER -> switch (level) {
                case 2  -> "Extra Lumber I";
                case 4  -> "Sapling Seeker";
                case 6  -> "Extra Lumber II";
                case 8  -> "Tree Feller";
                case 10 -> "Master Woodcutter";
                default -> "Perk Lv" + level;
            };
            case HUNTER -> switch (level) {
                case 2  -> "Extra Loot I";
                case 4  -> "Warrior";
                case 6  -> "Extra Loot II";
                case 8  -> "Rare Hunter";
                case 10 -> "Master Hunter";
                default -> "Perk Lv" + level;
            };
            case FISHER -> switch (level) {
                case 2  -> "Lucky Cast I";
                case 4  -> "Treasure Seeker";
                case 6  -> "Lucky Cast II";
                case 8  -> "Sea's Blessing";
                case 10 -> "Master Fisher";
                default -> "Perk Lv" + level;
            };
        };
    }
}
