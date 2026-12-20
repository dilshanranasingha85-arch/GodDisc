package com.example.goddisc;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

public final class GodDiscCommand implements CommandExecutor, TabCompleter {
    private final DiscItemFactory factory;

    public GodDiscCommand(DiscItemFactory factory) {
        this.factory = factory;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length < 3 || !args[0].equalsIgnoreCase("give")) {
            sender.sendMessage(Component.text("Usage: /gdisc give <player> <wood|stone|copper|gold|iron|emerald|diamond|amethyst|netherite|god>", NamedTextColor.RED));
            return true;
        }

        Player target = sender.getServer().getPlayerExact(args[1]);
        if (target == null) {
            sender.sendMessage(Component.text("Player not found: " + args[1], NamedTextColor.RED));
            return true;
        }

        DiscType type = DiscType.fromInput(args[2]);
        if (type == null) {
            sender.sendMessage(Component.text("Invalid disc type: " + args[2], NamedTextColor.RED));
            return true;
        }

        int amount = 1;
        if (args.length >= 4) {
            try {
                amount = Math.max(1, Math.min(64, Integer.parseInt(args[3])));
            } catch (NumberFormatException ignored) {
                amount = 1;
            }
        }

        target.getInventory().addItem(factory.createDisc(type, amount));
        sender.sendMessage(Component.text("Gave " + amount + "x " + type.getDisplayName() + " to " + target.getName(), NamedTextColor.GREEN));
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return List.of("give");
        }
        if (args.length == 2) {
            List<String> names = new ArrayList<>();
            for (Player p : sender.getServer().getOnlinePlayers()) {
                names.add(p.getName());
            }
            return names;
        }
        if (args.length == 3) {
            String prefix = args[2].toLowerCase(Locale.ROOT);
            List<String> types = new ArrayList<>();
            for (DiscType type : DiscType.values()) {
                String name = type.name().toLowerCase(Locale.ROOT);
                if (name.startsWith(prefix)) {
                    types.add(name);
                }
            }
            return types;
        }
        return Arrays.asList("1", "5", "16");
    }
}
