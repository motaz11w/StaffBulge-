package com.staffbulge;

import com.staffbulge.commands.JailCommand;
import com.staffbulge.listeners.JailListener;
import com.staffbulge.managers.JailManager;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;

public class StaffBulge extends JavaPlugin {

    private static StaffBulge instance;
    private JailManager jailManager;

    @Override
    public void onEnable() {
        instance = this;

        saveDefaultConfig();

        jailManager = new JailManager();

        getCommand("jail").setExecutor(new JailCommand(jailManager));
        getCommand("jailset").setExecutor(new JailSetCommand(jailManager));
        getCommand("sendtojail").setExecutor(new SendToJailCommand(jailManager));
        getCommand("unjail").setExecutor(new UnjailCommand(jailManager));

        Bukkit.getPluginManager().registerEvents(new JailListener(jailManager), this);

        getLogger().info("StaffBulge v" + getDescription().getVersion() + " enabled.");
    }

    @Override
    public void onDisable() {
        if (jailManager != null) {
            jailManager.releaseAll();
        }
        getLogger().info("StaffBulge disabled.");
    }

    public static StaffBulge getInstance() {
        return instance;
    }

    public JailManager getJailManager() {
        return jailManager;
    }
}