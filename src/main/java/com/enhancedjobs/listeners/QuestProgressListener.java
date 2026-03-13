package com.enhancedjobs.listeners;

import com.enhancedjobs.EnhancedJobsPlugin;
import com.enhancedjobs.data.PlayerData;
import com.enhancedjobs.jobs.JobType;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.player.PlayerFishEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.ItemStack;

import java.util.List;
import java.util.Set;

public class QuestProgressListener implements Listener {
    private final EnhancedJobsPlugin plugin;

    // Ore types tracked for MINER quests
    private static final Set<Material> ORES = Set.of(
        Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE,
        Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE,
        Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE,
        Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE,
        Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE,
        Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE,
        Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE,
        Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE,
        Material.STONE, Material.COBBLESTONE, Material.DEEPSLATE, Material.COBBLED_DEEPSLATE
    );

    // Log types tracked for WOODCUTTER quests
    private static final Set<Material> LOGS = Set.of(
        Material.OAK_LOG, Material.BIRCH_LOG, Material.SPRUCE_LOG, Material.JUNGLE_LOG,
        Material.DARK_OAK_LOG, Material.ACACIA_LOG, Material.MANGROVE_LOG, Material.CHERRY_LOG,
        Material.OAK_WOOD, Material.BIRCH_WOOD, Material.SPRUCE_WOOD, Material.JUNGLE_WOOD,
        Material.DARK_OAK_WOOD, Material.ACACIA_WOOD, Material.MANGROVE_WOOD, Material.CHERRY_WOOD
    );

    // Crop types tracked for FARMER quests
    private static final Set<Material> CROPS = Set.of(
        Material.WHEAT, Material.CARROTS, Material.POTATOES, Material.BEETROOTS,
        Material.MELON, Material.PUMPKIN, Material.SUGAR_CANE
    );

    // Fish items
    private static final Set<Material> FISH_ITEMS = Set.of(
        Material.COD, Material.SALMON, Material.PUFFERFISH, Material.TROPICAL_FISH
    );

    public QuestProgressListener(EnhancedJobsPlugin plugin) {
        this.plugin = plugin;
    }

    // ── Block Break ───────────────────────────────────────────────────────────

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player  player = event.getPlayer();
        Block   block  = event.getBlock();
        Material mat   = block.getType();

        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        if (data.getActiveJob() == null) return;

        boolean relevant = switch (data.getActiveJob()) {
            case MINER      -> ORES.contains(mat);
            case FARMER     -> isMatureCrop(block);
            case WOODCUTTER -> LOGS.contains(mat);
            default         -> false;
        };
        if (!relevant) return;

        // Quest progress
        plugin.getQuestManager().processBlockBreak(player, mat);

        // Perk bonus drops
        List<ItemStack> extras = plugin.getPerkManager().onBlockBreak(player, block);
        for (ItemStack extra : extras) {
            block.getWorld().dropItemNaturally(block.getLocation(), extra);
        }
    }

    private boolean isMatureCrop(Block block) {
        Material mat = block.getType();
        if (!CROPS.contains(mat)) return false;
        if (mat == Material.MELON || mat == Material.PUMPKIN || mat == Material.SUGAR_CANE) return true;
        if (block.getBlockData() instanceof Ageable ageable) {
            return ageable.getAge() >= ageable.getMaximumAge();
        }
        return false;
    }

    // ── Entity Death ──────────────────────────────────────────────────────────

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onEntityDeath(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) return;

        PlayerData data = plugin.getDataManager().getPlayerData(killer.getUniqueId());
        if (data.getActiveJob() != JobType.HUNTER) return;

        // Quest progress
        plugin.getQuestManager().processEntityKill(killer, event.getEntityType());

        // Perk bonus drops
        List<ItemStack> extras = plugin.getPerkManager().onEntityKill(killer);
        for (ItemStack extra : extras) {
            event.getDrops().add(extra);
        }
    }

    // ── Fishing ───────────────────────────────────────────────────────────────

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onFish(PlayerFishEvent event) {
        if (event.getState() != PlayerFishEvent.State.CAUGHT_FISH) return;
        if (!(event.getCaught() instanceof Item caughtEntity)) return;

        Player   player    = event.getPlayer();
        Material caughtMat = caughtEntity.getItemStack().getType();
        if (!FISH_ITEMS.contains(caughtMat)) return;

        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        if (data.getActiveJob() != JobType.FISHER) return;

        // Quest progress
        plugin.getQuestManager().processFishCatch(player, caughtMat);

        // Perk bonus drops
        List<ItemStack> extras = plugin.getPerkManager().onFishCatch(player, caughtMat);
        for (ItemStack extra : extras) {
            player.getWorld().dropItemNaturally(player.getLocation(), extra);
        }
    }

    // ── Player join/quit: save data on quit, pre-load on join ────────────────

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        // Pre-load into cache
        plugin.getDataManager().getPlayerData(event.getPlayer().getUniqueId());
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        plugin.getDataManager().savePlayerData(event.getPlayer().getUniqueId());
    }
}
