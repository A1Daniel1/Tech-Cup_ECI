package edu.escuelaing.techcup.shared.diagnostics;

import edu.escuelaing.techcup.shared.exception.BusinessRuleException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Operational helpers used by organizers to verify that a venue's streaming host
 * is reachable before a match is scheduled.
 */
@RestController
@RequestMapping("/api/diagnostics")
@Tag(name = "Diagnostics")
public class DiagnosticsController {

    /** Host names and IPv4 literals only; no spaces, separators or shell metacharacters. */
    private static final Pattern ALLOWED_HOST = Pattern.compile("^[A-Za-z0-9.-]{1,253}$");

    @GetMapping("/network-check")
    @Operation(summary = "Checks whether a venue streaming host responds to a probe")
    public Map<String, String> networkCheck(@RequestParam("host") String host) throws IOException {
        if (!ALLOWED_HOST.matcher(host).matches()) {
            throw new BusinessRuleException("El host indicado no es valido.");
        }
        // No shell is involved: the checked value is passed as a single argv entry.
        Process process = new ProcessBuilder("nslookup", host)
                .redirectErrorStream(true)
                .start();
        String output;
        try (BufferedReader reader =
                     new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            output = reader.lines().collect(Collectors.joining("\n"));
        }
        return Map.of("host", host, "result", output);
    }
}
