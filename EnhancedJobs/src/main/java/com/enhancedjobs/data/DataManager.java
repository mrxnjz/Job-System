package com.enhancedjobs.data;

import com.enhancedjobs.EnhancedJobsPlugin;
import com.enhancedjobs.jobs.JobType;
import com.enhancedjobs.quests.Quest;
import com.enhancedjobs.quests.QuestType;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.EntityType;
import org.bukkit.Material;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.logging.Level;

public class DataManager {
    private final EnhancedJobsPlugin plugin;
    private final Map<UUID, PlayerData> cache = new HashMap<>();
    private final File dataFolder;

    public DataManager(EnhancedJobsPlugin plugin) {
        this.plugin     = plugin;
        this.dataFolder = new File(plugin.getDataFolder(), "playerdata");
        if (!dataFolder.exists()) dataFolder.mkdirs();
    }

    public PlayerData getPlayerData(UUID uuid) {
        return cache.computeIfAbsent(uuid, this::load);
    }

    private PlayerData load(UUID uuid) {
        File file = new File(dataFolder, uuid + ".yml");
        if (!file.exists()) return new PlayerData(uuid);

        FileConfiguration cfg = YamlConfiguration.loadConfiguration(file);
        PlayerData data = new PlayerData(uuid);

        // Active job
        String jobStr = cfg.getString("activeJob");
        if (jobStr != null) {
            try { data.setActiveJob(JobType.valueOf(jobStr)); } catch (Exception ignored) {}
        }

        // Job levels & XP
        for (JobType type : JobType.values()) {
            String key = "jobs." + type.name();
            data.getJobLevels().put(type, cfg.getInt(key + ".level", 0));
            data.getJobXpMap().put(type, cfg.getInt(key + ".xp", 0));
        }

        // Quest counters
        data.setFreeQuestsUsedToday(cfg.getInt("quests.freeUsed", 0));
        data.setPurchasedQuestsToday(cfg.getInt("quests.purchased", 0));
        data.setLastQuestReset(cfg.getLong("quests.lastReset", System.currentTimeMillis()));

        // Gold
        data.setGoldBalance(cfg.getInt("gold", 0));

        // Disabled perks
        data.getDisabledPerks().addAll(cfg.getStringList("disabledPerks"));

        // Active quests
        ConfigurationSection questSec = cfg.getConfigurationSection("activeQuests");
        if (questSec != null) {
            for (String key : questSec.getKeys(false)) {
                try {
                    String p = "activeQuests." + key + ".";
                    JobType  jt  = JobType.valueOf(cfg.getString(p + "jobType", "MINER"));
                    QuestType qt = QuestType.valueOf(cfg.getString(p + "questType", "MINING"));
                    String name  = cfg.getString(p + "displayName", "Quest");
                    String desc  = cfg.getString(p + "description", "");
                    int    target    = cfg.getInt(p + "targetAmount", 1);
                    int    current   = cfg.getInt(p + "currentAmount", 0);
                    boolean done     = cfg.getBoolean(p + "completed", false);
                    boolean active   = cfg.getBoolean(p + "active", true);
                    boolean trackAny = cfg.getBoolean(p + "trackAny", false);

                    Material mat = null;
                    String matStr = cfg.getString(p + "targetMaterial");
                    if (matStr != null && !matStr.equals("NONE")) {
                        try { mat = Material.valueOf(matStr); } catch (Exception ignored) {}
                    }

                    EntityType ent = null;
                    String entStr = cfg.getString(p + "targetEntity");
                    if (entStr != null && !entStr.equals("NONE")) {
                        try { ent = EntityType.valueOf(entStr); } catch (Exception ignored) {}
                    }

                    Quest quest = new Quest(key, jt, qt, name, desc, target, current, done, active, mat, ent, trackAny);
                    data.getActiveQuests().add(quest);
                } catch (Exception e) {
                    plugin.getLogger().log(Level.WARNING, "Could not load quest: " + key, e);
                }
            }
        }
        return data;
    }

    public void savePlayerData(UUID uuid) {
        PlayerData data = cache.get(uuid);
        if (data == null) return;

        FileConfiguration cfg = new YamlConfiguration();

        if (data.getActiveJob() != null) cfg.set("activeJob", data.getActiveJob().name());

        for (JobType type : JobType.values()) {
            cfg.set("jobs." + type.name() + ".level", data.getJobLevel(type));
            cfg.set("jobs." + type.name() + ".xp", data.getJobXP(type));
        }

        cfg.set("quests.freeUsed", data.getFreeQuestsUsedToday());
        cfg.set("quests.purchased", data.getPurchasedQuestsToday());
        cfg.set("quests.lastReset", data.getLastQuestReset());
        cfg.set("gold", data.getGoldBalance());
        cfg.set("disabledPerks", new ArrayList<>(data.getDisabledPerks()));

        int i = 0;
        for (Quest q : data.getActiveQuests()) {
            String p = "activeQuests.q" + i + ".";
            cfg.set(p + "jobType",       q.getJobType().name());
            cfg.set(p + "questType",     q.getQuestType().name());
            cfg.set(p + "displayName",   q.getDisplayName());
            cfg.set(p + "description",   q.getDescription());
            cfg.set(p + "targetAmount",  q.getTargetAmount());
            cfg.set(p + "currentAmount", q.getCurrentAmount());
            cfg.set(p + "completed",     q.isCompleted());
            cfg.set(p + "active",        q.isActive());
            cfg.set(p + "trackAny",      q.isTrackAny());
            cfg.set(p + "targetMaterial", q.getTargetMaterial() != null ? q.getTargetMaterial().name() : "NONE");
            cfg.set(p + "targetEntity",   q.getTargetEntity()   != null ? q.getTargetEntity().name()   : "NONE");
            i++;
        }

        try {
            cfg.save(new File(dataFolder, uuid + ".yml"));
        } catch (IOException e) {
            plugin.getLogger().log(Level.SEVERE, "Failed to save data for " + uuid, e);
        }
    }

    public void saveAll() {
        cache.keySet().forEach(this::savePlayerData);
    }

    public void unload(UUID uuid) {
        savePlayerData(uuid);
        cache.remove(uuid);
    }
}
