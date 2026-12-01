package top.speedcubing.lib;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import top.speedcubing.lib.bukkit.LegacyBootstrap;
import top.speedcubing.lib.bukkit.handler.PacketPlayInHandler;

public class speedcubingLibBukkit extends JavaPlugin {
    public static final boolean is1_8_8 = Bukkit.getVersion().contains("(MC: 1.8.8)");
    public static final ScheduledExecutorService scheduledThreadPool = Executors.newScheduledThreadPool(5);

    public void onEnable() {
        Bukkit.getMessenger().registerOutgoingPluginChannel(this, "BungeeCord");
        Bukkit.getMessenger().registerOutgoingPluginChannel(this, PacketPlayInHandler.CHAT_DROP_CHANNEL);
        if (is1_8_8)
            LegacyBootstrap.enable(this);
    }
}
