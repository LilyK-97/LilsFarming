package dev.lily.lilsfarming;

import dev.lily.lilsfarming.command.FarmingCommand;
import dev.lily.lilsfarming.config.FarmingSettings;
import dev.lily.lilsfarming.listener.CropHarvestListener;
import dev.lily.lilsfarming.service.HarvestService;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

public final class LilsFarming extends JavaPlugin {

    @Override
    public void onEnable() {

        saveDefaultConfig();

        FarmingSettings settings = new FarmingSettings(this);

        settings.reload();

        HarvestService harvestService = new HarvestService(settings);

        getServer().getPluginManager().registerEvents(new CropHarvestListener(settings, harvestService), this);

        FarmingCommand command = new FarmingCommand(settings);

        PluginCommand farmingCommand = Objects.requireNonNull(getCommand("farming"), "farming command is missing from plugin.yml");

        farmingCommand.setExecutor(command);
        farmingCommand.setTabCompleter(command);

        getLogger().info("LilsFarming enabled!");
    }
}