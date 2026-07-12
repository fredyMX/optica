package com.ejemplo.optiva;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import io.github.cdimascio.dotenv.Dotenv;

@SpringBootApplication
public class OptivaApplication {

    public static void main(String[] args) {
        // Cargar variables de entorno desde .env (solo en desarrollo)
        Dotenv dotenv = Dotenv.configure().ignoreIfMissing().load();
        dotenv.entries().forEach(entry -> System.setProperty(entry.getKey(), entry.getValue()));

        SpringApplication.run(OptivaApplication.class, args);
    }
}