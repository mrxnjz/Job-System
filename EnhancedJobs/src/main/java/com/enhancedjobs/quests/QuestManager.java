package com.enhancedjobs.quests;

import com.enhancedjobs.EnhancedJobsPlugin;
import com.enhancedjobs.data.PlayerData;
import com.enhancedjobs.jobs.JobType;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.EntityType;
import org.bukkit.entity.Player;

import java.util.*;

public class QuestManager {
    private final EnhancedJobsPlugin plugin;
    private final Random random = new Random();

    // Template quests per job (not active instances – we clone them on assignment)
    private final Map<JobType, List<QuestTemplate>> templates = new EnumMap<>(JobType.class);

    public QuestManager(EnhancedJobsPlugin plugin) {
        this.plugin = plugin;
        buildTemplates();
    }

    // ── Template Builder ─────────────────────────────────────────────────────

    private void buildTemplates() {
        // MINER
        List<QuestTemplate> miner = new ArrayList<>();
        miner.add(new QuestTemplate("Coal Rush",         "Mine 64 coal ore",              64,  Material.COAL_ORE,            null, QuestType.MINING, false));
        miner.add(new QuestTemplate("Iron Seeker",       "Mine 32 iron ore",              32,  Material.IRON_ORE,            null, QuestType.MINING, false));
        miner.add(new QuestTemplate("Deep Iron Miner",   "Mine 32 deepslate iron ore",    32,  Material.DEEPSLATE_IRON_ORE,  null, QuestType.MINING, false));
        miner.add(new QuestTemplate("Gold Digger",       "Mine 16 gold ore",              16,  Material.GOLD_ORE,            null, QuestType.MINING, false));
        miner.add(new QuestTemplate("Diamond Hunter",    "Mine 6 diamond ore",             6,  Material.DIAMOND_ORE,         null, QuestType.MINING, false));
        miner.add(new QuestTemplate("Deep Diamonds",     "Mine 6 deepslate diamond ore",   6,  Material.DEEPSLATE_DIAMOND_ORE,null,QuestType.MINING, false));
        miner.add(new QuestTemplate("Redstone Rush",     "Mine 32 redstone ore",          32,  Material.REDSTONE_ORE,        null, QuestType.MINING, false));
        miner.add(new QuestTemplate("Lapis Legend",      "Mine 16 lapis ore",             16,  Material.LAPIS_ORE,           null, QuestType.MINING, false));
        miner.add(new QuestTemplate("Stone Breaker",     "Mine 128 stone blocks",        128,  Material.STONE,               null, QuestType.MINING, false));
        miner.add(new QuestTemplate("Cobble Crusher",    "Mine 128 cobblestone",         128,  Material.COBBLESTONE,         null, QuestType.MINING, false));
        miner.add(new QuestTemplate("Emerald Seeker",    "Mine 4 emerald ore",             4,  Material.EMERALD_ORE,         null, QuestType.MINING, false));
        miner.add(new QuestTemplate("Copper Collector",  "Mine 40 copper ore",            40,  Material.COPPER_ORE,          null, QuestType.MINING, false));
        templates.put(JobType.MINER, miner);

        // FARMER
        List<QuestTemplate> farmer = new ArrayList<>();
        farmer.add(new QuestTemplate("Wheat Harvester",   "Harvest 64 wheat",          64, Material.WHEAT,     null, QuestType.FARMING, false));
        farmer.add(new QuestTemplate("Carrot Picker",     "Harvest 48 carrots",        48, Material.CARROTS,   null, QuestType.FARMING, false));
        farmer.add(new QuestTemplate("Potato Farmer",     "Harvest 48 potatoes",       48, Material.POTATOES,  null, QuestType.FARMING, false));
        farmer.add(new QuestTemplate("Beetroot Grower",   "Harvest 32 beetroot",       32, Material.BEETROOTS, null, QuestType.FARMING, false));
        farmer.add(new QuestTemplate("Melon Slicer",      "Harvest 32 melon blocks",   32, Material.MELON,     null, QuestType.FARMING, false));
        farmer.add(new QuestTemplate("Pumpkin Picker",    "Harvest 20 pumpkins",       20, Material.PUMPKIN,   null, QuestType.FARMING, false));
        farmer.add(new QuestTemplate("Sugar Rush",        "Harvest 64 sugar cane",     64, Material.SUGAR_CANE,null, QuestType.FARMING, false));
        templates.put(JobType.FARMER, farmer);

        // WOODCUTTER
        List<QuestTemplate> wood = new ArrayList<>();
        wood.add(new QuestTemplate("Oak Logger",       "Chop 64 oak logs",         64, Material.OAK_LOG,      null, QuestType.WOODCUTTING, false));
        wood.add(new QuestTemplate("Birch Logger",     "Chop 64 birch logs",       64, Material.BIRCH_LOG,    null, QuestType.WOODCUTTING, false));
        wood.add(new QuestTemplate("Spruce Logger",    "Chop 64 spruce logs",      64, Material.SPRUCE_LOG,   null, QuestType.WOODCUTTING, false));
        wood.add(new QuestTemplate("Jungle Logger",    "Chop 32 jungle logs",      32, Material.JUNGLE_LOG,   null, QuestType.WOODCUTTING, false));
        wood.add(new QuestTemplate("Dark Oak Logger",  "Chop 32 dark oak logs",    32, Material.DARK_OAK_LOG, null, QuestType.WOODCUTTING, false));
        wood.add(new QuestTemplate("Acacia Logger",    "Chop 32 acacia logs",      32, Material.ACACIA_LOG,   null, QuestType.WOODCUTTING, false));
        wood.add(new QuestTemplate("Mangrove Logger",  "Chop 32 mangrove logs",    32, Material.MANGROVE_LOG, null, QuestType.WOODCUTTING, false));
        wood.add(new QuestTemplate("Cherry Logger",    "Chop 32 cherry logs",      32, Material.CHERRY_LOG,   null, QuestType.WOODCUTTING, false));
        templates.put(JobType.WOODCUTTER, wood);

        // HUNTER
        List<QuestTemplate> hunter = new ArrayList<>();
        hunter.add(new QuestTemplate("Zombie Slayer",    "Kill 20 zombies",          20, null, EntityType.ZOMBIE,    QuestType.HUNTING, false));
        hunter.add(new QuestTemplate("Bone Collector",   "Kill 20 skeletons",        20, null, EntityType.SKELETON,  QuestType.HUNTING, false));
        hunter.add(new QuestTemplate("Creeper Hunter",   "Kill 15 creepers",         15, null, EntityType.CREEPER,   QuestType.HUNTING, false));
        hunter.add(new QuestTemplate("Spider Killer",    "Kill 25 spiders",          25, null, EntityType.SPIDER,    QuestType.HUNTING, false));
        hunter.add(new QuestTemplate("Enderman Tracker", "Kill 10 endermen",         10, null, EntityType.ENDERMAN,  QuestType.HUNTING, false));
        hunter.add(new QuestTemplate("Witch Hunt",       "Kill 8 witches",            8, null, EntityType.WITCH,     QuestType.HUNTING, false));
        hunter.add(new QuestTemplate("Cave Spider Killer","Kill 20 cave spiders",    20, null, EntityType.CAVE_SPIDER,QuestType.HUNTING, false));
        hunter.add(new QuestTemplate("Drowned Hunter",   "Kill 20 drowned",          20, null, EntityType.DROWNED,   QuestType.HUNTING, false));
        hunter.add(new QuestTemplate("Blaze Buster",     "Kill 10 blazes",           10, null, EntityType.BLAZE,     QuestType.HUNTING, false));
        hunter.add(new QuestTemplate("Rancher",          "Kill 30 cows",             30, null, EntityType.COW,       QuestType.HUNTING, false));
        hunter.add(new QuestTemplate("Pig Farmer",       "Kill 30 pigs",             30, null, EntityType.PIG,       QuestType.HUNTING, false));
        hunter.add(new QuestTemplate("Pillager Patrol",  "Kill 10 pillagers",        10, null, EntityType.PILLAGER,  QuestType.HUNTING, false));
        templates.put(JobType.HUNTER, hunter);

        // FISHER
        List<QuestTemplate> fisher = new ArrayList<>();
        fisher.add(new QuestTemplate("Cod Catcher",         "Catch 20 cod",              20, Material.COD,          null, QuestType.FISHING, false));
        fisher.add(new QuestTemplate("Salmon Fisher",        "Catch 20 salmon",           20, Material.SALMON,       null, QuestType.FISHING, false));
        fisher.add(new QuestTemplate("Pufferfish Hunter",    "Catch 10 puffer fish",      10, Material.PUFFERFISH,   null, QuestType.FISHING, false));
        fisher.add(new QuestTemplate("Tropical Collector",   "Catch 10 tropical fish",    10, Material.TROPICAL_FISH,null, QuestType.FISHING, false));
        fisher.add(new QuestTemplate("Master Angler",        "Catch 30 fish (any kind)",  30, Material.COD,          null, QuestType.FISHING, true));
        templates.put(JobType.FISHER, fisher);
    }

    // ── Assignment ───────────────────────────────────────────────────────────

    /** Tries to assign the daily free quest. Returns false if already used today. */
    public boolean assignFreeQuest(Player player, JobType jobType) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        data.checkAndResetQuests();
        if (!data.canGetFreeQuest()) return false;

        Quest q = generateQuest(jobType, data);
        if (q == null) return false;

        data.getActiveQuests().add(q);
        data.setFreeQuestsUsedToday(1);
        plugin.getDataManager().savePlayerData(player.getUniqueId());
        return true;
    }

    /** Tries to purchase a quest. Returns false if insufficient gold. */
    public boolean purchaseQuest(Player player, JobType jobType) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        data.checkAndResetQuests();

        int cost = data.getNextQuestCost();
        if (data.getGoldBalance() < cost) return false;

        Quest q = generateQuest(jobType, data);
        if (q == null) return false;

        data.setGoldBalance(data.getGoldBalance() - cost);
        data.getActiveQuests().add(q);
        data.setPurchasedQuestsToday(data.getPurchasedQuestsToday() + 1);
        plugin.getDataManager().savePlayerData(player.getUniqueId());
        return true;
    }

    private Quest generateQuest(JobType jobType, PlayerData data) {
        List<QuestTemplate> pool = templates.get(jobType);
        if (pool == null || pool.isEmpty()) return null;

        // Avoid duplicating an already-active quest
        Set<String> activeNames = new HashSet<>();
        for (Quest q : data.getActiveQuests()) {
            if (!q.isCompleted()) activeNames.add(q.getDisplayName());
        }

        List<QuestTemplate> available = new ArrayList<>();
        for (QuestTemplate t : pool) {
            if (!activeNames.contains(t.displayName)) available.add(t);
        }
        if (available.isEmpty()) available = pool;

        QuestTemplate t = available.get(random.nextInt(available.size()));
        return new Quest(jobType, t.questType, t.displayName, t.description,
                         t.targetAmount, t.targetMaterial, t.targetEntity, t.trackAny);
    }

    // ── Progress Tracking ─────────────────────────────────────────────────────

    public void processBlockBreak(Player player, Material broken) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        if (data.getActiveJob() == null) return;

        QuestType questType = switch (data.getActiveJob()) {
            case MINER      -> QuestType.MINING;
            case FARMER     -> QuestType.FARMING;
            case WOODCUTTER -> QuestType.WOODCUTTING;
            default         -> null;
        };
        if (questType == null) return;

        boolean changed = false;
        for (Quest q : data.getActiveQuests()) {
            if (q.isCompleted() || !q.isActive()) continue;
            if (q.getQuestType() != questType) continue;

            boolean matches = q.isTrackAny() ||
                              (q.getTargetMaterial() != null && q.getTargetMaterial() == broken);
            if (matches && q.addProgress(1)) {
                handleQuestComplete(player, data, q);
            }
            changed = true;
        }
        if (changed) plugin.getDataManager().savePlayerData(player.getUniqueId());
    }

    public void processEntityKill(Player player, EntityType entity) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        if (data.getActiveJob() != JobType.HUNTER) return;

        boolean changed = false;
        for (Quest q : data.getActiveQuests()) {
            if (q.isCompleted() || !q.isActive()) continue;
            if (q.getQuestType() != QuestType.HUNTING) continue;

            boolean matches = q.isTrackAny() ||
                              (q.getTargetEntity() != null && q.getTargetEntity() == entity);
            if (matches && q.addProgress(1)) {
                handleQuestComplete(player, data, q);
            }
            changed = true;
        }
        if (changed) plugin.getDataManager().savePlayerData(player.getUniqueId());
    }

    public void processFishCatch(Player player, Material caughtItem) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        if (data.getActiveJob() != JobType.FISHER) return;

        Set<Material> fishTypes = Set.of(Material.COD, Material.SALMON, Material.PUFFERFISH, Material.TROPICAL_FISH);
        if (!fishTypes.contains(caughtItem)) return;

        boolean changed = false;
        for (Quest q : data.getActiveQuests()) {
            if (q.isCompleted() || !q.isActive()) continue;
            if (q.getQuestType() != QuestType.FISHING) continue;

            boolean matches = q.isTrackAny() ||
                              (q.getTargetMaterial() != null && q.getTargetMaterial() == caughtItem);
            if (matches && q.addProgress(1)) {
                handleQuestComplete(player, data, q);
            }
            changed = true;
        }
        if (changed) plugin.getDataManager().savePlayerData(player.getUniqueId());
    }

    private void handleQuestComplete(Player player, PlayerData data, Quest quest) {
        boolean leveledUp = data.addJobXP(quest.getJobType(), quest.getXpReward());
        player.sendMessage(ChatColor.GREEN + "✔ " + ChatColor.WHITE + "Quest Complete: " +
                           ChatColor.YELLOW + quest.getDisplayName() +
                           ChatColor.GREEN + "! +" + quest.getXpReward() + " XP");

        if (leveledUp) {
            int newLevel = data.getJobLevel(quest.getJobType());
            player.sendMessage(ChatColor.GOLD + "⬆ " + quest.getJobType().getColoredName() +
                               ChatColor.GOLD + " levelled up! Now " + ChatColor.WHITE + "Level " + newLevel);

            if (newLevel % 2 == 0) {
                String perkName = plugin.getJobManager().getPerkName(quest.getJobType(), newLevel);
                player.sendMessage(ChatColor.AQUA + "✨ New Perk Unlocked: " + ChatColor.WHITE + perkName);
            }
        }
    }

    // ── Inner template record ─────────────────────────────────────────────────

    private static class QuestTemplate {
        final String      displayName;
        final String      description;
        final int         targetAmount;
        final Material    targetMaterial;
        final EntityType  targetEntity;
        final QuestType   questType;
        final boolean     trackAny;

        QuestTemplate(String name, String desc, int amount, Material mat, EntityType ent, QuestType qt, boolean any) {
            this.displayName    = name;
            this.description    = desc;
            this.targetAmount   = amount;
            this.targetMaterial = mat;
            this.targetEntity   = ent;
            this.questType      = qt;
            this.trackAny       = any;
        }
    }
}
