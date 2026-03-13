package com.enhancedjobs.data;

import com.enhancedjobs.jobs.JobType;
import com.enhancedjobs.quests.Quest;

import java.util.*;

public class PlayerData {
    private final UUID playerUUID;
    private JobType activeJob;
    private final Map<JobType, Integer> jobLevels = new EnumMap<>(JobType.class);
    private final Map<JobType, Integer> jobXP     = new EnumMap<>(JobType.class);
    private final List<Quest> activeQuests         = new ArrayList<>();
    private int freeQuestsUsedToday  = 0;
    private int purchasedQuestsToday = 0;
    private long lastQuestReset;
    private final Set<String> disabledPerks        = new HashSet<>();
    private int goldBalance = 0;

    public PlayerData(UUID playerUUID) {
        this.playerUUID    = playerUUID;
        this.lastQuestReset = System.currentTimeMillis();
        for (JobType type : JobType.values()) {
            jobLevels.put(type, 0);
            jobXP.put(type, 0);
        }
    }

    // ── Quest Reset Logic ─────────────────────────────────────────────────────

    public void checkAndResetQuests() {
        long now     = System.currentTimeMillis();
        long elapsed = now - lastQuestReset;
        if (elapsed >= 24L * 60 * 60 * 1000) {
            freeQuestsUsedToday  = 0;
            purchasedQuestsToday = 0;
            lastQuestReset       = now;
            activeQuests.removeIf(Quest::isCompleted);
        }
    }

    public boolean canGetFreeQuest() {
        checkAndResetQuests();
        return freeQuestsUsedToday < 1;
    }

    /** Cost for the next purchased quest: 30 → 60 → 120 → 240 … */
    public int getNextQuestCost() {
        return (int) (30 * Math.pow(2, purchasedQuestsToday));
    }

    public String getTimeUntilReset() {
        long remaining = 24L * 60 * 60 * 1000 - (System.currentTimeMillis() - lastQuestReset);
        if (remaining <= 0) return "Now!";
        long hours   = remaining / (60 * 60 * 1000);
        long minutes = (remaining % (60 * 60 * 1000)) / (60 * 1000);
        return hours + "h " + minutes + "m";
    }

    // ── XP / Level ───────────────────────────────────────────────────────────

    /** Returns true if the player levelled up. */
    public boolean addJobXP(JobType type, int xp) {
        int level = getJobLevel(type);
        if (level >= 10) return false;

        int newXP    = getJobXP(type) + xp;
        int xpNeeded = getXPForLevel(level + 1);

        if (newXP >= xpNeeded) {
            jobXP.put(type, newXP - xpNeeded);
            jobLevels.put(type, level + 1);
            return true;
        }
        jobXP.put(type, newXP);
        return false;
    }

    /** XP needed to advance TO the given level (1-indexed). */
    public static int getXPForLevel(int level) {
        return level * 200;          // 200, 400, 600 … 2000
    }

    public int getJobLevel(JobType type) { return jobLevels.getOrDefault(type, 0); }
    public int getJobXP(JobType type)    { return jobXP.getOrDefault(type, 0);    }

    public List<Quest> getQuestsForJob(JobType type) {
        List<Quest> result = new ArrayList<>();
        for (Quest q : activeQuests) {
            if (q.getJobType() == type) result.add(q);
        }
        return result;
    }

    // ── Perk Helpers ─────────────────────────────────────────────────────────

    public boolean isPerkEnabled(JobType job, int level) {
        return !disabledPerks.contains(job.name() + "_" + level);
    }

    public void togglePerk(JobType job, int level) {
        String key = job.name() + "_" + level;
        if (disabledPerks.contains(key)) disabledPerks.remove(key);
        else disabledPerks.add(key);
    }

    // ── Getters / Setters ─────────────────────────────────────────────────────

    public UUID getPlayerUUID()                        { return playerUUID; }
    public JobType getActiveJob()                      { return activeJob; }
    public void setActiveJob(JobType job)              { this.activeJob = job; }
    public Map<JobType, Integer> getJobLevels()        { return jobLevels; }
    public Map<JobType, Integer> getJobXpMap()         { return jobXP; }
    public List<Quest> getActiveQuests()               { return activeQuests; }
    public int getFreeQuestsUsedToday()                { return freeQuestsUsedToday; }
    public void setFreeQuestsUsedToday(int v)          { this.freeQuestsUsedToday = v; }
    public int getPurchasedQuestsToday()               { return purchasedQuestsToday; }
    public void setPurchasedQuestsToday(int v)         { this.purchasedQuestsToday = v; }
    public long getLastQuestReset()                    { return lastQuestReset; }
    public void setLastQuestReset(long v)              { this.lastQuestReset = v; }
    public Set<String> getDisabledPerks()              { return disabledPerks; }
    public int getGoldBalance()                        { return goldBalance; }
    public void setGoldBalance(int v)                  { this.goldBalance = Math.max(0, v); }
    public void addGold(int amount)                    { this.goldBalance += amount; }
}
