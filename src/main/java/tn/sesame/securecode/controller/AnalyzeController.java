package tn.sesame.securecode.controller;

import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import tn.sesame.securecode.model.Dtos.*;
import tn.sesame.securecode.service.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class AnalyzeController {
    private final SastAstService sastService;
    private final MlRiskPrioritizerService mlService;
    private final SecurityRagService ragService;
    private final IsolatedSandboxService sandboxService;

    public AnalyzeController(SastAstService s, MlRiskPrioritizerService m, SecurityRagService r, IsolatedSandboxService sb) {
        this.sastService = s;
        this.mlService = m;
        this.ragService = r;
        this.sandboxService = sb;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "ok", "framework", "Spring Boot 4.2.0", "java", "25");
    }

    @PostMapping("/analyze")
    public TraceableReport analyze(@Valid @RequestBody CodeSubmission submission) {
        List<SastFinding> findings = sastService.analyze(submission.language(), submission.sourceCode());
        List<MlRiskScore> scores = mlService.prioritize(findings);
        List<RagCitation> cites = findings.isEmpty() ? List.of() : ragService.retrieve(findings.getFirst().cweId());
        ValidationResult val = sandboxService.validate(submission.sourceCode(), 1);
        String status = findings.isEmpty() ? "CLEAN_NO_FINDINGS" : (val.allPassed() ? "VERIFIED_BY_SANDBOX" : "REQUIRES_REMEDIATION");
        return new TraceableReport(UUID.randomUUID().toString(), submission.projectName(), submission.language(), findings, scores, cites, List.of(val), status);
    }
}
