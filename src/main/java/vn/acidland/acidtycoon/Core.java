package vn.acidland.acidtycoon;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import org.bukkit.plugin.java.JavaPlugin;

import co.aikar.commands.BukkitCommandManager;
import vn.acidland.acidtycoon.Database.DatabaseManager;
import vn.acidland.acidtycoon.commands.GiveGeneratorItem;
import vn.acidland.acidtycoon.commands.ResetCommand;
import vn.acidland.acidtycoon.commands.MythicalShopCommand;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import vn.acidland.acidtycoon.listener.OnJoin;
import vn.acidland.acidtycoon.listener.OnMachinePlace;
import vn.acidland.acidtycoon.listener.OnMachineBreak;

import vn.acidland.acidtycoon.utils.U;
import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.plugin.RegisteredServiceProvider;

public class Core extends JavaPlugin {
	private DatabaseManager db;
	private BukkitCommandManager BukkitCommandManager;
	private Economy economy;

	@Override
	public void onEnable() {
		RegisteredServiceProvider<Economy> rsp =
		        getServer().getServicesManager().getRegistration(Economy.class);
		if (rsp == null) {
		    getLogger().severe("Khong tim thay Vault economy!");
		    getServer().getPluginManager().disablePlugin(this);
		    return;
		}
		economy = rsp.getProvider();
		
		if (!getDataFolder().exists()) {
			getDataFolder().mkdirs();
		}

		db = new DatabaseManager();
		try {
			db.connect(getDataFolder().toPath().resolve("database.db"));
		} catch (IOException e) {
			getLogger().severe("loi database pp sv");
			e.printStackTrace();
			getServer().getPluginManager().disablePlugin(this);
			return;
		}

		try (Connection connection = db.getConnection();
		     Statement stmt = connection.createStatement()) {
			stmt.execute(
					"CREATE TABLE IF NOT EXISTS generate_machine (" +
							"playeruuid TEXT PRIMARY KEY, " +
							"machine_list TEXT NOT NULL DEFAULT '', " +
							"last_login INTEGER NOT NULL, " +
							"money_can_generated INTEGER NOT NULL DEFAULT 0, " +
							"buff_money INTEGER NOT NULL DEFAULT 0," +
							"max_machine INTEGER NOT NULL DEFAULT 6" +
							");"
			);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		
		BukkitCommandManager manager = new BukkitCommandManager(this);
		GiveGeneratorItem give = new GiveGeneratorItem(this, db);
		MythicalShopCommand shop = new MythicalShopCommand();
		
		manager.registerCommand(give);
		manager.registerCommand(new ResetCommand(db, economy));
		manager.registerCommand(shop);
		
		getServer().getPluginManager().registerEvents(new OnMachinePlace(this, db), this);
		getServer().getPluginManager().registerEvents(new OnJoin(this, db), this);
		getServer().getPluginManager().registerEvents(new OnMachineBreak(db, give), this);
		getServer().getPluginManager().registerEvents(shop, this);
		
		System.out.println("--- acidtycoon <enabled> ---");
		System.out.println(" - repo: https://github.com/xcc9999/acidtycoon");
		System.out.println(" - tml nao bm 0 quen dung pl cua bo thi di chet cmm di");
		System.out.println("------------------");
		
		

		java.util.Map<java.util.UUID, Long> pending = new java.util.HashMap<>();

		new BukkitRunnable() {
		    @Override
		    public void run() {
		        for (Player p : Bukkit.getOnlinePlayers()) {
		            int rate = U.getMoneyCache(p.getUniqueId().toString());

		            if (rate > 0) {
		                EconomyResponse res = economy.depositPlayer(p, rate);
		                if (!res.transactionSuccess()) {
		                    getLogger().warning("Cong tien loi cho " + p.getName() + ": " + res.errorMessage);
		                    continue;
		                }
		            }

		            p.spigot().sendMessage(
		                    net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
		                    net.md_5.bungee.api.chat.TextComponent.fromLegacyText(
		                            "§a+" + U.numf(rate) + "$/s"));
		        }
		    }
		}.runTaskTimer(this, 20L, 20L);

		
	}

	@Override
	public void onDisable() {
		try {
			if (db != null) {
				Connection connection = db.getConnection();
				if (connection != null && !connection.isClosed()) {
					connection.close();
				}
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}

		System.out.println("--- acidtycoon <disabled> ---");
		System.out.println(" - repo: https://github.com/xcc9999/acidtycoon");
		System.out.println(" - tml nao bm 0 quen dung pl cua bo thi di chet cmm di");
		System.out.println("------------------");
	}
}