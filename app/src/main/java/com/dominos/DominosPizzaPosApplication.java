package com.dominos;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = {
    "com.dominos.catalogs",
    "com.dominos.inventory",
    "com.dominos.orders",
    "com.dominos.products",
    "com.dominos.users",
    "com.dominos.auth",
    "com.dominos.configuration"
})
@EntityScan(basePackages = {
    "com.dominos.catalogs.entities",
    "com.dominos.inventory.entities",
    "com.dominos.orders.entities",
    "com.dominos.products.entities",
    "com.dominos.users.entities",
    "com.dominos.auth.entities"
})
@EnableJpaRepositories(basePackages = {
    "com.dominos.catalogs.repositories",
    "com.dominos.inventory.repositories",
    "com.dominos.orders.repositories",
    "com.dominos.products.repositories",
    "com.dominos.users.repositories",
    "com.dominos.auth.repositories"
})
@ConfigurationPropertiesScan(basePackages = "com.dominos.orders.config")
public class DominosPizzaPosApplication {

    public static void main(String[] args) {
        SpringApplication.run(DominosPizzaPosApplication.class, args);
    }
}
