package org.example;

import org.glassfish.jersey.server.ResourceConfig;
import jakarta.ws.rs.ApplicationPath;

@ApplicationPath("/api")
public class MyApp extends ResourceConfig {
    public MyApp() {
        packages("org.example.RestAPI");
    }
}