package vn.acidland.acidtycoon;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import org.bukkit.plugin.java.JavaPlugin;

import co.aikar.commands.BukkitCommandManager;
import vn.acidland.acidtycoon.Database.DatabaseManager;
import vn.acidland.acidtycoon.commands.GiveGeneratorItem;

import vn.acidland.acidtycoon.listener.OnJoin;

import vn.acidland.acidtycoon.listener.OnMachinePlace;

public class Core extends JavaPlugin {
	private DatabaseManager db;
	private BukkitCommandManager BukkitCommandManager;

	@Override
	public void onEnable() {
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
							"buff_money INTEGER NOT NULL DEFAULT 0" +
							");"
			);
		} catch (SQLException e) {
			e.printStackTrace();
		}
		BukkitCommandManager manager = new BukkitCommandManager(this);
		manager.registerCommand(new GiveGeneratorItem(this, db));
		
		getServer().getPluginManager().registerEvents(new OnMachinePlace(this, db), this);
		getServer().getPluginManager().registerEvents(new OnJoin(this, db), this);
		
		System.out.println("--- acidtycoon <enabled> ---");
		System.out.println(" - repo: https://github.com/xcc9999/acidtycoon");
		System.out.println(" - tml nao bm 0 quen dung pl cua bo thi di chet cmm di");
		System.out.println("------------------");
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