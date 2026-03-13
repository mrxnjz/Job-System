package com.enhancedjobs.quests;

import com.enhancedjobs.jobs.JobType;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;

import java.util.UUID;

public class Quest {
    private final String id;
    private final JobType jobType;
    private final QuestType questType;
    private final String displayName;
    private final String description;
    private final int targetAmount;
    private int currentAmount;
    private final int xpReward;
    private boolean completed;
    private boolean active;
    private final Material targetMaterial;   // null for entity-based quests
    private final EntityType targetEntity;   // null for block-based quests
    private final boolean trackAny;          // true = match any material/entity of that type

    public Quest(JobType jobType, QuestType questType, String displayName, String description,
                 int targetAmount, Material targetMaterial, EntityType targetEntity, boolean trackAny) {
        this.id = UUID.randomUUID().toString();
        this.jobType = jobType;
        this.questType = questType;
        this.displayName = displayName;
        this.description = description;
        this.targetAmount = targetAmount;
        this.currentAmount = 0;
        this.xpReward = 200;
        this.completed = false;
        this.active = true;
        this.targetMaterial = targetMaterial;
        this.targetEntity = targetEntity;
        this.trackAny = trackAny;
    }

    // Constructor for loading from storage (with full state)
    public Quest(String id, JobType jobType, QuestType questType, String displayName, String description,
                 int targetAmount, int currentAmount, boolean completed, boolean active,
                 Material targetMaterial, EntityType targetEntity, boolean trackAny) {
        this.id = id;
        this.jobType = jobType;
        this.questType = questType;
        this.displayName = displayName;
        this.description = description;
        this.targetAmount = targetAmount;
        this.currentAmount = currentAmount;
        this.xpReward = 200;
        this.completed = completed;
        this.active = active;
        this.targetMaterial = targetMaterial;
        this.targetEntity = targetEntity;
        this.trackAny = trackAny;
    }

    public boolean addProgress(int amount) {
        if (completed || !active) return false;
        currentAmount = Math.min(currentAmount + amount, targetAmount);
        if (currentAmount >= targetAmount) {
            completed = true;
            return true;
        }
        return false;
    }

    public double getProgressPercent() {
        return (double) currentAmount / targetAmount * 100.0;
    }

    public String getId() { return id; }
    public JobType getJobType() { return jobType; }
    public QuestType getQuestType() { return questType; }
    public String getDisplayName() { return displayName; }
    public String getDescription() { return description; }
    public int getTargetAmount() { return targetAmount; }
    public int getCurrentAmount() { return currentAmount; }
    public void setCurrentAmount(int currentAmount) { this.currentAmount = currentAmount; }
    public int getXpReward() { return xpReward; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public Material getTargetMaterial() { return targetMaterial; }
    public EntityType getTargetEntity() { return targetEntity; }
    public boolean isTrackAny() { return trackAny; }
}
