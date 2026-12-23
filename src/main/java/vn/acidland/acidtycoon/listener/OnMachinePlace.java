package vn.acidland.acidtycoon.listener;

import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import vn.acidland.acidtycoon.Core;
import vn.acidland.acidtycoon.Database.DatabaseManager;
import org.bukkit.NamespacedKey;
import java.sql.PreparedStatement;
import org.bukkit.Location;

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
        
        String machineUniqueID = UUID.randomUUID().toString();

        ItemStack item = event.getItemInHand();
        ItemMeta meta = item.getItemMeta();

        if (meta == null) return;
        
        Location machineLoc = event.getBlock().getLocation();
        
        PersistentDataContainer pdc = meta.getPersistentDataContainer();
        String type = pdc.get(new NamespacedKey(plugin, "type"), PersistentDataType.STRING);
        boolean isGenMoney = "gen-money".equals(type);
        
        if (isGenMoney) {
        	String sql = "UPDATE generate_machine " +
                    "SET machine_list = TRIM(machine_list || ',' || ?, ',') " +
                    "WHERE playeruuid = ?;";

	       db.runWriteVoidAsync(conn -> {
	           try (PreparedStatement ps = conn.prepareStatement(sql)) {
	               ps.setString(1, machineUniqueID+"_"+machineLoc.getWorld().getName()+"-"+machineLoc.getBlockX()+"-"+machineLoc.getBlockY()+"-"+machineLoc.getBlockZ());
	               ps.setString(2, playerUuid.toString());
	               ps.executeUpdate();
	           }
	       });
        }
    }
}