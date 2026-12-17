package tn.sesame.securecode.service;

import org.springframework.stereotype.Service;
import tn.sesame.securecode.model.Dtos.SastFinding;
import java.util.ArrayList;
import java.util.List;

@Service
public class SastAstService {
    public List<SastFinding> analyze(String language, String sourceCode) {
        // TODO(student): Integrate Tree-sitter + Semgrep / SpotBugs / ESLint
        List<SastFinding> findings = new ArrayList<>();
        String[] lines = sourceCode.split("\\R");
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i];
            if (line.contains("executeQuery(") || line.contains("cursor.execute(")) {
                findings.add(new SastFinding("F-" + (findings.size() + 1), "CWE-89", "Potential SQL Injection", i + 1, line.trim(), "CRITICAL", true));
            }
            if (line.contains("os.system(") || line.contains("Runtime.getRuntime().exec(")) {
                findings.add(new SastFinding("F-" + (findings.size() + 1), "CWE-78", "OS Command Injection", i + 1, line.trim(), "CRITICAL", true));
            }
            if (line.contains("innerHTML") || line.contains("eval(")) {
                findings.add(new SastFinding("F-" + (findings.size() + 1), "CWE-79", "XSS or Dynamic Code Evaluation", i + 1, line.trim(), "HIGH", true));
            }
        }
        return findings;
    }
}
