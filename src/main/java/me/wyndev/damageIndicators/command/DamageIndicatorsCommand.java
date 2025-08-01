package me.wyndev.damageIndicators.command;

import me.wyndev.damageIndicators.DamageIndicators;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.util.StringUtil;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DamageIndicatorsCommand implements CommandExecutor, TabCompleter {
    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!sender.hasPermission(DamageIndicators.getInstance().getCommandPermission())) {
            Component error = MiniMessage.miniMessage().deserialize(DamageIndicators.getInstance().getPrefix() + "No permission!");
            sender.sendMessage(error);
            return true;
        }

        if (args[0].equals("reload")) {
            DamageIndicators.getInstance().reload();
            Component msg = MiniMessage.miniMessage().deserialize(DamageIndicators.getInstance().getPrefix() + "Plugin Reloaded!");
            sender.sendMessage(msg);
        }
        return true;
    }

    @Override
    public @Nullable List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command,
                                                @NotNull String label, @NotNull String[] args) {
        return StringUtil.copyPartialMatches(args[0], List.of("reload"), new ArrayList<>());
    }
}
