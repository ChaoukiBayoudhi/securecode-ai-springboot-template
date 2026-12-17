package tn.sesame.securecode.service;

import org.springframework.stereotype.Service;
import tn.sesame.securecode.model.Dtos.RagCitation;
import java.util.List;

@Service
public class SecurityRagService {
    private static final List<RagCitation> SEED = List.of(
        new RagCitation("OWASP-A03-CWE89", "OWASP Top 10 / CWE-89", "CWE-89", "Use PreparedStatement / parameterized queries."),
        new RagCitation("OWASP-A03-CWE78", "OWASP Command Injection / CWE-78", "CWE-78", "Avoid shell execution; use ProcessBuilder with argument lists."),
        new RagCitation("OWASP-A03-CWE79", "OWASP XSS / CWE-79", "CWE-79", "Encode untrusted output and avoid innerHTML.")
    );

    public List<RagCitation> retrieve(String cweId) {
        // TODO(student): Query Qdrant vector store with embeddings
        List<RagCitation> matched = SEED.stream().filter(c -> c.cweId().equals(cweId)).toList();
        return matched.isEmpty() ? SEED : matched;
    }
}
