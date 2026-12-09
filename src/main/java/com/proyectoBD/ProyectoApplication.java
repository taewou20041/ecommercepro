package com.proyectoBD;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.data.mongodb.repository.config.EnableMongoRepositories;

@SpringBootApplication(scanBasePackages = {
        "com.Config",
        "com.Controlador",
        "com.Servicio",
        "com.Repositorio",
        "com.Entidad",
        "com.MongoDB"
})
@EnableJpaRepositories(basePackages = "com.Repositorio")
@EnableMongoRepositories(basePackages = "com.MongoDB.Repositorio")
@EntityScan(basePackages = "com.Entidad")
public class ProyectoApplication {
    public static void main(String[] args) {
        SpringApplication.run(ProyectoApplication.class, args);
    }

}