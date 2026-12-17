package tn.sesame.securecode.service;

import org.springframework.stereotype.Service;
import tn.sesame.securecode.model.Dtos.MlRiskScore;
import tn.sesame.securecode.model.Dtos.SastFinding;
import java.util.Comparator;
import java.util.List;

@Service
public class MlRiskPrioritizerService {
    public List<MlRiskScore> prioritize(List<SastFinding> findings) {
        // TODO(student): Replace heuristic baseline with trained ONNX/Smile ML model
        return findings.stream()
            .map(f -> {
                double sev = "CRITICAL".equalsIgnoreCase(f.severity()) ? 1.0 : 0.75;
                double reach = f.taintReachable() ? 1.0 : 0.2;
                double prob = Math.min(0.99, 0.55 * sev + 0.45 * reach);
                return new MlRiskScore(f.findingId(), prob, 0.6 * prob + 0.4 * sev);
            })
            .sorted(Comparator.comparingDouble(MlRiskScore::priorityScore).reversed())
            .toList();
    }
}
