package com.staffbulge.commands;

import com.staffbulge.managers.JailManager;
import com.staffbulge.utils.MessageUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class JailCommand implements CommandExecutor {

    private final JailManager jailManager;

    public JailCommand(JailManager jailManager) {
        this.jailManager = jailManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command cmd, String label, String[] args) {
        if (!(sender instanceof Player) && args.length < 3) {
            MessageUtils.sendConsoleMessage("&cUsage: /jail <create|delete|list|info>");
            return false;
        }

        Player player = sender instanceof Player ? (Player) sender : null;

        if (args.length == 0) {
            MessageUtils.sendMessage(player, "&bUsage: /jail <create|delete|list|info>");
            return false;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "create":
                if (player == null || !player.hasPermission("staffbulge.jail.create")) {
                    MessageUtils.sendMessage(player, "&cNo permission.");
                    return false;
                }
                if (args.length < 2) {
                    MessageUtils.sendMessage(player, "&bUsage: /jail create <name>");
                    return false;
                }
                String name = args[1];
                if (jailManager.jailExists(name)) {
                    MessageUtils.sendMessage(player, "&cJail already exists.");
                    return false;
                }
                
                Location p1 = player.getLocation();
                Location p2 = player.getLocation().add(5, 5, 5);

                jailManager.createJail(name, p1, p2);
                MessageUtils.sendMessage(player, "&aJail &6" + name + " &acreated.");
                break;

            case "delete":
                if (player == null || !player.hasPermission("staffbulge.jail.delete")) {
                    MessageUtils.sendMessage(player, "&cNo permission.");
                    return false;
                }
                if (args.length < 2) {
                    MessageUtils.sendMessage(player, "&bUsage: /jail delete <name>");
                    return false;
                }
                String delName = args[1];
                if (!jailManager.jailExists(delName)) {
                    MessageUtils.sendMessage(player, "&cJail not found.");
                    return false;
                }
                jailManager.deleteJail(delName);
                MessageUtils.sendMessage(player, "&aJail deleted.");
                break;

            case "list":
                if (player != null && !player.hasPermission("staffbulge.jail.list")) {
                    MessageUtils.sendMessage(player, "&cNo permission.");
                    return false;
                }
                if (jailManager.getAllJails().isEmpty()) {
                    MessageUtils.sendMessage(player, "&cNo jails found.");
                    return false;
                }
                MessageUtils.sendMessage(player, "&b--- Jails ---");
                for (JailManager.JailRegion j : jailManager.getAllJails()) {
                    MessageUtils.sendMessage(player, "&7- &f" + j.name + " &7in &b" + j.pos1.getWorld().getName());
                }
                break;

            case "info":
                if (player != null && !player.hasPermission("staffbulge.jail.info")) {
                    MessageUtils.sendMessage(player, "&cNo permission.");
                    return false;
                }
                if (args.length < 2) {
                    MessageUtils.sendMessage(player, "&bUsage: /jail info <player>");
                    return false;
                }
                Player target = Bukkit.getPlayer(args[1]);
                if (target == null) {
                    MessageUtils.sendMessage(player, "&cPlayer not online.");
                    return false;
                }
                if (!jailManager.isJailed(target)) {
                    MessageUtils.sendMessage(player, "&a" + target.getName() + " is not jailed.");
                    return false;
                }
                JailManager.JailedPlayer jp = jailManager.getJailedPlayer(target);
                MessageUtils.sendMessage(player, "&bPlayer: &7" + target.getName());
                MessageUtils.sendMessage(player, "&bJail: &7" + jp.jailName);
                MessageUtils.sendMessage(player, "&bTime: &6" + jp.getFormattedTime());
                break;

            default:
                MessageUtils.sendMessage(player, "&cUnknown command.");
                return false;
        }
        return true;
    }
}