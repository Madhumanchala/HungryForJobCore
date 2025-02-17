package com.comunus.hungryForJobCore;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.annotation.PropertySources;

@SpringBootApplication
//@PropertySources({@PropertySource(value = "file:${catalina.base}/hfjCore.properties",ignoreResourceNotFound = true)})
public class HungryForJobCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(HungryForJobCoreApplication.class, args);
    }
}
