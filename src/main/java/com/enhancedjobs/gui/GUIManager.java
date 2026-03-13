package com.enhancedjobs.gui;

import com.enhancedjobs.EnhancedJobsPlugin;
import com.enhancedjobs.data.PlayerData;
import com.enhancedjobs.jobs.JobType;
import com.enhancedjobs.quests.Quest;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.*;

public class GUIManager {
    private final EnhancedJobsPlugin plugin;
    /** Track which job each player is currently viewing in the quest GUI. */
    private final Map<UUID, JobType> viewingJob = new HashMap<>();

    // GUI title constants – also used as identifiers in click handler
    public static final String TITLE_JOB_SELECT  = ChatColor.DARK_BLUE + "" + ChatColor.BOLD + "✦ Select Job ✦";
    public static final String TITLE_QUEST_GUI   = ChatColor.DARK_BLUE + "" + ChatColor.BOLD + "✦ Job Quests ✦";

    public GUIManager(EnhancedJobsPlugin plugin) {
        this.plugin = plugin;
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Public entry-points
    // ─────────────────────────────────────────────────────────────────────────

    public void openMainGUI(Player player) {
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        // Open quest GUI for active job, or job-select if none chosen yet
        if (data.getActiveJob() == null) {
            openJobSelectGUI(player);
        } else {
            openQuestGUI(player, data.getActiveJob());
        }
    }

    public void openJobSelectGUI(Player player) {
        Inventory inv = Bukkit.createInventory(null, 54, TITLE_JOB_SELECT);
        fillBorder(inv, Material.BLUE_STAINED_GLASS_PANE);

        // Header
        inv.setItem(4, item(Material.NETHER_STAR,
            ChatColor.GOLD + "" + ChatColor.BOLD + "✦ Enhanced Jobs ✦",
            List.of(
                ChatColor.GRAY + "Select a job to view quests.",
                ChatColor.GRAY + "Your active job tracks XP & perks."
            )));

        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        JobType[] jobs  = JobType.values();
        int[]     slots = {20, 22, 24, 29, 33};   // up to 5 jobs

        for (int i = 0; i < jobs.length && i < slots.length; i++) {
            JobType job   = jobs[i];
            int     level = data.getJobLevel(job);
            int     xp    = data.getJobXP(job);
            int     need  = level < 10 ? PlayerData.getXPForLevel(level + 1) : 0;

            List<String> lore = new ArrayList<>();
            lore.add(job.getColor() + job.getDescription());
            lore.add("");
            lore.add(ChatColor.YELLOW + "Level: " + ChatColor.WHITE + level + ChatColor.GRAY + "/10");
            lore.add(ChatColor.YELLOW + "XP:    " + ChatColor.WHITE + xp + ChatColor.GRAY + "/" +
                     (level < 10 ? need : "MAX"));
            lore.add(progressBar(xp, need, level >= 10));
            lore.add("");
            if (job == data.getActiveJob()) {
                lore.add(ChatColor.GREEN + "★ Active Job");
            }
            lore.add(ChatColor.AQUA + "» Click to view quests");

            ItemStack it = item(job.getIcon(), job.getColor() + "" + ChatColor.BOLD + job.getDisplayName(), lore);
            if (job == data.getActiveJob()) glow(it);
            inv.setItem(slots[i], it);
        }

        player.openInventory(inv);
    }

    public void openQuestGUI(Player player, JobType job) {
        viewingJob.put(player.getUniqueId(), job);
        PlayerData data = plugin.getDataManager().getPlayerData(player.getUniqueId());
        data.checkAndResetQuests();

        Inventory inv = Bukkit.createInventory(null, 54, TITLE_QUEST_GUI);

        // ── Border & decorative glass ──────────────────────────────────────
        fillBorder(inv, Material.BLUE_STAINED_GLASS_PANE);
        // Separator column between quests & perks (col 6)
        for (int row = 1; row <= 4; row++) inv.setItem(row * 9 + 6, glass(Material.GRAY_STAINED_GLASS_PANE));

        // ── Row 0: header ──────────────────────────────────────────────────
        int level = data.getJobLevel(job);
        int xp    = data.getJobXP(job);
        int need  = level < 10 ? PlayerData.getXPForLevel(level + 1) : 0;

        List<String> jobLore = new ArrayList<>();
        jobLore.add(job.getColor() + job.getDescription());
        jobLore.add("");
        jobLore.add(ChatColor.YELLOW + "Level: " + ChatColor.WHITE + level + ChatColor.GRAY + "/10");
        jobLore.add(ChatColor.YELLOW + "XP:    " + ChatColor.WHITE + xp + ChatColor.GRAY + "/" +
                    (level < 10 ? need : "MAX"));
        jobLore.add(progressBar(xp, need, level >= 10));
        jobLore.add("");
        if (job == data.getActiveJob()) jobLore.add(ChatColor.GREEN + "★ This is your active job!");
        else                            jobLore.add(ChatColor.GRAY  + "Set as active to earn XP here.");

        ItemStack jobItem = item(job.getIcon(), job.getColor() + "" + ChatColor.BOLD + job.getDisplayName(), jobLore);
        if (job == data.getActiveJob()) glow(jobItem);
        inv.setItem(4, jobItem);

        // Slot 0: back
        inv.setItem(0, item(Material.ARROW,
            ChatColor.RED + "◀ Back",
            List.of(ChatColor.GRAY + "Return to job selection")));

        // Slot 7: perks header
        inv.setItem(7, item(Material.ENCHANTED_BOOK,
            ChatColor.GOLD + "" + ChatColor.BOLD + "Level Perks",
            List.of(
                ChatColor.GRAY + "Perks unlock at even levels.",
                ChatColor.GRAY + "Click an unlocked perk to toggle it."
            )));

        // ── Perks (right column: 16, 25, 34, 43, 52) ──────────────────────
        int[] perkLevels = {2, 4, 6, 8, 10};
        int[] perkSlots  = {16, 25, 34, 43, 52};
        for (int pi = 0; pi < perkLevels.length; pi++) {
            inv.setItem(perkSlots[pi], buildPerkItem(data, job, perkLevels[pi]));
        }

        // ── Quest slots (col 1: 10, 19, 28, 37) ───────────────────────────
        List<Quest> jobQuests = data.getQuestsForJob(job);
        List<Quest> notDone   = new ArrayList<>();
        for (Quest q : jobQuests) if (!q.isCompleted()) notDone.add(q);

        int[] questSlots = {10, 19, 28, 37};
        if (notDone.isEmpty()) {
            inv.setItem(19, item(Material.GRAY_STAINED_GLASS_PANE,
                ChatColor.GRAY + "No Active Quests",
                List.of(
                    ChatColor.GRAY + "Use the button below to get a quest!",
                    ChatColor.GRAY + "Quests give " + ChatColor.WHITE + "200 XP" + ChatColor.GRAY + " each."
                )));
        } else {
            for (int qi = 0; qi < notDone.size() && qi < questSlots.length; qi++) {
                inv.setItem(questSlots[qi], buildQuestItem(notDone.get(qi)));
            }
        }

        // ── Quest info panel (col 2-5, rows 1-4 – decorative labels) ──────
        inv.setItem(13, item(Material.BOOK,
            ChatColor.WHITE + "" + ChatColor.BOLD + "Active Quests",
            List.of(
                ChatColor.GRAY + "Up to 4 quests shown at once.",
                ChatColor.GRAY + "Click a quest to activate/deactivate."
            )));

        // ── Row 5: action buttons ──────────────────────────────────────────
        // Slot 45 is border – slot 46 = get quest, 48 = type (future), 50 = switch job, (52 = perk L10)
        buildGetQuestButton(inv, data, job);

        inv.setItem(48, item(Material.COMPASS,
            ChatColor.AQUA + "" + ChatColor.BOLD + "Quest Types",
            List.of(
                ChatColor.GRAY + "Filter by quest type.",
                ChatColor.DARK_GRAY + "(Coming in a future update)"
            )));

        if (data.getActiveJob() != job) {
            inv.setItem(50, item(Material.LIME_DYE,
                ChatColor.GREEN + "Set as Active Job",
                List.of(
                    ChatColor.GRAY + "Switch your active job to",
                    job.getColor() + job.getDisplayName() + ChatColor.GRAY + ".",
                    "",
                    ChatColor.GRAY + "Only your active job earns XP."
                )));
        } else {
            inv.setItem(50, item(Material.GRAY_DYE,
                ChatColor.GRAY + "Active Job",
                List.of(ChatColor.GREEN + "✔ " + job.getDisplayName() + " is your active job!")));
        }

        player.openInventory(inv);
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Item builders
    // ─────────────────────────────────────────────────────────────────────────

    private ItemStack buildQuestItem(Quest q) {
        Material icon = q.getTargetMaterial() != null ? q.getTargetMaterial() : Material.PAPER;
        // Safety: some materials (EntityType quests) have no material
        if (!icon.isItem()) icon = Material.PAPER;

        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.GRAY + q.getDescription());
        lore.add("");
        lore.add(ChatColor.YELLOW + "Progress: " + ChatColor.WHITE +
                 q.getCurrentAmount() + "/" + q.getTargetAmount());
        lore.add(progressBar(q.getCurrentAmount(), q.getTargetAmount(), false));
        lore.add("");
        lore.add(ChatColor.GOLD + "Reward: " + ChatColor.WHITE + q.getXpReward() + " XP");
        lore.add("");
        if (q.isActive()) {
            lore.add(ChatColor.GREEN + "● Tracking ON");
            lore.add(ChatColor.GRAY  + "Click to pause tracking");
        } else {
            lore.add(ChatColor.RED   + "● Tracking OFF");
            lore.add(ChatColor.GRAY  + "Click to resume tracking");
        }

        String prefix = q.isActive() ? ChatColor.GREEN + "⚑ " : ChatColor.YELLOW + "⚐ ";
        return item(icon, prefix + ChatColor.WHITE + q.getDisplayName(), lore);
    }

    private ItemStack buildPerkItem(PlayerData data, JobType job, int perkLevel) {
        boolean unlocked = data.getJobLevel(job) >= perkLevel;
        boolean enabled  = data.isPerkEnabled(job, perkLevel);
        String  name     = plugin.getJobManager().getPerkName(job, perkLevel);
        List<String> desc = plugin.getJobManager().getPerksForLevel(job, perkLevel);

        List<String> lore = new ArrayList<>();
        lore.add(ChatColor.YELLOW + "Unlocks at Level " + perkLevel);
        lore.add("");
        for (String line : desc) lore.add(ChatColor.GRAY + "• " + line);
        lore.add("");

        Material icon;
        String   title;
        if (!unlocked) {
            lore.add(ChatColor.RED + "✖ Locked – reach Level " + perkLevel);
            icon  = Material.GRAY_DYE;
            title = ChatColor.DARK_GRAY + "⬛ [Locked] " + name;
        } else if (enabled) {
            lore.add(ChatColor.GREEN + "✔ Active");
            lore.add(ChatColor.GRAY  + "Click to disable");
            icon  = Material.LIME_DYE;
            title = ChatColor.GREEN + "✦ " + name;
        } else {
            lore.add(ChatColor.RED   + "✖ Disabled");
            lore.add(ChatColor.GRAY  + "Click to enable");
            icon  = Material.RED_DYE;
            title = ChatColor.RED + "✦ " + name + " [OFF]";
        }
        return item(icon, title, lore);
    }

    private void buildGetQuestButton(Inventory inv, PlayerData data, JobType job) {
        boolean free = data.canGetFreeQuest();
        int     cost = data.getNextQuestCost();

        List<String> lore = new ArrayList<>();
        if (free) {
            lore.add(ChatColor.GREEN + "✔ 1 free quest available today!");
            lore.add(ChatColor.GRAY  + "Click to claim your daily quest.");
        } else {
            lore.add(ChatColor.YELLOW + "Cost: " + ChatColor.GOLD + cost + " gold coins");
            lore.add(ChatColor.GRAY   + "Cost doubles each purchase.");
            lore.add(ChatColor.GRAY   + "Balance: " + ChatColor.GOLD +
                     data.getGoldBalance() + " gold");
        }
        lore.add("");
        lore.add(ChatColor.DARK_GRAY + "Resets: " + data.getTimeUntilReset());

        Material icon  = free ? Material.EMERALD : Material.GOLD_INGOT;
        String   title = free
            ? ChatColor.GREEN + "" + ChatColor.BOLD + "✦ Claim Free Quest"
            : ChatColor.YELLOW + "" + ChatColor.BOLD + "✦ Purchase Quest (" + cost + " ✦)";

        inv.setItem(46, item(icon, title, lore));
    }

    // ─────────────────────────────────────────────────────────────────────────
    //  Helpers
    // ─────────────────────────────────────────────────────────────────────────

    public JobType getViewingJob(UUID uuid) { return viewingJob.get(uuid); }
    public void clearViewingJob(UUID uuid)  { viewingJob.remove(uuid); }

    private ItemStack item(Material mat, String name, List<String> lore) {
        ItemStack it  = new ItemStack(mat);
        ItemMeta  meta = it.getItemMeta();
        Objects.requireNonNull(meta);
        meta.setDisplayName(name);
        meta.setLore(new ArrayList<>(lore));
        meta.addItemFlags(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_ENCHANTS,
                          ItemFlag.HIDE_ADDITIONAL_TOOLTIP);
        it.setItemMeta(meta);
        return it;
    }

    private ItemStack glass(Material mat) {
        ItemStack it   = new ItemStack(mat);
        ItemMeta  meta = it.getItemMeta();
        Objects.requireNonNull(meta).setDisplayName(" ");
        it.setItemMeta(meta);
        return it;
    }

    @SuppressWarnings("deprecation")
    private void glow(ItemStack it) {
        it.addUnsafeEnchantment(Enchantment.LUCK_OF_THE_SEA, 1);
        ItemMeta meta = it.getItemMeta();
        Objects.requireNonNull(meta).addItemFlags(ItemFlag.HIDE_ENCHANTS);
        it.setItemMeta(meta);
    }

    private void fillBorder(Inventory inv, Material mat) {
        ItemStack g = glass(mat);
        int size = inv.getSize();
        int cols = 9;
        int rows = size / cols;
        for (int i = 0; i < cols; i++) inv.setItem(i, g.clone());
        for (int i = size - cols; i < size; i++) inv.setItem(i, g.clone());
        for (int r = 1; r < rows - 1; r++) {
            inv.setItem(r * cols, g.clone());
            inv.setItem(r * cols + cols - 1, g.clone());
        }
    }

    private String progressBar(int current, int max, boolean maxed) {
        if (maxed || max <= 0) return ChatColor.GOLD + "[" + ChatColor.YELLOW + "MAX LEVEL" + ChatColor.GOLD + "]";
        int filled = Math.min(10, (int) ((double) current / max * 10));
        StringBuilder sb = new StringBuilder(ChatColor.DARK_GRAY + "[");
        for (int i = 0; i < 10; i++) {
            sb.append(i < filled ? ChatColor.GREEN + "█" : ChatColor.DARK_GRAY + "█");
        }
        sb.append(ChatColor.DARK_GRAY + "]");
        return sb.toString();
    }
}
