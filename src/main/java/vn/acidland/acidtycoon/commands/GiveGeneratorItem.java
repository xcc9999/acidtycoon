package vn.acidland.acidtycoon.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Syntax;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import vn.acidland.acidtycoon.Core;
import vn.acidland.acidtycoon.Database.DatabaseManager;
import vn.acidland.acidtycoon.utils.U;
import org.bukkit.NamespacedKey;
import java.util.List;
import java.util.Map;

@CommandAlias("givegen_money_item")
@CommandPermission("acidland.admin")
public class GiveGeneratorItem extends BaseCommand {

    private final Core plugin;
    private final DatabaseManager db;

    public GiveGeneratorItem(Core plugin, DatabaseManager db) {
        this.plugin = plugin;
        this.db = db;
    }

    @Default
    @CommandCompletion("@players")
    @Syntax("<player> [amount] [lvl]")
    public void onGive(CommandSender sender, OnlinePlayer target, @Default("1") int amount, @Default("1") int lvl) {
        Player player = target.getPlayer();
        ItemStack item = createGeneratorItem(Math.max(1, amount), lvl);
        Map<Integer, ItemStack> overflow = player.getInventory().addItem(item);
        overflow.values().forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
        sender.sendMessage(U.format("<#84FAB0>da give may cho &f" + player.getName()));
    }

    private ItemStack createGeneratorItem(int amount, int lvl) {
        ItemStack item = new ItemStack(Material.OBSERVER, amount);

        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(U.format("&r&8(&a$&8) &7○ <#05fc99>ᴍáʏ ʙắᴛ ᴄá &8[&eʟᴠʟ. " + U.numf(lvl) + "&8]"));
            meta.setLore(List.of(
                    U.format(""),
                    U.format("&8&l| &fĐặt cái máy gần nguồn nước"),
                    U.format("&8&l| &ftrong khoảng cách 1 block"),
                    U.format(""),
                    U.format("<#A8FF00>$ &7▶ &fMáy sản xuất <#A8FF00>" + U.numf(U.lvl_calc(lvl, 2)) + "$/s"),
                    U.format("&8[<#00E5FF>Chuột Trái&8] &fvào máy để gỡ máy!")
            ));

            var pdc = meta.getPersistentDataContainer();
            pdc.set(new NamespacedKey(plugin, "type"), PersistentDataType.STRING, "gen-money");
            pdc.set(new NamespacedKey(plugin, "lvl"), PersistentDataType.INTEGER, lvl);
            pdc.set(new NamespacedKey(plugin, "money_generated"), PersistentDataType.INTEGER, U.lvl_calc(lvl, 2));

            item.setItemMeta(meta);
        }

        return item;
    }
}