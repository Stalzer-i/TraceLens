package com.tracelens.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.tracelens.service.IpLookupService;
import com.tracelens.service.LinkScanService;

@RestController
@RequestMapping("/api/osint")
public class OsintController {

    private final IpLookupService ipLookupService;
    private final LinkScanService linkScanService;

    public OsintController(IpLookupService ipLookupService, LinkScanService linkScanService) {
        this.ipLookupService = ipLookupService;
        this.linkScanService = linkScanService;
    }

    @GetMapping("/ip")
    public Map<String, Object> ip(@RequestParam String ip) {
        return ipLookupService.lookup(ip);
    }

    @GetMapping("/links")
    public Map<String, Object> links(@RequestParam String url) {
        return linkScanService.scan(url);
    }
}
