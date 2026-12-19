package me.remag501.reputation;

import me.remag501.core.api.BGSApi;
import me.remag501.core.api.command.CommandService;
import me.remag501.core.api.event.EventService;
import me.remag501.reputation.command.ReputationCommand;
import me.remag501.reputation.listener.PlayerListener;
import me.remag501.reputation.manager.ReputationManager;
import me.remag501.reputation.manager.DealerManager;
import me.remag501.reputation.manager.PermissionManager;
import me.remag501.reputation.placeholder.ReputationPlaceholder;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.concurrent.atomic.AtomicLong;
import java.util.logging.Level;

public class ReputationPlugin extends JavaPlugin {

    /** How often changed reputation is written to reputation.yml (1 minute). */
    private static final long AUTOSAVE_TICKS = 20L * 60;

    private ReputationManager reputationManager;
    private File reputationFile;
    private FileConfiguration reputationConfig;
    private DealerManager dealerManager;
    private PermissionManager permissionManager;
    // Orders snapshots so an older autosave can never overwrite a newer save
    private final AtomicLong snapshotCounter = new AtomicLong();
    private long writtenSnapshot = 0;

    @Override
    public void onEnable() {
        // Load config.yml and reputation.yml
        saveDefaultConfig();
        createReputationFile();

        // Load in api services
        EventService eventService = BGSApi.events();
        CommandService commandService = BGSApi.commands();

        // Load in managers
        dealerManager = new DealerManager(getConfig());
        permissionManager = new PermissionManager(this, getConfig());
        reputationManager = new ReputationManager(dealerManager, permissionManager, getReputationConfig(), getConfig());

        // Register listener
        new PlayerListener(eventService, permissionManager, reputationManager);

        // Register command
        ReputationCommand reputationCommand = new ReputationCommand(this, reputationManager);
        getCommand("reputation").setExecutor(reputationCommand);
        commandService.registerSubcommand("reputation", reputationCommand);

        // Write changes to disk periodically, off the main thread
        getServer().getScheduler().runTaskTimer(this, this::autosave, AUTOSAVE_TICKS, AUTOSAVE_TICKS);

        // Setup placeholders
        if (getServer().getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new ReputationPlaceholder(reputationManager).register();
            getLogger().info("PlaceholderAPI hooked successfully.");
        } else {
            getLogger().warning("PlaceholderAPI not detected. Placeholders disabled.");
        }

    }

    @Override
    public void onDisable() {
        // Final save is synchronous so nothing is lost on shutdown. Skip if onEnable failed before loading.
        if (reputationManager != null && reputationConfig != null) {
            saveReputationFile();
        }
    }

    ///  --- Helper Functions --- ///

    public void reload() {
        reloadConfig();
        dealerManager.reload(getConfig());
        permissionManager.reload(getConfig());
        reputationManager.reload(getConfig());
    }

    private void createReputationFile() {
        reputationFile = new File(getDataFolder(), "reputation.yml");

        if (!reputationFile.exists()) {
            try {
                reputationFile.createNewFile();
            } catch (IOException e) {
                getLogger().log(Level.SEVERE, "Could not create reputation.yml", e);
            }
        }

        reputationConfig = YamlConfiguration.loadConfiguration(reputationFile);
    }

    public FileConfiguration getReputationConfig() {
        return reputationConfig;
    }

    /** Serializes on the main thread (Bukkit configs aren't thread-safe), writes the file asynchronously. */
    private void autosave() {
        if (!reputationManager.consumeDirty()) return;
        String data = reputationConfig.saveToString();
        long snapshot = snapshotCounter.incrementAndGet();
        getServer().getScheduler().runTaskAsynchronously(this, () -> writeReputationFile(data, snapshot));
    }

    /** Writes reputation.yml now, on the calling thread. */
    public void saveReputationFile() {
        writeReputationFile(reputationConfig.saveToString(), snapshotCounter.incrementAndGet());
    }

    /**
     * Writes to a temp file and moves it into place, so a crash mid-write can't leave a truncated
     * reputation.yml. Synchronized so an autosave and the shutdown save never interleave.
     */
    private synchronized void writeReputationFile(String data, long snapshot) {
        if (snapshot <= writtenSnapshot) return; // a newer snapshot is already on disk
        writtenSnapshot = snapshot;
        Path target = reputationFile.toPath();
        Path temp = target.resolveSibling(target.getFileName() + ".tmp");
        try {
            Files.writeString(temp, data, StandardCharsets.UTF_8);
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            getLogger().log(Level.SEVERE, "Could not save reputation.yml", e);
        }
    }

}
