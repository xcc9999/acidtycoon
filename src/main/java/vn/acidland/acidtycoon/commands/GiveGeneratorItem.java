package vn.acidland.acidtycoon.commands;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandCompletion;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Default;
import co.aikar.commands.annotation.Syntax;
import co.aikar.commands.bukkit.contexts.OnlinePlayer;
import org.bukkit.Material;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import vn.acidland.acidtycoon.Core;
import vn.acidland.acidtycoon.Database.DatabaseManager;
import vn.acidland.acidtycoon.utils.C;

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
    @Syntax("<player> [amount]")
    public void onGive(CommandSender sender, OnlinePlayer target, @Default("1") int amount) {
        Player player = target.getPlayer();
        ItemStack item = createGeneratorItem(Math.max(1, amount));
        Map<Integer, ItemStack> overflow = player.getInventory().addItem(item);
        overflow.values().forEach(left -> player.getWorld().dropItemNaturally(player.getLocation(), left));
        sender.sendMessage(C.format("<#84FAB0>da give may cho &f" + player.getName()));
    }

    private ItemStack createGeneratorItem(int amount) {
        ItemStack item = new ItemStack(Material.OBSERVER, amount);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(C.format("&r&8(&a$&8) &7○ <#05fc99>ᴍáʏ ʙắᴛ ᴄá &8[&eʟᴠʟ. 999&8]"));
            meta.setLore(List.of(
            		C.format(""),
            		C.format("&8&l| &fĐặt cái máy gần nguồn nước"),
            		C.format("&8&l| &ftrong khoảng cách 1 block"),
            		C.format(""),
            		C.format("<#A8FF00>$ &7▶ &fMáy sản xuất <#A8FF00>999$/s"),
            		C.format("&8[<#00E5FF>Chuột Trái&8] &fvào máy để gỡ máy!")
            ));
            item.setItemMeta(meta);
        }
        return item;
    }
}