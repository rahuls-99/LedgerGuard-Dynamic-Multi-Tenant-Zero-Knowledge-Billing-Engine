package com.ledgerguard.security.attack;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.extension.AfterAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public class SecurityReportExtension implements AfterAllCallback {

    public record FindingRecord(
            String attackId,
            String description,
            String expected,
            String actual,
            String status,
            String traceId,
            String evidence
    ) {
    }

    private static final List<FindingRecord> RECORDS = new CopyOnWriteArrayList<>();

    public static void record(
            String attackId,
            String description,
            String expected,
            String actual,
            boolean passed,
            String traceId,
            String evidence
    ) {
        RECORDS.add(new FindingRecord(
                attackId,
                description,
                expected,
                actual,
                passed ? "PASS" : "FAIL",
                traceId == null ? "none" : traceId,
                evidence == null ? "" : evidence.replace("|", "\\|")
        ));
    }

    @Override
    public void afterAll(ExtensionContext context) throws IOException {
        Path reportPath = Paths.get("docs", "SECURITY_TEST_REPORT.md");
        Files.createDirectories(reportPath.getParent());
        StringBuilder sb = new StringBuilder();
        sb.append("# Day 26 Security Attack Test Report\n\n");
        sb.append("| Attack ID | Description | Expected | Actual | Result | Trace ID | Evidence |\n");
        sb.append("|---|---|---|---|---|---|---|\n");
        for (FindingRecord r : RECORDS) {
            sb.append("| ").append(r.attackId())
                    .append(" | ").append(r.description())
                    .append(" | ").append(r.expected())
                    .append(" | ").append(r.actual())
                    .append(" | ").append(r.status())
                    .append(" | ").append(r.traceId())
                    .append(" | ").append(r.evidence())
                    .append(" |\n");
        }
        Files.writeString(reportPath, sb.toString(), StandardCharsets.UTF_8);
    }
}