package com.ledgerguard.security.signing;
import org.junit.jupiter.api.Test;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertTrue;
class KeyFilesPolicyTest {
    @Test
    void noKeyMaterialTrackedOutsideTestKeysFolder() throws Exception {
        Process pb = new ProcessBuilder("git", "ls-files")
                .directory(new java.io.File(".."))
                .start();
        List<String> violations = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(pb.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String lower = line.toLowerCase();
                boolean isKeyFile = lower.endsWith(".pem")
                        || lower.endsWith(".key")
                        || lower.endsWith(".p12")
                        || lower.endsWith(".pfx")
                        || lower.endsWith(".jks");
                if (isKeyFile && !lower.startsWith("docs/contracts/security/test-keys/")) {
                    violations.add(line);
                }
            }
        }
        int exitCode = pb.waitFor();
        if (exitCode == 0) {
            assertTrue(violations.isEmpty(), "Tracked key files outside test-keys: " + violations);
        }
    }
}