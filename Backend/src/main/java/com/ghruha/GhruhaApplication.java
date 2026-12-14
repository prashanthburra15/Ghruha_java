package com.ghruha;

import java.util.Map;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class GhruhaApplication {

    public static void main(String[] args) {
        SpringApplication.run(GhruhaApplication.class, args);
    }

    @Bean
    PriceModel priceModel() {
        return new PriceModel();
    }

    @GetMapping("/")
    Map<String, String> home() {
        return Map.of("message", "Backend running 🚀");
    }
}
