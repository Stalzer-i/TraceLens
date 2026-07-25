package com.tracelens.service;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.springframework.stereotype.Service;

// Opens a web page and lists the links on it, plus any subdomains of the
// same site that those links point to (e.g. mail.example.com, cdn.example.com).
@Service
public class LinkScanService {

    private static final int MAX_LINKS = 100;

    public Map<String, Object> scan(String url) {
        if (url == null || !(url.startsWith("http://") || url.startsWith("https://"))) {
            throw new IllegalArgumentException("URL must start with http:// or https://");
        }

        Document doc;
        try {
            doc = Jsoup.connect(url)
                    .userAgent("Mozilla/5.0 (TraceLens)")
                    .timeout(8000)
                    .get();
        } catch (IOException e) {
            throw new IllegalArgumentException("Could not load page: " + e.getMessage());
        }

        String baseDomain = baseDomain(URI.create(doc.location()).getHost());

        List<String> links = new ArrayList<>();
        TreeSet<String> subdomains = new TreeSet<>();
        for (Element a : doc.select("a[href]")) {
            String link = a.absUrl("href");
            if (link.isEmpty() || links.contains(link)) {
                continue;
            }
            if (links.size() < MAX_LINKS) {
                links.add(link);
            }
            String host = hostOf(link);
            if (host != null && (host.equals(baseDomain) || host.endsWith("." + baseDomain))) {
                subdomains.add(host);
            }
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("url", doc.location());
        result.put("title", doc.title());
        result.put("baseDomain", baseDomain);
        result.put("subdomains", subdomains);
        result.put("linkCount", links.size());
        result.put("links", links);
        return result;
    }

    // "www.shop.example.com" -> "example.com"
    // Simple version: takes the last two parts, so it gets "co.in" style domains wrong.
    static String baseDomain(String host) {
        String[] parts = host.split("\\.");
        if (parts.length <= 2) {
            return host;
        }
        return parts[parts.length - 2] + "." + parts[parts.length - 1];
    }

    private static String hostOf(String link) {
        try {
            return URI.create(link).getHost();
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}
