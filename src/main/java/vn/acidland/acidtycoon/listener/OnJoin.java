package vn.acidland.acidtycoon.listener;

import java.sql.PreparedStatement;
import java.util.UUID;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import vn.acidland.acidtycoon.Core;
import vn.acidland.acidtycoon.Database.DatabaseManager;

public class OnJoin implements Listener {

    private final Core plugin;
    private final DatabaseManager db;

    public OnJoin(Core plugin, DatabaseManager db) {
        this.plugin = plugin;
        this.db = db;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        var player = event.getPlayer();
        UUID playerUuid = player.getUniqueId();

        String sql = "INSERT INTO generate_machine (playeruuid, machine_list, last_login, money_can_generated, buff_money) " +
                     "VALUES (?, ?, ?, ?, ?) " +
                     "ON CONFLICT(playeruuid) DO UPDATE SET " +
                     "machine_list = excluded.machine_list, " +
                     "last_login = excluded.last_login, " +
                     "money_can_generated = excluded.money_can_generated, " +
                     "buff_money = excluded.buff_money;";

        db.runWriteVoidAsync(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, playerUuid.toString());
                ps.setString(2, "");
                ps.setLong(3, System.currentTimeMillis());
                ps.setLong(4, 0L);
                ps.setInt(5, 1);
                ps.executeUpdate();
            }
        }).exceptionally(ex -> {
            plugin.getLogger().severe("loi: " + playerUuid);
            ex.printStackTrace();
            return null;
        });
    }
}