package com.example.springwebfluxdemo;

import reactor.core.publisher.Mono;

public class Test {
    public static void main(String[] args) {
        
        Mono<String> mono = Mono.fromRunnable(()->{
            System.out.println("hello world");
        });
        System.out.println(mono.subscribe());
        System.out.println("main thread ...");
    }
}
