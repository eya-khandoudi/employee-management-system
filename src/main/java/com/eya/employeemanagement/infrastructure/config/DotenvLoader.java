package com.eya.employeemanagement.infrastructure.config;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class DotenvLoader {

    private DotenvLoader() {}

    /**
     * Loads key/value pairs from a .env file into System properties.
     * Most keys do not overwrite existing System properties, except Spring datasource keys
     * (so a stale JVM/System property can't block your .env configuration).
     */
    public static void loadFromDefaultLocations() {
        loadIfExists(Path.of(".env"));
        loadIfExists(Path.of(".env.local"));
    }

    private static void loadIfExists(Path path) {
        if (!Files.exists(path)) {
            return;
        }
        try {
            apply(parse(Files.readAllLines(path, StandardCharsets.UTF_8)));
        } catch (IOException ignored) {
            // If .env can't be read, we just skip it.
        }
    }

    static Map<String, String> parse(List<String> lines) {
        Map<String, String> map = new LinkedHashMap<>();
        for (String raw : lines) {
            if (raw == null) continue;
            String line = raw.trim();
            if (line.isEmpty() || line.startsWith("#")) continue;
            int idx = line.indexOf('=');
            if (idx <= 0) continue;
            String key = line.substring(0, idx).trim();
            String value = line.substring(idx + 1).trim();
            value = stripQuotes(value);
            map.put(key, value);
        }
        return map;
    }

    private static void apply(Map<String, String> env) {
        Map<String, String> normalized = normalize(env);
        for (var e : normalized.entrySet()) {
            if (isSpringDatasourceKey(e.getKey())) {
                System.setProperty(e.getKey(), e.getValue());
                continue;
            }
            if (System.getProperty(e.getKey()) == null) {
                System.setProperty(e.getKey(), e.getValue());
            }
        }
    }

    /**
     * Accept common Postgres-style keys (PGUSER/PGPASSWORD/DATABASE_URL) and
     * map them to Spring Boot datasource properties if needed.
     */
    private static Map<String, String> normalize(Map<String, String> env) {
        Map<String, String> out = new LinkedHashMap<>(env);

        // Don't let blank values override Spring defaults from application.yml
        removeIfBlank(out, "SPRING_DATASOURCE_URL");
        removeIfBlank(out, "SPRING_DATASOURCE_USERNAME");
        removeIfBlank(out, "SPRING_DATASOURCE_PASSWORD");

        // Neon/Heroku-style DATABASE_URL includes userinfo; JDBC URLs must NOT embed user:pass in the "host" part.
        if (!isBlank(out.get("DATABASE_URL"))) {
            applyFromDatabaseUrl(out, out.get("DATABASE_URL"));
        }

        // If SPRING_DATASOURCE_URL is still a libpq URL, normalize it too.
        if (!isBlank(out.get("SPRING_DATASOURCE_URL"))) {
            String u = out.get("SPRING_DATASOURCE_URL");
            if (u.startsWith("postgres://") || u.startsWith("postgresql://")) {
                applyFromDatabaseUrl(out, u);
            } else if (u.startsWith("jdbc:postgresql://") && u.contains("@")) {
                // Fix invalid jdbc URLs like: jdbc:postgresql://user:pass@host/db
                String withoutJdbc = u.substring("jdbc:".length());
                applyFromDatabaseUrl(out, withoutJdbc);
            }
        }

        // Map PGUSER/PGPASSWORD to Spring datasource keys if Spring keys are missing/blank
        mapIfMissingOrBlank(out, "SPRING_DATASOURCE_USERNAME", out.get("PGUSER"));
        mapIfMissingOrBlank(out, "SPRING_DATASOURCE_PASSWORD", out.get("PGPASSWORD"));

        return out;
    }

    private static void applyFromDatabaseUrl(Map<String, String> out, String databaseUrl) {
        String u = databaseUrl.trim();
        if (u.startsWith("jdbc:postgresql://") && u.contains("@")) {
            u = u.substring("jdbc:".length());
        }

        if (!(u.startsWith("postgres://") || u.startsWith("postgresql://"))) {
            return;
        }

        String rest = u.substring(u.indexOf("://") + 3);

        String userInfo = null;
        int at = rest.lastIndexOf('@');
        if (at > 0) {
            userInfo = rest.substring(0, at);
            rest = rest.substring(at + 1);
        }

        if (!isBlank(userInfo)) {
            int colon = userInfo.indexOf(':');
            String user = URLDecoder.decode(colon > 0 ? userInfo.substring(0, colon) : userInfo, StandardCharsets.UTF_8);
            String pass =
                    colon > 0 && colon < userInfo.length() - 1
                            ? URLDecoder.decode(userInfo.substring(colon + 1), StandardCharsets.UTF_8)
                            : null;
            out.put("SPRING_DATASOURCE_USERNAME", user);
            if (!isBlank(pass)) {
                out.put("SPRING_DATASOURCE_PASSWORD", pass);
            }
        }

        String hostPort;
        String pathQuery;
        int slash = rest.indexOf('/');
        if (slash >= 0) {
            hostPort = rest.substring(0, slash);
            pathQuery = rest.substring(slash);
        } else {
            hostPort = rest;
            pathQuery = "";
        }

        String host;
        int port = -1;
        if (hostPort.startsWith("[")) {
            int endBracket = hostPort.indexOf(']');
            if (endBracket > 0) {
                host = hostPort.substring(1, endBracket);
                if (hostPort.length() > endBracket + 1 && hostPort.charAt(endBracket + 1) == ':') {
                    port = Integer.parseInt(hostPort.substring(endBracket + 2));
                }
            } else {
                host = hostPort;
            }
        } else {
            int colon = hostPort.lastIndexOf(':');
            if (colon > 0) {
                host = hostPort.substring(0, colon);
                try {
                    port = Integer.parseInt(hostPort.substring(colon + 1));
                } catch (NumberFormatException e) {
                    host = hostPort;
                    port = -1;
                }
            } else {
                host = hostPort;
            }
        }

        if (isBlank(host)) {
            return;
        }

        String db = "";
        String query = null;
        if (!isBlank(pathQuery)) {
            String pq = pathQuery.startsWith("/") ? pathQuery.substring(1) : pathQuery;
            int q = pq.indexOf('?');
            if (q >= 0) {
                db = pq.substring(0, q);
                query = pq.substring(q + 1);
            } else {
                db = pq;
            }
        }

        StringBuilder jdbc = new StringBuilder();
        jdbc.append("jdbc:postgresql://").append(host);
        if (port > 0) {
            jdbc.append(":").append(port);
        } else {
            jdbc.append(":").append(5432);
        }
        if (!isBlank(db)) {
            jdbc.append("/").append(db);
        }
        if (!isBlank(query)) {
            jdbc.append("?").append(query);
        }

        out.put("SPRING_DATASOURCE_URL", jdbc.toString());
    }

    private static void removeIfBlank(Map<String, String> map, String key) {
        if (isBlank(map.get(key))) {
            map.remove(key);
        }
    }

    private static void mapIfMissingOrBlank(Map<String, String> map, String key, String value) {
        if (isBlank(map.get(key)) && !isBlank(value)) {
            map.put(key, value);
        }
    }

    private static String firstNonBlank(String a, String b) {
        if (!isBlank(a)) return a;
        if (!isBlank(b)) return b;
        return null;
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static boolean isSpringDatasourceKey(String key) {
        return "SPRING_DATASOURCE_URL".equals(key)
                || "SPRING_DATASOURCE_USERNAME".equals(key)
                || "SPRING_DATASOURCE_PASSWORD".equals(key);
    }

    private static String stripQuotes(String value) {
        if ((value.startsWith("\"") && value.endsWith("\"")) || (value.startsWith("'") && value.endsWith("'"))) {
            if (value.length() >= 2) {
                return value.substring(1, value.length() - 1);
            }
        }
        return value;
    }
}

