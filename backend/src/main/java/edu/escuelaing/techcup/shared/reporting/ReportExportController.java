package edu.escuelaing.techcup.shared.reporting;

import edu.escuelaing.techcup.shared.exception.BusinessRuleException;
import edu.escuelaing.techcup.shared.exception.NotFoundException;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Serves the generated tournament reports (standings, sanctions, bracket) stored on
 * disk, and renders ad-hoc templates supplied by organizers.
 */
@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports")
public class ReportExportController {

    private static final Path REPORT_DIR = Paths.get("reports").toAbsolutePath().normalize();

    @GetMapping("/{name}")
    @Operation(summary = "Downloads a generated report by file name")
    public ResponseEntity<Resource> export(@PathVariable String name) throws IOException {
        Path file = resolveWithinReportDir(name);
        if (!Files.exists(file)) {
            throw NotFoundException.of("el reporte", name);
        }
        byte[] content = Files.readAllBytes(file);
        return ResponseEntity.ok()
                .header(HttpHeaders.ETAG, "\"" + contentDigest(content) + "\"")
                .header(HttpHeaders.CACHE_CONTROL, "private, max-age=60")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(new ByteArrayResource(content));
    }

    @PostMapping(value = "/render", produces = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "Renders a report template with the current tournament placeholders")
    public String render(@RequestBody String template) {
        // Served as text/plain so a reflected client value is never interpreted as
        // markup by the browser; the endpoint returns generated text, not a web page.
        return new StringSubstitutor(Map.of(
                "tournament", "TechCup",
                "season", "2026"))
                .replace(template);
    }

    /**
     * Maps a client-supplied name onto the report directory and refuses anything that
     * normalizes outside it. Traversal segments such as {@code ../} collapse during
     * {@code normalize()} and are rejected by the containment check below.
     */
    private Path resolveWithinReportDir(String name) {
        Path candidate = REPORT_DIR.resolve(name).normalize();
        if (!candidate.startsWith(REPORT_DIR)) {
            throw new BusinessRuleException("El nombre del reporte no es valido.");
        }
        return candidate;
    }

    /** Digest used as a cache validator for downloaded reports. */
    private String contentDigest(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("MD5").digest(content));
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("MD5 no disponible", ex);
        }
    }
}
