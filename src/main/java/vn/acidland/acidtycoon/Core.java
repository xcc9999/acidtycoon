package vn.acidland.acidtycoon;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

import org.bukkit.plugin.java.JavaPlugin;

import vn.acidland.acidtycoon.Database.DatabaseManager;

public class Core extends JavaPlugin {
	private DatabaseManager db;

	@Override
	public void onEnable() {
		if (!getDataFolder().exists()) {
			getDataFolder().mkdirs();
		}

		db = new DatabaseManager();
		db.connect(getDataFolder().toPath().resolve("database.db"));

		try {
		    Connection connection = db.getConnection();
		    try (Statement stmt = connection.createStatement()) {
		        stmt.execute(
		                "CREATE TABLE IF NOT EXISTS generate_machine (" +
		                        "playeruuid TEXT NOT NULL, " +
		                        "machine_list TEXT NOT NULL DEFAULT '', " +
		                        "last_login INTEGER NOT NULL, " +
		                        "money_can_generated BIGINT NOT NULL, " +
		                        "buff_money INTEGER NOT NULL" +
		                        ");"
		        );
		    }
		} catch (SQLException e) {
		    e.printStackTrace();
		}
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