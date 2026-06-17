package com.automarket.monolith;

import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

// En HealthController, encima de la clase:
@CrossOrigin(origins = "http://localhost:5173")
@RestController
public class HealthController {

    @GetMapping("/health")
    public String Health() {
        return "AutoMarket API running";
    }
}
