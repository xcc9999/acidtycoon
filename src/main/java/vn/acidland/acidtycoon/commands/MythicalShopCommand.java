package vn.acidland.acidtycoon.commands;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.Default;
import net.md_5.bungee.api.ChatColor;

@CommandAlias("mythicalshop")
public class MythicalShopCommand extends BaseCommand implements Listener {

    private static final Pattern HEX = Pattern.compile("<(#[0-9A-Fa-f]{6})>");

    private static final String TITLE = color(
            "<#06B02A>&lᴡ<#07AF1F>&lᴏ<#08AE15>&lʀ<#08AD0A>&lʟ<#09AC00>&lᴅ 1 "
            + "<#09AC00>&lᴍ<#08AD0A>&lʏ<#08AE15>&lᴛ<#07AF1F>&lʜ<#06B02A>&lɪ"
            + "<#05B134>&lᴄ<#05B23F>&lᴀ<#04B349>&lʟ <#02B55E>&lѕ<#02B668>&lʜ"
            + "<#01B773>&lᴏ<#00B87D>&lᴘ");

    // Danh dau GUI cua shop de nhan ra khi click
    private static class ShopHolder implements InventoryHolder {
        private Inventory inventory;

        @Override
        public Inventory getInventory() {
            return inventory;
        }
    }

    private static String color(String text) {
        Matcher m = HEX.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            m.appendReplacement(sb, ChatColor.of(m.group(1)).toString());
        }
        m.appendTail(sb);
        return ChatColor.translateAlternateColorCodes('&', sb.toString());
    }
    private static ItemStack createItem(Material material, String name, List<String> lore) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            if (name != null) meta.setDisplayName(color(name));
            if (lore != null) meta.setLore(lore.stream().map(MythicalShopCommand::color).toList());
            item.setItemMeta(meta);
        }
        return item;
    }
    @Default
    public void onShop(Player player) {
    	ShopHolder holder = new ShopHolder();
        Inventory inv = Bukkit.createInventory(holder, 54, TITLE);
        holder.inventory = inv;

        inv.setItem(10, createItem(Material.DIAMOND, "&bMythical Diamond", List.of("&7Gia: &a$1,000", "&eClick de mua")));
        inv.addItem(createItem(Material.EMERALD, "&aMythical Emerald", List.of("&7Gia: &a$2,500")));

        ItemStack filler = createItem(Material.GRAY_STAINED_GLASS_PANE, " ", null);
        for (int i = 0; i < inv.getSize(); i++) {
            if (inv.getItem(i) == null) inv.setItem(i, filler);
        }

        player.openInventory(inv);
    }

    @EventHandler
    public void onClick(InventoryClickEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof ShopHolder) {
            event.setCancelled(true);
        }
    }

    @EventHandler
    public void onDrag(InventoryDragEvent event) {
        if (event.getView().getTopInventory().getHolder() instanceof ShopHolder) {
            event.setCancelled(true);
        }
    }
}