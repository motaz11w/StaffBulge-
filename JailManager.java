package com.staffbulge.managers;

import com.staffbulge.StaffBulge;
import com.staffbulge.utils.MessageUtils;
import com.staffbulge.utils.ParticleUtils;
import com.staffbulge.utils.SoundUtils;
import com.staffbulge.utils.TitleUtils;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

import java.util.*;

public class JailManager {

    private final Map<String, JailRegion> jails = new HashMap<>();
    private final Map<UUID, JailedPlayer> jailedPlayers = new HashMap<>();
    private final Map<UUID, ItemStack[]> savedInventories = new HashMap<>();

    public static class JailRegion {
        public String name;
        public Location pos1, pos2;

        public JailRegion(String name, Location pos1, Location pos2) {
            this.name = name;
            this.pos1 = pos1;
            this.pos2 = pos2;
        }

        public boolean isInside(Location loc) {
            if (!loc.getWorld().equals(pos1.getWorld())) return false;

            double minX = Math.min(pos1.getX(), pos2.getX());
            double maxX = Math.max(pos1.getX(), pos2.getX());
            double minY = Math.min(pos1.getY(), pos2.getY());
            double maxY = Math.max(pos1.getY(), pos2.getY());
            double minZ = Math.min(pos1.getZ(), pos2.getZ());
            double maxZ = Math.max(pos1.getZ(), pos2.getZ());

            return loc.getX() >= minX && loc.getX() <= maxX
                    && loc.getY() >= minY && loc.getY() <= maxY
                    && loc.getZ() >= minZ && loc.getZ() <= maxZ;
        }
    }

    public static class JailedPlayer {
        public UUID uuid;
        public String jailName;
        public long releaseTime;
        public String reason;

        public JailedPlayer(UUID uuid, String jailName, long releaseTime, String reason) {
            this.uuid = uuid;
            this.jailName = jailName;
            this.releaseTime = releaseTime;
            this.reason = reason;
        }

        public long getRemaining() {
            return Math.max(0, releaseTime - System.currentTimeMillis());
        }

        public String getFormattedTime() {
            long remaining = getRemaining();
            if (remaining <= 0) return "Released";

            long s = remaining / 1000;
            long m = s / 60;
            long h = m / 60;
            long d = h / 24;

            if (d > 0) return d + "d " + (h % 24) + "h";
            if (h > 0) return h + "h " + (m % 60) + "m";
            if (m > 0) return m + "m " + (s % 60) + "s";

            return s + "s";
        }
    }

    public void createJail(String name, Location pos1, Location pos2) {
        jails.put(name.toLowerCase(), new JailRegion(name, pos1, pos2));
    }

    public void deleteJail(String name) {
        jails.remove(name.toLowerCase());
    }

    public boolean jailExists(String name) {
        return jails.containsKey(name.toLowerCase());
    }

    public JailRegion getJail(String name) {
        return jails.get(name.toLowerCase());
    }

    public Collection<JailRegion> getAllJails() {
        return new ArrayList<>(jails.values());
    }

    public void jailPlayer(Player player, String jailName, long duration, String reason) {
        if (player == null || !jailExists(jailName)) return;

        UUID uuid = player.getUniqueId();

        savedInventories.put(uuid, player.getInventory().getContents());
        player.getInventory().clear();

        JailRegion jail = getJail(jailName);
        Location center = new Location(
                jail.pos1.getWorld(),
                (jail.pos1.getX() + jail.pos2.getX()) / 2,
                (jail.pos1.getY() + jail.pos2.getY()) / 2,
                (jail.pos1.getZ() + jail.pos2.getZ()) / 2
        );
        player.teleport(center);

        JailedPlayer jp = new JailedPlayer(uuid, jailName, System.currentTimeMillis() + duration, reason);
        jailedPlayers.put(uuid, jp);

        SoundUtils.playJailSound(player);
        ParticleUtils.spawnJailParticles(player);
        TitleUtils.sendJailTitle(player, jp.getFormattedTime());
        player.sendMessage(MessageUtils.colorize("&c&lYou are in jail for &6" + jp.getFormattedTime()));

        Bukkit.getScheduler().runTaskLater(StaffBulge.getInstance(), () -> releasePlayer(player), duration / 50);
        MessageUtils.sendConsoleMessage("&b[StaffBulge] &7" + player.getName() + " jailed in " + jailName);
    }

    public void releasePlayer(Player player) {
        if (player == null || !jailedPlayers.containsKey(player.getUniqueId())) return;

        UUID uuid = player.getUniqueId();
        jailedPlayers.remove(uuid);

        if (savedInventories.containsKey(uuid)) {
            player.getInventory().setContents(savedInventories.remove(uuid));
        }

        SoundUtils.playReleaseSound(player);
        ParticleUtils.spawnReleaseParticles(player);
        TitleUtils.sendReleaseTitle(player);
        player.sendMessage(MessageUtils.colorize("&a&lYou have been released from jail"));
        MessageUtils.sendConsoleMessage("&b[StaffBulge] &7" + player.getName() + " released from jail");
    }

    public boolean isJailed(Player player) {
        return player != null && jailedPlayers.containsKey(player.getUniqueId());
    }

    public JailedPlayer getJailedPlayer(Player player) {
        return jailedPlayers.get(player.getUniqueId());
    }

    public void releaseAll() {
        for (UUID uuid : new HashSet<>(jailedPlayers.keySet())) {
            Player p = Bukkit.getPlayer(uuid);
            if (p != null) releasePlayer(p);
        }
    }
}