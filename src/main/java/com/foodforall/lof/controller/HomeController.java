package com.foodforall.lof.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
public class HomeController {

    @GetMapping("/api")
    public Map<String, Object> apiInfo() {
        return Map.of(
                "name", "LOF – Leftover Food API",
                "donations", "/api/donations",
                "donors", "/api/donors",
                "h2Console", "/h2-console"
        );
    }
}
