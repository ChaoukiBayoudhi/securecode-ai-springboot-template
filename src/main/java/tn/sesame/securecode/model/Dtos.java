package tn.sesame.securecode.model;

import jakarta.validation.constraints.NotBlank;
import java.util.List;

public class Dtos {
    public record CodeSubmission(
        @NotBlank String projectName,
        @NotBlank String language,
        @NotBlank String filename,
        @NotBlank String sourceCode
    ) {}

    public record SastFinding(
        String findingId, String cweId, String title,
        int lineNumber, String codeSnippet, String severity, boolean taintReachable
    ) {}

    public record MlRiskScore(String findingId, double truePositiveProb, double priorityScore) {}

    public record RagCitation(String docId, String source, String cweId, String recommendation) {}

    public record ValidationResult(
        int attempt, boolean functionalPassed, boolean securityPocBlocked,
        boolean regressionPassed, boolean adversarialPassed, boolean allPassed, String logs
    ) {}

    public record TraceableReport(
        String scanId, String projectName, String language,
        List<SastFinding> findings, List<MlRiskScore> riskScores,
        List<RagCitation> citations, List<ValidationResult> validations, String status
    ) {}
}
