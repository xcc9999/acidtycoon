package vn.acidland.acidtycoon.listener;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.Material;
import org.bukkit.block.BlockFace;
import org.bukkit.block.data.Levelled;

import vn.acidland.acidtycoon.Core;
import vn.acidland.acidtycoon.Database.DatabaseManager;
import vn.acidland.acidtycoon.utils.U;

public class OnMachinePlace implements Listener {

    private record Result(boolean placed, int count, int max, int total) {}

    private final Core plugin;
    private final DatabaseManager db;

    public OnMachinePlace(Core plugin, DatabaseManager db) {
        this.plugin = plugin;
        this.db = db;
    }
    private boolean nearWater(Block block) {
        for (int x = -1; x <= 1; x++) {
            for (int y = -1; y <= 1; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (block.getRelative(x, y, z).getType() == Material.WATER) {
                        return true;
                    }
                }
            }
        }
        return false;
    }
    private boolean isValidLocation(Block block) {
        if (block.getType() == Material.WATER) {
            return false;
        }
        if (block.getRelative(BlockFace.UP).getType() == Material.WATER) {
            return false;
        }
        if (!nearWater(block)) {
            return false;
        }
        Block below = block.getRelative(BlockFace.DOWN);

        if (below.getType().isAir() || below.isLiquid()) {
            return false;
        }

        return true;
    }
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockPlace(BlockPlaceEvent event) {
        ItemMeta meta = event.getItemInHand().getItemMeta();
        if (meta == null) return;

        var pdc = meta.getPersistentDataContainer();
        if (!"gen-money".equals(pdc.get(new NamespacedKey(plugin, "type"), PersistentDataType.STRING))) return;

        int lvl = pdc.getOrDefault(new NamespacedKey(plugin, "lvl"), PersistentDataType.INTEGER, 1);
        int money = U.lvl_calc(lvl, 2);

        Player player = event.getPlayer();
        String uuid = player.getUniqueId().toString();
        Block b = event.getBlock();
        if (!isValidLocation(b)) {
            event.setCancelled(true);
            player.sendMessage("§cdat o cho bth di tml!");
            return;
        }
        String entry = b.getWorld().getName() + "_" + b.getX() + "_" + b.getY() + "_" + b.getZ() + "=" + lvl;

        Result result;
        try {
            result = db.runWriteAsync(conn -> {
                String list = "";
                int max = 6;
                int total = 0;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT machine_list, max_machine, money_can_generated " +
                        "FROM generate_machine WHERE playeruuid = ?")) {
                    ps.setString(1, uuid);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            list = rs.getString(1);
                            max = rs.getInt(2);
                            total = rs.getInt(3);
                        }
                    }
                }

                int count = list.isEmpty() ? 0 : list.split(",").length;
                if (count >= max) return new Result(false, count, max, total);

                try (PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO generate_machine " +
                        "(playeruuid, machine_list, last_login, money_can_generated) VALUES (?, ?, ?, ?) " +
                        "ON CONFLICT(playeruuid) DO UPDATE SET " +
                        "machine_list = TRIM(machine_list || ',' || excluded.machine_list, ','), " +
                        "money_can_generated = money_can_generated + excluded.money_can_generated")) {
                    ps.setString(1, uuid);
                    ps.setString(2, entry);
                    ps.setLong(3, System.currentTimeMillis());
                    ps.setInt(4, money);
                    ps.executeUpdate();
                }
                return new Result(true, count + 1, max, total + money);
            }).join();
        } catch (RuntimeException e) {
            e.printStackTrace();
            event.setCancelled(true);
            return;
        }

        if (!result.placed()) {
            event.setCancelled(true);
            player.sendMessage("§cfull " + result.count() + "/" + result.max() + " máy");
            return;
        }

        U.setMoneyCache(uuid, result.total());
        vn.acidland.acidtycoon.utils.MachineHologram.spawn(b, money);
        player.sendMessage("§ako bi loi eze z (" + result.count() + "/" + result.max() + ").");
    }
}