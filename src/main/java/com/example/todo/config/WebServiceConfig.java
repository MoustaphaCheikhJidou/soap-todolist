package com.example.todo.config;

import com.example.todo.endpoint.TodoEndpoint;
import jakarta.xml.ws.Endpoint;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class WebServiceConfig {

    @Bean
    public Endpoint endpoint(TodoEndpoint todoEndpoint) {
        Endpoint endpoint = Endpoint.publish(
                "http://localhost:8080/ws/todo",
                todoEndpoint
        );
        System.out.println("SOAP service disponible sur http://localhost:8080/ws/todo?wsdl");
        return endpoint;
    }
}
