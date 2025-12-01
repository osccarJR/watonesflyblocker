package com.watones.minecraft.watonesflyblocker;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;

public class ReloadCommand implements CommandExecutor {

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        WatonesFlyBlocker plugin = WatonesFlyBlocker.getInstance();
        plugin.reloadPluginConfig();
        sender.sendMessage("§aConfiguración de WatonesFlyBlocker recargada.");
        return true;
    }
}
