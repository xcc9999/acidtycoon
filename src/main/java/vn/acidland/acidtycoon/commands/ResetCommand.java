package vn.acidland.acidtycoon.commands;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import co.aikar.commands.BaseCommand;
import co.aikar.commands.annotation.CommandAlias;
import co.aikar.commands.annotation.CommandPermission;
import co.aikar.commands.annotation.Description;
import co.aikar.commands.annotation.Optional;
import co.aikar.commands.annotation.Subcommand;
import net.milkbowl.vault.economy.Economy;
import vn.acidland.acidtycoon.Database.DatabaseManager;
import vn.acidland.acidtycoon.utils.U;

@CommandAlias("acidtycoon|at")
public class ResetCommand extends BaseCommand {
    private final DatabaseManager db;
    private final Economy economy;

    public ResetCommand(DatabaseManager db, Economy economy) {
        this.db = db;
        this.economy = economy;
    }

    @Subcommand("resetall")
    @CommandPermission("acidtycoon.admin.reset")
    @Description("Reset toan bo du lieu")
    public void onResetAll(CommandSender sender, @Optional String confirm) {
        if (!"confirm".equalsIgnoreCase(confirm)) {
            sender.sendMessage("§cLenh nay xoa TOAN BO du lieu va tien. Go: /at resetall confirm");
            return;
        }

        try (Connection connection = db.getConnection();
             Statement stmt = connection.createStatement()) {

            List<UUID> players = new ArrayList<>();
            try (ResultSet rs = stmt.executeQuery("SELECT playeruuid FROM generate_machine")) {
                while (rs.next()) {
                    players.add(UUID.fromString(rs.getString("playeruuid")));
                }
            }

            int failed = 0;
            for (UUID uuid : players) {
                OfflinePlayer target = Bukkit.getOfflinePlayer(uuid);
                double balance = economy.getBalance(target);
                if (balance > 0 && !economy.withdrawPlayer(target, balance).transactionSuccess()) {
                    failed++;
                    Bukkit.getLogger().warning("Khong reset duoc tien cua " + uuid);
                }
            }

            stmt.executeUpdate("DELETE FROM generate_machine");
            U.clearMoneyCache();

            for (Player p : Bukkit.getOnlinePlayers()) {
                p.kickPlayer("§eServer vua reset du lieu, hay vao lai!");
            }

            sender.sendMessage("§aDa reset " + players.size() + " nguoi choi, loi tien: " + failed);
        } catch (SQLException e) {
            sender.sendMessage("§cReset that bai, xem console.");
            e.printStackTrace();
        }
    }
}