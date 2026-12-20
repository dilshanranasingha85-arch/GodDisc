package com.example.goddisc;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Locale;

public final class GodDiscCommand implements CommandExecutor {
    private final DiscItemFactory factory;

    public GodDiscCommand(DiscItemFactory factory) {
        this.factory = factory;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 3 || !args[0].equalsIgnoreCase("give")) {
            sender.sendMessage("Usage: /gdisc give <player> <wood|stone|copper|gold|iron|emerald|diamond|amethyst|netherite|god>");
            return true;
        }

        Player target = Bukkit.getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage("Player not found.");
            return true;
        }

        DiscType type;
        try {
            type = DiscType.valueOf(args[2].toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            sender.sendMessage("Invalid disc type.");
            return true;
        }

        target.getInventory().addItem(factory.create(type));
        sender.sendMessage("Gave " + type.displayName() + " to " + target.getName());
        return true;
    }
}
