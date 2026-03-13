package com.enhancedjobs;

import com.enhancedjobs.commands.JobQuestsCommand;
import com.enhancedjobs.data.DataManager;
import com.enhancedjobs.gui.GUIManager;
import com.enhancedjobs.jobs.JobManager;
import com.enhancedjobs.listeners.GUIClickListener;
import com.enhancedjobs.listeners.QuestProgressListener;
import com.enhancedjobs.perks.PerkManager;
import com.enhancedjobs.quests.QuestManager;
import org.bukkit.plugin.java.JavaPlugin;

public class EnhancedJobsPlugin extends JavaPlugin {
    private static EnhancedJobsPlugin instance;

    private DataManager  dataManager;
    private JobManager   jobManager;
    private QuestManager questManager;
    private GUIManager   guiManager;
    private PerkManager  perkManager;

    @Override
    public void onEnable() {
        instance = this;
        saveDefaultConfig();

        // Initialize managers in dependency order
        this.dataManager  = new DataManager(this);
        this.jobManager   = new JobManager(this);
        this.questManager = new QuestManager(this);
        this.guiManager   = new GUIManager(this);
        this.perkManager  = new PerkManager(this);  // starts scheduler internally

        // Register commands
        JobQuestsCommand cmdHandler = new JobQuestsCommand(this);
        getCommand("jobquests").setExecutor(cmdHandler);
        getCommand("jobquests").setTabCompleter(cmdHandler);
        getCommand("ejadmin").setExecutor(cmdHandler);
        getCommand("ejadmin").setTabCompleter(cmdHandler);

        // Register listeners
        getServer().getPluginManager().registerEvents(new QuestProgressListener(this), this);
        getServer().getPluginManager().registerEvents(new GUIClickListener(this), this);

        getLogger().info("EnhancedJobs v" + getDescription().getVersion() + " enabled!");
        getLogger().info("Loaded " + org.bukkit.Bukkit.getOnlinePlayers().size() + " online players.");
    }

    @Override
    public void onDisable() {
        if (dataManager != null) {
            dataManager.saveAll();
        }
        getLogger().info("EnhancedJobs disabled. All player data saved.");
    }

    // ── Singleton access ──────────────────────────────────────────────────────

    public static EnhancedJobsPlugin getInstance() { return instance; }

    public DataManager  getDataManager()  { return dataManager;  }
    public JobManager   getJobManager()   { return jobManager;   }
    public QuestManager getQuestManager() { return questManager; }
    public GUIManager   getGUIManager()   { return guiManager;   }
    public PerkManager  getPerkManager()  { return perkManager;  }
}
