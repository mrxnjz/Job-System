package com.enhancedjobs.perks;

import com.enhancedjobs.EnhancedJobsPlugin;
import com.enhancedjobs.data.PlayerData;
import com.enhancedjobs.jobs.JobType;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class PerkManager {
    private final EnhancedJobsPlugin plugin;
    private final Random random = new Random();

    // Log materials for tree-feller
    private static final Set<Material> LOG_TYPES = Set.of(
        Material.OAK_LOG, Material.BIRCH_LOG, Material.SPRUCE_LOG, Material.JUNGLE_LOG,
        Material.DARK_OAK_LOG, Material.ACACIA_LOG, Material.MANGROVE_LOG, Material.CHERRY_LOG,
        Material.OAK_WOOD, Material.BIRCH_WOOD, Material.SPRUCE_WOOD, Material.JUNGLE_WOOD,
        Material.DARK_OAK_WOOD, Material.ACACIA_WOOD, Material.MANGROVE_WOOD, Material.CHERRY_WOOD
    );

    // Ore materials for miner drop bonuses
    private static final Set<Material> ORE_TYPES = Set.of(
        Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE,
        Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE,
        Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE,
        Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
        Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE,
        Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE,
        Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE,
        Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE
    );

    public PerkManager(EnhancedJobsPlugin plugin) {
        this.plugin = plugin;
        startEffectScheduler();
    }

    /** Runs every 40 ticks (2 seconds) to apply passive potion effects. */
    private void startEffectScheduler() {
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : plugin.getServer().getOnlinePlayers()) {
                    applyPassiveEffects(player);
                }
            }
        }.runTaskTimer(plugin, 40L, 40L);
    }

    private void applyPassiveEffects(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        JobType job = data.getActiveJob();
        if (job == null) return;

        int level = data.getJobLevel(job);

        switch (job) {
            case MINER  -> applyMinerEffects(player, data, level);
            case HUNTER -> applyHunterEffects(player, data, level);
            case FISHER -> applyFisherEffects(player, data, level);
            default -> {}
        }
    }

    private void applyMinerEffects(Player player, PlayerData data, int level) {
        boolean underground = player.getLocation().getY() < 60;

        // Level 2: Night Vision underground
        if (level >= 2 && data.isPerkEnabled(JobType.MINER, 2)) {
            if (underground) {
                addEffect(player, PotionEffectType.NIGHT_VISION, 60);
            }
        }
        // Level 6: Haste I
        if (level >= 6 && data.isPerkEnabled(JobType.MINER, 6)) {
            if (level >= 10 && data.isPerkEnabled(JobType.MINER, 10)) {
                addEffect(player, PotionEffectType.FAST_DIGGING, 1);   // Haste II
            } else {
                addEffect(player, PotionEffectType.FAST_DIGGING, 0);   // Haste I
            }
        }
        // Level 10: Night Vision always + Haste II
        if (level >= 10 && data.isPerkEnabled(JobType.MINER, 10)) {
            addEffect(player, PotionEffectType.NIGHT_VISION, 60);
        }
    }

    private void applyHunterEffects(Player player, PlayerData data, int level) {
        // Level 4: Strength I
        if (level >= 4 && data.isPerkEnabled(JobType.HUNTER, 4)) {
            if (level >= 10 && data.isPerkEnabled(JobType.HUNTER, 10)) {
                addEffect(player, PotionEffectType.INCREASE_DAMAGE, 1); // Strength II
            } else {
                addEffect(player, PotionEffectType.INCREASE_DAMAGE, 0); // Strength I
            }
        }
    }

    private void applyFisherEffects(Player player, PlayerData data, int level) {
        // Level 8: Luck of the Sea I (simulated via Luck)
        if (level >= 8 && data.isPerkEnabled(JobType.FISHER, 8)) {
            if (level >= 10 && data.isPerkEnabled(JobType.FISHER, 10)) {
                addEffect(player, PotionEffectType.LUCK, 1); // Luck II
            } else {
                addEffect(player, PotionEffectType.LUCK, 0); // Luck I
            }
        }
    }

    private void addEffect(Player player, PotionEffectType type, int amplifier) {
        player.addPotionEffect(new PotionEffect(type, 100, amplifier, true, false, false));
    }

    // ── Block Break Perks ─────────────────────────────────────────────────────

    /** Called from QuestProgressListener after a block break. Returns extra drops to add. */
    public List<ItemStack> onBlockBreak(Player player, Block block) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        JobType job = data.getActiveJob();
        List<ItemStack> extras = new ArrayList<>();
        if (job == null) return extras;

        int level = data.getJobLevel(job);
        Material mat = block.getType();

        switch (job) {
            case MINER      -> handleMinerDrop(data, level, mat, block, extras);
            case FARMER     -> handleFarmerDrop(data, level, mat, block, player, extras);
            case WOODCUTTER -> handleWoodcutterDrop(data, level, mat, block, extras);
            default -> {}
        }
        return extras;
    }

    private void handleMinerDrop(PlayerData data, int level, Material mat, Block block, List<ItemStack> extras) {
        if (!ORE_TYPES.contains(mat)) return;
        Collection<ItemStack> naturalDrops = block.getDrops();

        // Level 4: 10% double
        if (level >= 4 && data.isPerkEnabled(JobType.MINER, 4)) {
            double chance = (level >= 8 && data.isPerkEnabled(JobType.MINER, 8)) ? 0.20 : 0.10;
            if (random.nextDouble() < chance) {
                for (ItemStack drop : naturalDrops) extras.add(drop.clone());
            }
        }
        // Level 8: additional 20% triple (on top of the double)
        if (level >= 8 && data.isPerkEnabled(JobType.MINER, 8)) {
            if (random.nextDouble() < 0.05) { // extra 5% on top = roughly triple total
                for (ItemStack drop : naturalDrops) extras.add(drop.clone());
            }
        }
    }

    private void handleFarmerDrop(PlayerData data, int level, Material mat, Block block, Player player, List<ItemStack> extras) {
        // Only for mature crops
        if (!(block.getBlockData() instanceof Ageable ageable)) return;
        if (ageable.getAge() < ageable.getMaximumAge()) return;

        Collection<ItemStack> drops = block.getDrops();
        double chance = 0.0;
        if (level >= 6 && data.isPerkEnabled(JobType.FARMER, 6)) chance = 0.20;
        else if (level >= 2 && data.isPerkEnabled(JobType.FARMER, 2)) chance = 0.10;

        if (chance > 0 && random.nextDouble() < chance) {
            for (ItemStack drop : drops) extras.add(drop.clone());
        }

        // Level 8: Auto-replant
        if (level >= 8 && data.isPerkEnabled(JobType.FARMER, 8)) {
            final Material cropMat = mat;
            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                if (block.getType() == Material.AIR) {
                    block.setType(cropMat);
                    if (block.getBlockData() instanceof Ageable a) {
                        a.setAge(0);
                        block.setBlockData(a);
                    }
                }
            }, 1L);
        }
    }

    private void handleWoodcutterDrop(PlayerData data, int level, Material mat, Block block, List<ItemStack> extras) {
        if (!LOG_TYPES.contains(mat)) return;

        // Level 2/6: bonus log drops
        double chance = 0.0;
        if (level >= 6 && data.isPerkEnabled(JobType.WOODCUTTER, 6)) chance = 0.20;
        else if (level >= 2 && data.isPerkEnabled(JobType.WOODCUTTER, 2)) chance = 0.10;

        if (chance > 0 && random.nextDouble() < chance) {
            extras.add(new ItemStack(mat, 1));
        }

        // Level 8: Tree Feller
        if (level >= 8 && data.isPerkEnabled(JobType.WOODCUTTER, 8)) {
            fellTree(block, mat, extras);
        }
    }

    private void fellTree(Block origin, Material logType, List<ItemStack> extras) {
        Set<Block> visited = new HashSet<>();
        Queue<Block> queue = new LinkedList<>();
        queue.add(origin);
        int maxLogs = 64;

        while (!queue.isEmpty() && visited.size() < maxLogs) {
            Block current = queue.poll();
            if (visited.contains(current)) continue;
            visited.add(current);

            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = 0; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) continue;
                        Block neighbor = current.getRelative(dx, dy, dz);
                        if (!visited.contains(neighbor) && neighbor.getType() == logType) {
                            queue.add(neighbor);
                        }
                    }
                }
            }
        }
        // Remove origin (already handled by break event)
        visited.remove(origin);
        for (Block b : visited) {
            extras.add(new ItemStack(logType, 1));
            b.setType(Material.AIR);
        }
    }

    /** Called after an entity kill for hunter drop bonuses. Returns extra drops. */
    public List<ItemStack> onEntityKill(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        List<ItemStack> extras = new ArrayList<>();
        if (data.getActiveJob() != JobType.HUNTER) return extras;

        int level = data.getJobLevel(JobType.HUNTER);
        double chance = 0.0;
        if (level >= 6 && data.isPerkEnabled(JobType.HUNTER, 6)) chance = 0.20;
        else if (level >= 2 && data.isPerkEnabled(JobType.HUNTER, 2)) chance = 0.10;
        // (We just give a bonus bone/arrow as a simple extra drop representation)
        if (chance > 0 && random.nextDouble() < chance) {
            extras.add(new ItemStack(Material.BONE, 1));
        }
        return extras;
    }

    /** Called after catching a fish for fisher bonuses. Returns extra drops. */
    public List<ItemStack> onFishCatch(Player player, Material caughtMat) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        List<ItemStack> extras = new ArrayList<>();
        if (data.getActiveJob() != JobType.FISHER) return extras;

        int level = data.getJobLevel(JobType.FISHER);
        double chance = 0.0;
        if (level >= 6 && data.isPerkEnabled(JobType.FISHER, 6)) chance = 0.20;
        else if (level >= 2 && data.isPerkEnabled(JobType.FISHER, 2)) chance = 0.10;

        if (chance > 0 && random.nextDouble() < chance) {
            extras.add(new ItemStack(caughtMat, 1));
        }
        return extras;
    }
}
