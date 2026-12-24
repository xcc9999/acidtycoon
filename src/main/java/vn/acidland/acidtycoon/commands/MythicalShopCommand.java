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

    @Default
    public void onShop(Player player) {
        ShopHolder holder = new ShopHolder();
        holder.inventory = Bukkit.createInventory(holder, 54, TITLE);
        player.openInventory(holder.inventory);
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