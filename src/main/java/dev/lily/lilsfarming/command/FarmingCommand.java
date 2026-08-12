package dev.lily.lilsfarming.command;

import dev.lily.lilsfarming.config.FarmingSettings;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabExecutor;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;

import java.util.Collections;
import java.util.List;

public final class FarmingCommand implements TabExecutor {

    private final FarmingSettings settings;

    public FarmingCommand(FarmingSettings settings) {
        this.settings = settings;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, String[] args) {

        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {

            settings.reload();

            sender.sendMessage(Component.text("LilsFarming reloaded successfully!", NamedTextColor.GREEN));

            return true;
        }

        sender.sendMessage(Component.text("Usage: /" + label + " reload", NamedTextColor.YELLOW));

        return true;
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, String @NonNull [] args) {

        if (!sender.hasPermission("lilsfarming.admin")) return Collections.emptyList();

        if (args.length == 1 && "reload".startsWith(args[0].toLowerCase())) return List.of("reload");

        return Collections.emptyList();
    }
}