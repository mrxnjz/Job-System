package com.enhancedjobs.commands;

import com.enhancedjobs.EnhancedJobsPlugin;
import com.enhancedjobs.data.PlayerData;
import com.enhancedjobs.jobs.JobType;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class JobQuestsCommand implements CommandExecutor, TabCompleter {
    private final EnhancedJobsPlugin plugin;

    public JobQuestsCommand(EnhancedJobsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // /jobquests or /jq – opens GUI
        if (command.getName().equalsIgnoreCase("jobquests") || command.getName().equalsIgnoreCase("jq")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage("Only players can use this command.");
                return true;
            }
            plugin.getGUIManager().openMainGUI(player);
            return true;
        }

        // /ejadmin – admin sub-commands
        if (command.getName().equalsIgnoreCase("ejadmin")) {
            return handleAdmin(sender, args);
        }
        return false;
    }

    private boolean handleAdmin(CommandSender sender, String[] args) {
        if (!sender.hasPermission("enhancedjobs.admin")) {
            sender.sendMessage(ChatColor.RED + "No permission.");
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(ChatColor.YELLOW + "EnhancedJobs Admin Commands:");
            sender.sendMessage(ChatColor.GRAY + "  /ejadmin givegold <player> <amount>");
            sender.sendMessage(ChatColor.GRAY + "  /ejadmin setlevel <player> <job> <level>");
            sender.sendMessage(ChatColor.GRAY + "  /ejadmin reload");
            return true;
        }

        return switch (args[0].toLowerCase()) {
            case "givegold" -> cmdGiveGold(sender, args);
            case "setlevel" -> cmdSetLevel(sender, args);
            case "reload"   -> cmdReload(sender);
            default -> {
                sender.sendMessage(ChatColor.RED + "Unknown sub-command. Use /ejadmin for help.");
                yield true;
            }
        };
    }

    private boolean cmdGiveGold(CommandSender sender, String[] args) {
        if (args.length < 3) { sender.sendMessage(ChatColor.RED + "Usage: /ejadmin givegold <player> <amount>"); return true; }
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) { sender.sendMessage(ChatColor.RED + "Player not found: " + args[1]); return true; }
        int amount;
        try { amount = Integer.parseInt(args[2]); } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Invalid amount: " + args[2]); return true;
        }
        PlayerData data = plugin.getDataManager().getPlayerData(target.getUniqueId());
        data.addGold(amount);
        plugin.getDataManager().savePlayerData(target.getUniqueId());
        sender.sendMessage(ChatColor.GREEN + "Gave " + amount + " gold to " + target.getName() +
                           ChatColor.GRAY + " (New balance: " + data.getGoldBalance() + ")");
        target.sendMessage(ChatColor.GOLD + "You received " + amount + " gold coins! Balance: " + data.getGoldBalance());
        return true;
    }

    private boolean cmdSetLevel(CommandSender sender, String[] args) {
        if (args.length < 4) { sender.sendMessage(ChatColor.RED + "Usage: /ejadmin setlevel <player> <job> <level>"); return true; }
        Player target = Bukkit.getPlayer(args[1]);
        if (target == null) { sender.sendMessage(ChatColor.RED + "Player not found: " + args[1]); return true; }
        JobType job;
        try { job = JobType.valueOf(args[2].toUpperCase()); } catch (Exception e) {
            sender.sendMessage(ChatColor.RED + "Invalid job: " + args[2] +
                               ". Valid: " + Arrays.stream(JobType.values()).map(JobType::name).collect(Collectors.joining(", ")));
            return true;
        }
        int level;
        try { level = Math.max(0, Math.min(10, Integer.parseInt(args[3]))); } catch (NumberFormatException e) {
            sender.sendMessage(ChatColor.RED + "Invalid level: " + args[3]); return true;
        }
        PlayerData data = plugin.getDataManager().getPlayerData(target.getUniqueId());
        data.getJobLevels().put(job, level);
        data.getJobXpMap().put(job, 0);
        plugin.getDataManager().savePlayerData(target.getUniqueId());
        sender.sendMessage(ChatColor.GREEN + "Set " + target.getName() + "'s " + job.getDisplayName() + " to Level " + level);
        target.sendMessage(job.getColor() + "Your " + job.getDisplayName() + " has been set to Level " + level + "!");
        return true;
    }

    private boolean cmdReload(CommandSender sender) {
        plugin.reloadConfig();
        sender.sendMessage(ChatColor.GREEN + "EnhancedJobs config reloaded.");
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (command.getName().equalsIgnoreCase("ejadmin")) {
            if (args.length == 1) return List.of("givegold", "setlevel", "reload");
            if (args.length == 2 && (args[0].equalsIgnoreCase("givegold") || args[0].equalsIgnoreCase("setlevel"))) {
                return Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList());
            }
            if (args.length == 3 && args[0].equalsIgnoreCase("setlevel")) {
                return Arrays.stream(JobType.values()).map(JobType::name).collect(Collectors.toList());
            }
            if (args.length == 4 && args[0].equalsIgnoreCase("setlevel")) {
                return List.of("0","1","2","3","4","5","6","7","8","9","10");
            }
        }
        return List.of();
    }
}
