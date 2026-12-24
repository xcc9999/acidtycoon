package vn.acidland.acidtycoon.Database;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Objects;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class DatabaseManager {

    private HikariDataSource dataSource;
    private ExecutorService writerExecutor;

    public synchronized void connect(Path dbFile) throws IOException {
        Objects.requireNonNull(dbFile, "dbFile");
        if (dataSource != null && !dataSource.isClosed()) {
            return;
        }

        Path parent = dbFile.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        HikariConfig config = new HikariConfig();
        config.setDriverClassName("org.sqlite.JDBC");
        config.setJdbcUrl("jdbc:sqlite:" + dbFile.toAbsolutePath());

        config.setPoolName("SQLitePool");
        config.setMaximumPoolSize(1);
        config.setMinimumIdle(1);
        config.setConnectionTimeout(30000);
        config.setConnectionInitSql(
                "PRAGMA journal_mode=WAL; " +
                "PRAGMA synchronous=NORMAL; " +
                "PRAGMA busy_timeout=5000; " +
                "PRAGMA foreign_keys=ON;"
        );

        this.dataSource = new HikariDataSource(config);
        this.writerExecutor = Executors.newSingleThreadExecutor(r -> {
            Thread t = new Thread(r, "AcidTycoon-SQLite-Writer");
            t.setDaemon(true);
            return t;
        });
    }

    public Connection getConnection() throws SQLException {
        HikariDataSource ds = this.dataSource;
        if (ds == null || ds.isClosed()) {
            throw new SQLException("DataSource chưa được khởi tạo hoặc đã đóng!");
        }
        return ds.getConnection();
    }


public <T> CompletableFuture<T> runWriteAsync(SqlTask<T> task) {
    ExecutorService exec = this.writerExecutor;

    if (exec == null || exec.isShutdown()) {
        return CompletableFuture.failedFuture(
            new IllegalStateException("Writer executor đã đóng!")
        );
    }

    return CompletableFuture.supplyAsync(() -> {
        try (Connection conn = getConnection()) {
            return task.execute(conn);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }, exec);
}

public <T> CompletableFuture<T> runReadAsync(SqlTask<T> task) {
    ExecutorService exec = this.writerExecutor;

    if (exec == null || exec.isShutdown()) {
        return CompletableFuture.failedFuture(
            new IllegalStateException("Database executor đã đóng!")
        );
    }

    return CompletableFuture.supplyAsync(() -> {
        try (Connection conn = getConnection()) {
            return task.execute(conn);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }, exec);
}


    public CompletableFuture<Void> runWriteVoidAsync(SqlVoidTask task) {
        return runWriteAsync(conn -> {
            task.execute(conn);
            return null;
        });
    }

    public synchronized void disconnect() {
        ExecutorService exec = this.writerExecutor;
        this.writerExecutor = null;

        if (exec != null) {
            exec.shutdown();

            try {
                if (!exec.awaitTermination(10, TimeUnit.SECONDS)) {
                    exec.shutdownNow();
                    exec.awaitTermination(5, TimeUnit.SECONDS);
                }
            } catch (InterruptedException e) {
                exec.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        HikariDataSource ds = this.dataSource;
        this.dataSource = null;

        if (ds != null && !ds.isClosed()) {
            ds.close();
        }
    }

    @FunctionalInterface
    public interface SqlTask<T> {
        T execute(Connection conn) throws SQLException;
    }

    @FunctionalInterface
    public interface SqlVoidTask {
        void execute(Connection conn) throws SQLException;
    }
}