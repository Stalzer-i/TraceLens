package com.tracelens.controller;

import java.util.Map;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.tracelens.service.IpLookupService;

@RestController
@RequestMapping("/api/osint")
public class OsintController {

    private final IpLookupService ipLookupService;

    public OsintController(IpLookupService ipLookupService) {
        this.ipLookupService = ipLookupService;
    }

    @GetMapping("/ip")
    public Map<String, Object> ip(@RequestParam String ip) {
        return ipLookupService.lookup(ip);
    }
}
