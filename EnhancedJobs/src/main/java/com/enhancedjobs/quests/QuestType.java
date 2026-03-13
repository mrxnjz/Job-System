package com.enhancedjobs.quests;

import com.enhancedjobs.jobs.JobType;
import org.bukkit.Material;

public enum QuestType {
    MINING("Mining", Material.IRON_PICKAXE, JobType.MINER),
    FARMING("Farming", Material.WHEAT, JobType.FARMER),
    WOODCUTTING("Woodcutting", Material.OAK_LOG, JobType.WOODCUTTER),
    HUNTING("Hunting", Material.BONE, JobType.HUNTER),
    FISHING("Fishing", Material.COD, JobType.FISHER);

    private final String displayName;
    private final Material icon;
    private final JobType associatedJob;

    QuestType(String displayName, Material icon, JobType associatedJob) {
        this.displayName = displayName;
        this.icon = icon;
        this.associatedJob = associatedJob;
    }

    public String getDisplayName() { return displayName; }
    public Material getIcon() { return icon; }
    public JobType getAssociatedJob() { return associatedJob; }
}
