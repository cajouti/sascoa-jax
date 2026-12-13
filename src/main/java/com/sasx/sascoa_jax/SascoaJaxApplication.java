package com.sasx.sascoa_jax;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@SpringBootApplication
@RestController
public class SascoaJaxApplication {

	public static void main(String[] args) {
		SpringApplication.run(SascoaJaxApplication.class, args);
	}

@GetMapping("/")
    public Map<String, String> status() {
        return Map.of("status", "online", "servico", "sascoa-jax");
    }
}
