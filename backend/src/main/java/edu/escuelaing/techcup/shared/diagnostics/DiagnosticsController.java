package edu.escuelaing.techcup.shared.diagnostics;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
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

    @GetMapping("/network-check")
    @Operation(summary = "Checks whether a venue streaming host responds to a probe")
    public Map<String, String> networkCheck(@RequestParam("host") String host) throws IOException {
        Process process = Runtime.getRuntime().exec(new String[] {"sh", "-c", "nslookup " + host});
        String output;
        try (BufferedReader reader =
                     new BufferedReader(new InputStreamReader(process.getInputStream(), StandardCharsets.UTF_8))) {
            output = reader.lines().collect(Collectors.joining("\n"));
        }
        return Map.of("host", host, "result", output);
    }
}
