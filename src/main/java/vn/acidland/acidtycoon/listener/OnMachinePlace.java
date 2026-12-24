
package vn.acidland.acidtycoon.listener;

import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.Location;

import vn.acidland.acidtycoon.Core;
import vn.acidland.acidtycoon.Database.DatabaseManager;
import vn.acidland.acidtycoon.utils.U;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.UUID;

public class OnMachinePlace implements Listener {

    private final Core plugin;
    private final DatabaseManager db;
    private final NamespacedKey electricedKey;

    public OnMachinePlace(Core plugin, DatabaseManager db) {
        this.plugin = plugin;
        this.db = db;
        this.electricedKey = new NamespacedKey(plugin, "electriced");
    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {
        var player = event.getPlayer();
        UUID playerUuid = player.getUniqueId();

        ItemStack item = event.getItemInHand();
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        Location machineLoc = event.getBlock().getLocation();
        PersistentDataContainer pdc = meta.getPersistentDataContainer();

        String type = pdc.get(
            new NamespacedKey(plugin, "type"),
            PersistentDataType.STRING
        );

        int money_generated = pdc.getOrDefault(
            new NamespacedKey(plugin, "money_generated"),
            PersistentDataType.INTEGER,
            0
        );

        if (!"gen-money".equals(type)) return;

        String uuid = playerUuid.toString();

        String machineLocStr = machineLoc.getWorld().getName() + "_" +
                machineLoc.getBlockX() + "_" +
                machineLoc.getBlockY() + "_" +
                machineLoc.getBlockZ();

        String sql = "UPDATE generate_machine " +
                "SET machine_list = TRIM(machine_list || ',' || ?, ','), " +
                "money_can_generated = money_can_generated + ? " +
                "WHERE playeruuid = ?";

        db.runWriteAsync(conn -> {
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, machineLocStr);
                ps.setInt(2, money_generated);
                ps.setString(3, uuid);

                int updated = ps.executeUpdate();

                if (updated == 0) {
                    throw new IllegalStateException(
                        "Không tìm thấy dữ liệu người chơi: " + uuid
                    );
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(
                    "SELECT money_can_generated FROM generate_machine WHERE playeruuid = ?")) {

                ps.setString(1, uuid);

                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? rs.getInt("money_can_generated") : 0;
                }
            }
        }).thenAccept(totalMoney -> {
            U.setMoneyCache(uuid, totalMoney);

            plugin.getLogger().info(
                "Money updated: " + uuid + " = " + totalMoney
            );
        }).exceptionally(ex -> {
            plugin.getLogger().severe(
                "Không thể cập nhật tiền máy tạo: " + uuid
            );
            ex.printStackTrace();
            return null;
        });

        player.sendMessage("§e[DEBUG] type=" + type +
                ", money=" + money_generated +
                ", loc=" + machineLocStr);
    }
}
