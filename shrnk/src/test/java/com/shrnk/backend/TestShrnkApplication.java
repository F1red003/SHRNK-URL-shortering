package com.shrnk.backend;

import org.springframework.boot.SpringApplication;

public class
TestShrnkApplication {

    public static void main(String[] args) {
        SpringApplication.from(ShrnkApplication::main).with(TestcontainersConfiguration.class).run(args);
    }

}
