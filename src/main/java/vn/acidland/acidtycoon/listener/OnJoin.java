
package vn.acidland.acidtycoon.listener;

import java.sql.PreparedStatement;
import java.util.UUID;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

import vn.acidland.acidtycoon.Core;
import vn.acidland.acidtycoon.Database.DatabaseManager;
import vn.acidland.acidtycoon.utils.U;

public class OnJoin implements Listener {

    private final Core plugin;
    private final DatabaseManager db;

    public OnJoin(Core plugin, DatabaseManager db) {
        this.plugin = plugin;
        this.db = db;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        UUID playerUuid = event.getPlayer().getUniqueId();
        String uuid = playerUuid.toString();
        String sql = "INSERT INTO generate_machine " +
                "(playeruuid, last_login) " +
                "VALUES (?, ?) " +
                "ON CONFLICT(playeruuid) DO UPDATE SET " +
                "last_login = excluded.last_login";

        db.runWriteVoidAsync(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, uuid);
                ps.setLong(2, System.currentTimeMillis());
                ps.executeUpdate();
            }
        }).thenCompose(v -> {
            return U.loadMoneyAsync(db, uuid);
        }).exceptionally(ex -> {
            ex.printStackTrace();
            return null;
        });
    }
}
