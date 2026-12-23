package vn.acidland.acidtycoon;

import org.bukkit.plugin.java.JavaPlugin;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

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
		
        Connection connection = db.getConnection();
        Statement stmt = connection.createStatement();
        
        // hihi
        // tao table machine
        stmt.execute(
        		"CREATE TABLE IF NOT EXISTS generate_machine (" +
        		"playeruuid TEXT NOT NULL"+
        				"machine_list SET('0') NOT NULL DEFAULT ''"+
        		"last_login NOT NULL INT"+
        				"money_can_generated NOT NULL BIGINT"+
        		"buff_money NOT NULL INT"+
        				");"
        		
        		);
        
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
