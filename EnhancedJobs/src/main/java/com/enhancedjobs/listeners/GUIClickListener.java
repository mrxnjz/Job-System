package com.enhancedjobs.listeners;

import com.enhancedjobs.EnhancedJobsPlugin;
import com.enhancedjobs.data.PlayerData;
import com.enhancedjobs.gui.GUIManager;
import com.enhancedjobs.jobs.JobType;
import com.enhancedjobs.quests.Quest;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryCloseEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class GUIClickListener implements Listener {
    private final EnhancedJobsPlugin plugin;

    // Job select GUI – slot -> JobType mapping
    private static final int[] JOB_SELECT_SLOTS = {20, 22, 24, 29, 33};
    // Quest GUI perk slots -> perk levels
    private static final int[] PERK_SLOTS  = {16, 25, 34, 43, 52};
    private static final int[] PERK_LEVELS = {2, 4, 6, 8, 10};
    // Quest slots in quest GUI
    private static final int[] QUEST_SLOTS = {10, 19, 28, 37};

    public GUIClickListener(EnhancedJobsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        String title = event.getView().getTitle();

        if (title.equals(GUIManager.TITLE_JOB_SELECT)) {
            event.setCancelled(true);
            handleJobSelect(player, event.getRawSlot());
        } else if (title.equals(GUIManager.TITLE_QUEST_GUI)) {
            event.setCancelled(true);
            handleQuestGUI(player, event.getRawSlot());
        }
    }

    @EventHandler
    public void onInventoryClose(InventoryCloseEvent event) {
        if (event.getPlayer() instanceof Player player) {
            String title = event.getView().getTitle();
            if (title.equals(GUIManager.TITLE_QUEST_GUI)) {
                plugin.getGUIManager().clearViewingJob(player.getUniqueId());
            }
        }
    }

    // ── Job Select GUI ────────────────────────────────────────────────────────

    private void handleJobSelect(Player player, int slot) {
        JobType[] jobs = JobType.values();
        for (int i = 0; i < JOB_SELECT_SLOTS.length; i++) {
            if (slot == JOB_SELECT_SLOTS[i] && i < jobs.length) {
                JobType chosen = jobs[i];
                // Set as active job and open quest GUI for it
                PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
                data.setActiveJob(chosen);
                plugin.getDataManager().savePlayerData(player.getUniqueId());
                plugin.getGUIManager().openQuestGUI(player, chosen);
                return;
            }
        }
    }

    // ── Quest GUI ─────────────────────────────────────────────────────────────

    private void handleQuestGUI(Player player, int slot) {
        UUID uuid = player.getUniqueId();
        JobType viewJob = plugin.getGUIManager().getViewingJob(uuid);
        if (viewJob == null) return;

        PlayerData data = plugin.getDataManager().getPlayerData(uuid);

        switch (slot) {
            // Back button
            case 0 -> plugin.getGUIManager().openJobSelectGUI(player);

            // Get/Purchase quest
            case 46 -> handleGetQuest(player, data, viewJob);

            // Set as active job
            case 50 -> {
                if (data.getActiveJob() != viewJob) {
                    data.setActiveJob(viewJob);
                    plugin.getDataManager().savePlayerData(uuid);
                    player.sendMessage(ChatColor.GREEN + "✔ Active job set to " + viewJob.getColoredName() + ChatColor.GREEN + "!");
                }
                plugin.getGUIManager().openQuestGUI(player, viewJob);
            }

            default -> {
                // Perk toggle?
                for (int pi = 0; pi < PERK_SLOTS.length; pi++) {
                    if (slot == PERK_SLOTS[pi]) {
                        handlePerkToggle(player, data, viewJob, PERK_LEVELS[pi]);
                        return;
                    }
                }
                // Quest toggle?
                List<Quest> notDone = getActiveNotDone(data, viewJob);
                for (int qi = 0; qi < QUEST_SLOTS.length; qi++) {
                    if (slot == QUEST_SLOTS[qi] && qi < notDone.size()) {
                        Quest q = notDone.get(qi);
                        q.setActive(!q.isActive());
                        plugin.getDataManager().savePlayerData(uuid);
                        String msg = q.isActive()
                            ? ChatColor.GREEN + "✔ Quest tracking enabled: " + ChatColor.WHITE + q.getDisplayName()
                            : ChatColor.RED + "⏸ Quest tracking paused: " + ChatColor.WHITE + q.getDisplayName();
                        player.sendMessage(msg);
                        plugin.getGUIManager().openQuestGUI(player, viewJob);
                        return;
                    }
                }
            }
        }
    }

    private void handleGetQuest(Player player, PlayerData data, JobType job) {
        data.checkAndResetQuests();
        if (data.canGetFreeQuest()) {
            boolean ok = plugin.getQuestManager().assignFreeQuest(player, job);
            if (ok) {
                player.sendMessage(ChatColor.GREEN + "✔ Daily free quest assigned!");
            } else {
                player.sendMessage(ChatColor.RED + "No quests available for " + job.getDisplayName() + " right now.");
            }
        } else {
            int cost = data.getNextQuestCost();
            if (data.getGoldBalance() < cost) {
                player.sendMessage(ChatColor.RED + "✖ Not enough gold! Need " +
                                   ChatColor.GOLD + cost + ChatColor.RED + " gold coins. " +
                                   ChatColor.GRAY + "(Balance: " + data.getGoldBalance() + ")");
            } else {
                boolean ok = plugin.getQuestManager().purchaseQuest(player, job);
                if (ok) {
                    player.sendMessage(ChatColor.GREEN + "✔ Quest purchased for " +
                                       ChatColor.GOLD + cost + ChatColor.GREEN + " gold!");
                } else {
                    player.sendMessage(ChatColor.RED + "Could not assign a quest right now. Try again!");
                }
            }
        }
        plugin.getGUIManager().openQuestGUI(player, job);
    }

    private void handlePerkToggle(Player player, PlayerData data, JobType job, int perkLevel) {
        if (data.getJobLevel(job) < perkLevel) {
            player.sendMessage(ChatColor.RED + "✖ You need Level " + perkLevel +
                               " in " + job.getColoredName() + ChatColor.RED + " to use this perk!");
            return;
        }
        data.togglePerk(job, perkLevel);
        plugin.getDataManager().savePlayerData(player.getUniqueId());
        boolean now = data.isPerkEnabled(job, perkLevel);
        String name = plugin.getJobManager().getPerkName(job, perkLevel);
        player.sendMessage(now
            ? ChatColor.GREEN + "✔ Perk enabled: " + ChatColor.WHITE + name
            : ChatColor.RED   + "✖ Perk disabled: " + ChatColor.WHITE + name);
        plugin.getGUIManager().openQuestGUI(player, job);
    }

    private List<Quest> getActiveNotDone(PlayerData data, JobType job) {
        List<Quest> result = new ArrayList<>();
        for (Quest q : data.getActiveQuests()) {
            if (q.getJobType() == job && !q.isCompleted()) result.add(q);
        }
        return result;
    }
}
