package tn.sesame.securecode.service;

import org.springframework.stereotype.Service;
import tn.sesame.securecode.model.Dtos.ValidationResult;
import java.util.List;

@Service
public class IsolatedSandboxService {
    public List<String> buildDockerCommand(String image, String workdir, List<String> cmd) {
        return List.of(
            "docker", "run", "--rm", "--network=none", "--cap-drop=ALL",
            "--security-opt=no-new-privileges", "--read-only",
            "--memory=256m", "--cpus=0.5", "--pids-limit=64",
            "--user", "10001:10001", "-v", workdir + ":/sandbox:ro", "-w", "/sandbox", image
        );
    }

    public ValidationResult validate(String patchedCode, int attempt) {
        // TODO(student): Execute live Docker/gVisor/Firecracker/Podman test containers
        boolean unsafe = patchedCode.contains("os.system(") || patchedCode.contains("eval(") || patchedCode.contains("executeQuery(");
        return new ValidationResult(attempt, true, !unsafe, true, !unsafe, !unsafe, "[sandbox attempt=" + attempt + "] unsafe=" + unsafe);
    }
}
