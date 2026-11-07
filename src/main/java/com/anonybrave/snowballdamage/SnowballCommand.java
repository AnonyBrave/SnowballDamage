package com.anonybrave.snowballdamage;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Handles /snowball reload and /snowball damage &lt;amount&gt;.
 */
public final class SnowballCommand implements CommandExecutor, TabCompleter {

    private static final String ADMIN_PERMISSION = "snowballdamage.admin";

    private final SnowballDamagePlugin plugin;

    public SnowballCommand(SnowballDamagePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission(ADMIN_PERMISSION)) {
            sender.sendMessage("\u00a7cYou do not have permission to do that.");
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        switch (args[0].toLowerCase(Locale.ROOT)) {
            case "reload" -> {
                plugin.reloadValues();
                sender.sendMessage("\u00a7aSnowballDamage reloaded.");
            }
            case "damage" -> {
                if (args.length < 2) {
                    sender.sendMessage("\u00a7cUsage: /snowball damage <amount>");
                    return true;
                }
                double amount;
                try {
                    amount = Double.parseDouble(args[1]);
                } catch (NumberFormatException e) {
                    sender.sendMessage("\u00a7c\"" + args[1] + "\" is not a valid number.");
                    return true;
                }
                if (!Double.isFinite(amount) || amount < 0.0) {
                    sender.sendMessage("\u00a7cDamage must be a non-negative number.");
                    return true;
                }
                plugin.setDamage(amount);
                sender.sendMessage("\u00a7aSnowball damage set to \u00a7f" + formatNumber(amount) + "\u00a7a.");
            }
            default -> sender.sendMessage("\u00a7cUnknown subcommand. Run /snowball for help.");
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length == 1) {
            return filter(List.of("reload", "damage"), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("damage")) {
            // Suggest the current value as a starting point.
            return List.of(formatNumber(plugin.getDamage()));
        }
        return List.of();
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage("\u00a76SnowballDamage \u00a77- current settings");
        sender.sendMessage("\u00a7fDamage per hit: \u00a7e" + formatNumber(plugin.getDamage()));
        sender.sendMessage("\u00a7fKnockback: \u00a7e" + formatNumber(plugin.getKnockback()));
        sender.sendMessage("\u00a7fExempt entities: \u00a7e" + (plugin.getExemptTypes().isEmpty()
                ? "none"
                : plugin.getExemptTypes().stream().map(Enum::name).collect(Collectors.joining(", "))));
        sender.sendMessage("\u00a7fSlowness: \u00a7e" + (plugin.isSlownessEnabled()
                ? "enabled (level " + (plugin.getSlownessAmplifier() + 1) + ", "
                + plugin.getSlownessDurationSeconds() + "s)"
                : "disabled"));
        sender.sendMessage("\u00a7fCommands:");
        sender.sendMessage("\u00a7f/snowball damage <amount> \u00a77- set damage (saved to config)");
        sender.sendMessage("\u00a7f/snowball reload \u00a77- reload config.yml");
    }

    private static List<String> filter(List<String> options, String prefix) {
        String lower = prefix.toLowerCase(Locale.ROOT);
        return options.stream()
                .filter(option -> option.startsWith(lower))
                .toList();
    }

    /** 2.0 -> "2", 4.5 -> "4.5" */
    static String formatNumber(double value) {
        if (value == Math.rint(value) && Math.abs(value) < 1.0E15) {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}
