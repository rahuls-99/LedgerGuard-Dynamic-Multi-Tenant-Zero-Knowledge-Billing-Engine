package com.ledgerguard.perf;

import javax.sql.DataSource;
import java.io.File;
import java.lang.management.ManagementFactory;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Map;

public class PerfEnvironmentCollector {

    public Map<String, String> collect(DataSource dataSource) {
        Map<String, String> env = new LinkedHashMap<>();
        env.put("javaVersion", System.getProperty("java.version"));
        env.put("javaVendor", System.getProperty("java.vendor"));
        env.put("osName", System.getProperty("os.name") + " " + System.getProperty("os.version"));
        env.put("availableProcessors", String.valueOf(Runtime.getRuntime().availableProcessors()));
        long totalMemMb = ManagementFactory.getOperatingSystemMXBean() instanceof com.sun.management.OperatingSystemMXBean osBean
                ? osBean.getTotalMemorySize() / (1024 * 1024)
                : -1L;
        env.put("totalSystemRamMb", String.valueOf(totalMemMb));
        env.put("runningInDocker", String.valueOf(new File("/.dockerenv").exists()));

        try (Connection conn = dataSource.getConnection(); Statement st = conn.createStatement()) {
            env.put("mysqlVersion", querySingle(st, "SELECT @@version"));
            env.put("innodbBufferPoolSize", querySingle(st, "SELECT @@innodb_buffer_pool_size"));
            env.put("innodbFlushLogAtTrxCommit", querySingle(st, "SELECT @@innodb_flush_log_at_trx_commit"));
            env.put("innodbLockWaitTimeout", querySingle(st, "SELECT @@innodb_lock_wait_timeout"));
        } catch (Exception ex) {
            env.put("dbEnvError", ex.getMessage());
        }
        return env;
    }

    private String querySingle(Statement st, String sql) {
        try (ResultSet rs = st.executeQuery(sql)) {
            return rs.next() ? rs.getString(1) : "N/A";
        } catch (Exception e) {
            return "N/A (" + e.getMessage() + ")";
        }
    }
}