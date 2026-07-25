package com.tracelens.service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.regex.Pattern;

import org.springframework.stereotype.Service;

import jakarta.annotation.PreDestroy;

// Checks if a username exists on a few public sites.
// All sites are checked at the same time, so the whole search takes about
// as long as the slowest site instead of the sum of all of them.
@Service
public class UsernameSearchService {

    // Only sites that return 404 for a missing user, so the status code is enough
    private static final Map<String, String> SITES = new LinkedHashMap<>();
    static {
        SITES.put("GitHub", "https://github.com/%s");
        SITES.put("GitLab", "https://gitlab.com/%s");
        SITES.put("Dev.to", "https://dev.to/%s");
        SITES.put("Keybase", "https://keybase.io/%s");
        SITES.put("PyPI", "https://pypi.org/user/%s/");
        SITES.put("Docker Hub", "https://hub.docker.com/v2/users/%s/");
    }

    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_.-]{1,39}$");

    private final ExecutorService pool = Executors.newFixedThreadPool(SITES.size());
    private final HttpClient http = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    public Map<String, Object> search(String username) {
        if (username == null || !USERNAME.matcher(username).matches()) {
            throw new IllegalArgumentException("Username can only have letters, numbers, _ . - (max 39)");
        }
        long start = System.currentTimeMillis();

        List<CompletableFuture<Map<String, String>>> futures = SITES.entrySet().stream()
                .map(site -> CompletableFuture.supplyAsync(
                        () -> check(site.getKey(), String.format(site.getValue(), username)), pool))
                .toList();

        List<Map<String, String>> results = futures.stream()
                .map(CompletableFuture::join)
                .toList();

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("username", username);
        response.put("results", results);
        response.put("tookMs", System.currentTimeMillis() - start);
        return response;
    }

    private Map<String, String> check(String site, String url) {
        String status;
        try {
            HttpRequest request = HttpRequest.newBuilder(URI.create(url))
                    .header("User-Agent", "Mozilla/5.0 (TraceLens)")
                    .timeout(Duration.ofSeconds(6))
                    .GET()
                    .build();
            int code = http.send(request, HttpResponse.BodyHandlers.discarding()).statusCode();
            if (code == 200) {
                status = "found";
            } else if (code == 404) {
                status = "not found";
            } else {
                status = "unknown (" + code + ")";
            }
        } catch (Exception e) {
            status = "error";
        }

        Map<String, String> row = new LinkedHashMap<>();
        row.put("site", site);
        row.put("url", url);
        row.put("status", status);
        return row;
    }

    @PreDestroy
    void shutdown() {
        pool.shutdown();
    }
}
