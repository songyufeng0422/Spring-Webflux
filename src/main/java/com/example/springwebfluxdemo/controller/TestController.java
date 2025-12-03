package com.example.springwebfluxdemo.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

/**
 * Test controller for basic health check
 */
@RestController
public class TestController {

    @GetMapping("/test")
    public Mono<String> test() {
        return Mono.just("Hello, Spring WebFlux with MySQL and MyBatis Plus!");
    }

}
