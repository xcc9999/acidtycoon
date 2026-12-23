package vn.acidland.acidtycoon.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.md_5.bungee.api.ChatColor;

public final class U {

    private static final Pattern HEX_PATTERN = Pattern.compile("<#([A-Fa-f0-9]{6})>");

    private U() {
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