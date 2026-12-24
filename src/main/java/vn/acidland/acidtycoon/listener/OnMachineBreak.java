package vn.acidland.acidtycoon.listener;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;

import vn.acidland.acidtycoon.Database.DatabaseManager;
import vn.acidland.acidtycoon.commands.GiveGeneratorItem;
import vn.acidland.acidtycoon.utils.U;

public class OnMachineBreak implements Listener {

    private record Result(String owner, int lvl, int total, boolean allowed) {}

    private final DatabaseManager db;
    private final GiveGeneratorItem items;

    public OnMachineBreak(DatabaseManager db, GiveGeneratorItem items) {
        this.db = db;
        this.items = items;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        Block block = event.getBlock();
        if (block.getType() != Material.OBSERVER) return;

        Player player = event.getPlayer();
        String uuid = player.getUniqueId().toString();
        boolean admin = player.hasPermission("acidland.admin");
        String key = block.getWorld().getName() + "_" + block.getX() + "_"
                + block.getY() + "_" + block.getZ() + "=";

        Result result;
        try {
            // join() để chạy sau các lệnh ghi đang chờ và biết kết quả ngay
            result = db.runWriteAsync(conn -> {
                String owner;
                String list;
                int money;
                try (PreparedStatement ps = conn.prepareStatement(
                        "SELECT playeruuid, machine_list, money_can_generated FROM generate_machine " +
                        "WHERE instr(',' || machine_list, ',' || ?) > 0")) {
                    ps.setString(1, key);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) return null;
                        owner = rs.getString(1);
                        list = rs.getString(2);
                        money = rs.getInt(3);
                    }
                }

                List<String> machines = new ArrayList<>(Arrays.asList(list.split(",")));
                String entry = machines.stream().filter(s -> s.startsWith(key)).findFirst().orElseThrow();
                int lvl = Integer.parseInt(entry.substring(key.length()));

                if (!owner.equals(uuid) && !admin) return new Result(owner, lvl, money, false);

                machines.remove(entry);
                int total = Math.max(0, money - U.lvl_calc(lvl, 2));
                try (PreparedStatement ps = conn.prepareStatement(
                        "UPDATE generate_machine SET machine_list = ?, money_can_generated = ? " +
                        "WHERE playeruuid = ?")) {
                    ps.setString(1, String.join(",", machines));
                    ps.setInt(2, total);
                    ps.setString(3, owner);
                    ps.executeUpdate();
                }
                return new Result(owner, lvl, total, true);
            }).join();
        } catch (RuntimeException e) {
            e.printStackTrace();
            event.setCancelled(true);
            player.sendMessage("§cLỗi database, chưa gỡ được máy.");
            return;
        }

        if (result == null) return; // observer thường
        if (!result.allowed()) {
            event.setCancelled(true);
            player.sendMessage("§cĐây không phải máy của bạn.");
            return;
        }

        U.setMoneyCache(result.owner(), result.total());
        event.setDropItems(false);
        player.getInventory().addItem(items.createGeneratorItem(1, result.lvl()))
                .values()
                .forEach(left -> block.getWorld().dropItemNaturally(block.getLocation(), left));
    }
}