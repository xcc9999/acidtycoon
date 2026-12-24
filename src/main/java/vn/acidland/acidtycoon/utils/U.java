package vn.acidland.acidtycoon.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.md_5.bungee.api.ChatColor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import vn.acidland.acidtycoon.Database.DatabaseManager;
import java.util.concurrent.CompletableFuture;


public final class U {

    private static final Pattern HEX_PATTERN = Pattern.compile("<#([A-Fa-f0-9]{6})>");

    private U() {
    }
    private static final Map<String, Integer> moneyCache =
            new ConcurrentHashMap<>();

    public static int getMoneyCache(String uuid) {
        return moneyCache.getOrDefault(uuid, 0);
    }
    public static void clearMoneyCache() {
        moneyCache.clear(); 
    }
    public static void setMoneyCache(String uuid, int money) {
        moneyCache.put(uuid, money);
    }

    public static void removeMoneyCache(String uuid) {
        moneyCache.remove(uuid);
    }
    public static boolean hasMoneyCache(String uuid) {
        return moneyCache.containsKey(uuid);
    }
    public static CompletableFuture<Integer> loadMoneyAsync(
            DatabaseManager db, String playerUuid) {

        return db.runReadAsync(conn -> {
            String sql = "SELECT money_can_generated FROM generate_machine WHERE playeruuid = ?";

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, playerUuid);

                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next()
                            ? rs.getInt("money_can_generated")
                            : 0;
                }
            }
        }).thenApply(money -> {
            moneyCache.put(playerUuid, money);
            return money;
        });
    }
    public static int getMoneyCanGenerated(DatabaseManager db, String playerUuid) {
        return moneyCache.computeIfAbsent(playerUuid, uuid -> {
            String sql = "SELECT money_can_generated FROM generate_machine WHERE playeruuid = ?";

            try (Connection conn = db.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setString(1, uuid);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("money_can_generated");
                    }
                }

            } catch (SQLException e) {
                e.printStackTrace();
            }

            return 0;
        });
    }
    public static String format(String message) {
        if (message == null) {
            return null;
        }
        Matcher matcher = HEX_PATTERN.matcher(message);
        StringBuffer buffer = new StringBuffer();
        while (matcher.find()) {
            ChatColor hexColor = ChatColor.of("#" + matcher.group(1));
            matcher.appendReplacement(buffer, Matcher.quoteReplacement(hexColor.toString()));
        }
        matcher.appendTail(buffer);
        return ChatColor.translateAlternateColorCodes('&', buffer.toString());
    }
    public static String numf(double size) {
    	  String finalQ = "";
    	  for (String q: new String[] {"k", "m", "b", "t", "qa", "qi", "sx", "sp", "oc", "no", "dc"}) {
    	    if (size < 1000) break;
    	    finalQ = q;
    	    size /= 1000;
    	  }
    	  return size + finalQ;
    	}
    // n = lvl, m = money generated
    public static Integer lvl_calc(double n, int m) {
        return (int) (n * m * 1.5);
    }
}