package vn.acidland.acidtycoon.utils;

import org.bukkit.block.Block;
import org.bukkit.entity.Display;
import org.bukkit.entity.Entity;
import org.bukkit.entity.TextDisplay;

public class MachineHologram {

    private static String tag(Block b) {
        return "acid_holo_" + b.getX() + "_" + b.getY() + "_" + b.getZ();
    }

    public static void spawn(Block b, int money) {
        remove(b);

        b.getWorld().spawn(b.getLocation().add(0.5, 1.3, 0.5), TextDisplay.class, display -> {
            display.setText("§a+" + U.numf(money) + "$/s");
            display.setBillboard(Display.Billboard.CENTER);
            display.addScoreboardTag(tag(b));
        });
    }

    public static void remove(Block b) {
        String tag = tag(b);
        for (Entity e : b.getChunk().getEntities()) {
            if (e instanceof TextDisplay && e.getScoreboardTags().contains(tag)) {
                e.remove();
            }
        }
    }
}