package com.contractiq.api;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClient;
import org.springframework.web.server.ResponseStatusException;

import java.sql.SQLException;
import java.util.stream.StreamSupport;
import java.time.OffsetDateTime;
import java.util.*;

@RestController
@RequestMapping("/api/v1")
public class ApiController {
    private final JdbcTemplate jdbc;
    private final ObjectMapper mapper;
    private final RestClient restClient;
    private final String aiServiceUrl;

    public ApiController(JdbcTemplate jdbc, ObjectMapper mapper,
                         @Value("${app.ai-service-url:http://localhost:8000}") String aiServiceUrl) {
        this.jdbc = jdbc;
        this.mapper = mapper;
        this.aiServiceUrl = aiServiceUrl;
        this.restClient = RestClient.builder().baseUrl(aiServiceUrl).build();
    }

    public record ProjectRequest(@NotBlank String name, String description) {}
    public record AnalyzeRequest(@NotBlank String projectName, JsonNode oldSpec, JsonNode newSpec) {}

    @PostMapping("/projects")
    public Map<String, Object> createProject(@Valid @RequestBody ProjectRequest request) {
        Long id = jdbc.queryForObject(
            "INSERT INTO projects(name, description) VALUES (?, ?) RETURNING id",
            Long.class, request.name(), request.description());
        return Map.of("id", id, "name", request.name(),
                "description", request.description() == null ? "" : request.description());
    }

    @GetMapping("/projects")
    public List<Map<String, Object>> projects() {
        return jdbc.queryForList("SELECT id, name, description, created_at FROM projects ORDER BY created_at DESC");
    }

    @PostMapping("/analyze")
    public Map<String, Object> analyze(@Valid @RequestBody AnalyzeRequest request) {
        if (request.oldSpec() == null || request.newSpec() == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "oldSpec and newSpec are required");
        }
        validateOpenApi(request.oldSpec(), "oldSpec");
        validateOpenApi(request.newSpec(), "newSpec");

        ArrayNode findings = mapper.createArrayNode();
        comparePaths(request.oldSpec(), request.newSpec(), findings);
        compareSchemas(request.oldSpec(), request.newSpec(), findings);

        int penalty = 0;
        for (JsonNode f : findings) {
            penalty += switch (f.path("severity").asText()) {
                case "CRITICAL" -> 25;
                case "HIGH" -> 15;
                case "MEDIUM" -> 7;
                default -> 2;
            };
        }
        int score = Math.max(0, 100 - penalty);
        String status = findings.isEmpty() ? "COMPATIBLE" :
                StreamSupport.stream(findings.spliterator(), false).anyMatch(f -> Set.of("CRITICAL", "HIGH").contains(f.path("severity").asText()))
                        ? "BREAKING_CHANGES" : "REVIEW_REQUIRED";
        String summary = findings.isEmpty()
                ? "No breaking changes were detected by the configured rules."
                : findings.size() + " potential compatibility issue(s) detected.";

        try {
            String findingsJson = mapper.writeValueAsString(findings);
            Long id = jdbc.queryForObject(
                "INSERT INTO reports(project_name, compatibility_score, status, findings, summary) " +
                "VALUES (?, ?, ?, ?::jsonb, ?) RETURNING id",
                Long.class, request.projectName(), score, status, findingsJson, summary);
            return reportMap(id, request.projectName(), score, status, findings, summary, OffsetDateTime.now().toString());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not save report", e);
        }
    }

    @GetMapping("/reports")
    public List<Map<String, Object>> reports() {
        return jdbc.query("SELECT id, project_name, compatibility_score, status, findings, summary, created_at " +
                "FROM reports ORDER BY created_at DESC LIMIT 50", (rs, row) -> {
            Map<String, Object> m = new LinkedHashMap<>();
            m.put("id", rs.getLong("id"));
            m.put("projectName", rs.getString("project_name"));
            m.put("compatibilityScore", rs.getInt("compatibility_score"));
            m.put("status", rs.getString("status"));
            try { m.put("findings", mapper.readTree(rs.getString("findings"))); } catch (Exception e) { throw new SQLException("Invalid stored findings JSON", e); }
            m.put("summary", rs.getString("summary"));
            m.put("createdAt", rs.getObject("created_at").toString());
            return m;
        });
    }

    @GetMapping("/reports/{id}")
    public Map<String, Object> report(@PathVariable long id) {
        List<Map<String, Object>> rows = jdbc.query(
            "SELECT id, project_name, compatibility_score, status, findings, summary, created_at FROM reports WHERE id=?",
            (rs, row) -> {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("id", rs.getLong("id"));
                m.put("projectName", rs.getString("project_name"));
                m.put("compatibilityScore", rs.getInt("compatibility_score"));
                m.put("status", rs.getString("status"));
                try { m.put("findings", mapper.readTree(rs.getString("findings"))); } catch (Exception e) { throw new SQLException("Invalid stored findings JSON", e); }
                m.put("summary", rs.getString("summary"));
                m.put("createdAt", rs.getObject("created_at").toString());
                return m;
            }, id);
        if (rows.isEmpty()) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Report not found");
        return rows.get(0);
    }

    @PostMapping("/ai/explain")
    public ResponseEntity<JsonNode> explain(@RequestBody JsonNode report) {
        try {
            JsonNode response = restClient.post().uri("/explain")
                    .contentType(MediaType.APPLICATION_JSON).body(Map.of("report", report))
                    .retrieve().body(JsonNode.class);
            return ResponseEntity.ok(response);
        } catch (Exception ex) {
            ObjectNode fallback = mapper.createObjectNode();
            fallback.put("mode", "fallback");
            fallback.put("explanation", "AI service is currently unavailable. Review the deterministic findings in this report and prioritize CRITICAL and HIGH severity issues.");
            fallback.put("migrationPlan", "1. Identify affected consumers. 2. Restore removed fields or introduce a new versioned endpoint. 3. Update clients and add contract tests. 4. Re-run compatibility analysis.");
            return ResponseEntity.ok(fallback);
        }
    }

    private void validateOpenApi(JsonNode spec, String field) {
        if (!spec.isObject() || !spec.has("openapi") || !spec.has("paths")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    field + " must be an OpenAPI document containing 'openapi' and 'paths'");
        }
    }

    private void comparePaths(JsonNode oldSpec, JsonNode newSpec, ArrayNode findings) {
        JsonNode oldPaths = oldSpec.path("paths");
        JsonNode newPaths = newSpec.path("paths");
        oldPaths.fieldNames().forEachRemaining(path -> {
            JsonNode oldPath = oldPaths.path(path);
            JsonNode newPath = newPaths.path(path);
            if (newPath.isMissingNode()) {
                add(findings, "PATH_REMOVED", "HIGH", path, "Entire endpoint path was removed.");
                return;
            }
            oldPath.fieldNames().forEachRemaining(method -> {
                if (isHttpMethod(method) && !newPath.has(method)) {
                    add(findings, "OPERATION_REMOVED", "HIGH", path + " [" + method.toUpperCase(Locale.ROOT) + "]",
                            "HTTP operation was removed.");
                }
            });
        });
    }

    private void compareSchemas(JsonNode oldSpec, JsonNode newSpec, ArrayNode findings) {
        JsonNode oldSchemas = oldSpec.path("components").path("schemas");
        JsonNode newSchemas = newSpec.path("components").path("schemas");
        if (!oldSchemas.isObject() || !newSchemas.isObject()) return;

        oldSchemas.fieldNames().forEachRemaining(schemaName -> {
            JsonNode oldSchema = oldSchemas.path(schemaName);
            JsonNode newSchema = newSchemas.path(schemaName);
            if (newSchema.isMissingNode()) {
                add(findings, "SCHEMA_REMOVED", "HIGH", schemaName, "Schema was removed.");
                return;
            }
            JsonNode oldProps = oldSchema.path("properties");
            JsonNode newProps = newSchema.path("properties");
            if (oldProps.isObject()) {
                oldProps.fieldNames().forEachRemaining(prop -> {
                    if (!newProps.has(prop)) {
                        add(findings, "PROPERTY_REMOVED", "HIGH", schemaName + "." + prop,
                                "Previously defined schema property was removed.");
                    } else {
                        String oldType = oldProps.path(prop).path("type").asText("");
                        String newType = newProps.path(prop).path("type").asText("");
                        if (!oldType.isBlank() && !newType.isBlank() && !oldType.equals(newType)) {
                            add(findings, "PROPERTY_TYPE_CHANGED", "HIGH", schemaName + "." + prop,
                                    "Property type changed from " + oldType + " to " + newType + ".");
                        }
                    }
                });
            }
            Set<String> oldRequired = stringSet(oldSchema.path("required"));
            Set<String> newRequired = stringSet(newSchema.path("required"));
            for (String prop : newRequired) {
                if (!oldRequired.contains(prop)) {
                    add(findings, "PROPERTY_NOW_REQUIRED", "MEDIUM", schemaName + "." + prop,
                            "Property is now required, which may break existing clients.");
                }
            }
        });
    }

    private Set<String> stringSet(JsonNode node) {
        Set<String> result = new HashSet<>();
        if (node.isArray()) node.forEach(v -> result.add(v.asText()));
        return result;
    }

    private boolean isHttpMethod(String method) {
        return Set.of("get","post","put","patch","delete","options","head","trace").contains(method.toLowerCase(Locale.ROOT));
    }

    private void add(ArrayNode findings, String type, String severity, String location, String message) {
        ObjectNode f = findings.addObject();
        f.put("type", type);
        f.put("severity", severity);
        f.put("location", location);
        f.put("message", message);
    }

    private Map<String, Object> reportMap(Long id, String project, int score, String status,
                                          ArrayNode findings, String summary, String createdAt) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("id", id); m.put("projectName", project); m.put("compatibilityScore", score);
        m.put("status", status); m.put("findings", findings); m.put("summary", summary); m.put("createdAt", createdAt);
        return m;
    }
}
