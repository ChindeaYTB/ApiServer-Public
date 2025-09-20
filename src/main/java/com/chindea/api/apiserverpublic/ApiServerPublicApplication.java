package com.chindea.api.apiserverpublic;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication(scanBasePackages = {"com.chindea.api.apiserverpublic"})
public class ApiServerPublicApplication {

    public static void main(String[] args) {
        SpringApplication.run(ApiServerPublicApplication.class, args);
    }

}
