package me.wyndev.damageIndicators;

import com.github.retrooper.packetevents.PacketEvents;
import io.github.retrooper.packetevents.factory.spigot.SpigotPacketEventsBuilder;
import me.wyndev.damageIndicators.command.DamageIndicatorsCommand;
import me.wyndev.damageIndicators.healthbar.HealthBarManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public final class DamageIndicators extends JavaPlugin {

    private static DamageIndicators instance;
    private HealthBarManager healthBarManager;
    private boolean isMythicMobsEnabled;

    private String prefix;
    private String commandPermission;

    public static DamageIndicators getInstance() {
        return instance;
    }

    @Override
    public void onLoad() {
        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
        //On Bukkit, calling this here is essential, hence the name "load"
        PacketEvents.getAPI().load();
    }

    @Override
    @SuppressWarnings("ConstantConditions")
    public void onEnable() {
        // Plugin startup logic
        instance = this;
        PacketEvents.getAPI().init();

        saveDefaultConfig();

        prefix = getConfig().getString("prefix", "<gold>[DamageIndicators] <gray>");
        commandPermission = getConfig().getString("command-permission", "damageindicators.command");

        healthBarManager = new HealthBarManager(this);

        isMythicMobsEnabled = Bukkit.getPluginManager().isPluginEnabled("MythicMobs");
        if (isMythicMobsEnabled) getLogger().info("Successfully hooked into MythicMobs!");

        //command
        DamageIndicatorsCommand damageIndicatorsCommand = new DamageIndicatorsCommand();
        Bukkit.getPluginCommand("damageindicators").setExecutor(damageIndicatorsCommand);
        Bukkit.getPluginCommand("damageindicators").setTabCompleter(damageIndicatorsCommand);

        //listener
        Bukkit.getPluginManager().registerEvents(new MobListener(healthBarManager), this);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
        PacketEvents.getAPI().terminate();
    }

    public void reload() {
        prefix = getConfig().getString("prefix", "<gold>[DamageIndicators] <gray>");
        commandPermission = getConfig().getString("command-permission", "damageindicators.command");

        healthBarManager.reload(this);
    }

    public HealthBarManager getHealthBarManager() {
        return healthBarManager;
    }

    public boolean isMythicMobsEnabled() {
        return isMythicMobsEnabled;
    }

    public String getPrefix() {
        return prefix;
    }

    public String getCommandPermission() {
        return commandPermission;
    }
}
