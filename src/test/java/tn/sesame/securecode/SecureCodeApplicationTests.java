package tn.sesame.securecode;

import org.junit.jupiter.api.Test;
import tn.sesame.securecode.service.IsolatedSandboxService;
import tn.sesame.securecode.service.SastAstService;
import static org.junit.jupiter.api.Assertions.*;

class SecureCodeApplicationTests {
    @Test
    void detectsSqlInjectionAndBuildsHardenedSandboxCommand() {
        var findings = new SastAstService().analyze("java", "stmt.executeQuery(\"SELECT * FROM users WHERE u=\" + u);");
        assertFalse(findings.isEmpty());
        assertEquals("CWE-89", findings.getFirst().cweId());
        var cmd = new IsolatedSandboxService().buildDockerCommand("eclipse-temurin:25-jre-jammy", "/tmp", java.util.List.of("java"));
        assertTrue(cmd.contains("--network=none"));
        assertTrue(cmd.contains("--cap-drop=ALL"));
    }
}
