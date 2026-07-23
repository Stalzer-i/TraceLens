package com.tracelens.service;

import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

// Looks up where an IP address is, using the free ip-api.com service.
// Free plan: http only, about 45 requests per minute.
@Service
public class IpLookupService {

    private static final Pattern IPV4 =
            Pattern.compile("^((25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)\\.){3}(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)$");

    private final RestClient client = RestClient.create("http://ip-api.com");

    public Map<String, Object> lookup(String ip) {
        if (ip == null || !IPV4.matcher(ip.trim()).matches()) {
            throw new IllegalArgumentException("Not a valid IPv4 address: " + ip);
        }
        return client.get()
                .uri("/json/{ip}?fields=status,message,country,regionName,city,isp,org,as,lat,lon,query", ip.trim())
                .retrieve()
                .body(new ParameterizedTypeReference<Map<String, Object>>() {});
    }
}
