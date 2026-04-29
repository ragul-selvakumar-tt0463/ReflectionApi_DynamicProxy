package org.example;

import jakarta.ws.rs.ApplicationPath;
import org.example.API.UserNameInterface;
import org.example.filters.RequestLoggingFilter;
import org.example.proxy.ProxyFactory;
import org.glassfish.hk2.utilities.binding.AbstractBinder;
import org.glassfish.jersey.server.ResourceConfig;

/**
 * Jersey 3 / Jakarta application bootstrap.
 *
 * What happens here:
 *  1. Scan packages so Jersey discovers REST resources and providers.
 *  2. Register the HK2 binder so that every {@code @Inject UserNameInterface}
 *     field in a resource class receives the dynamic proxy created by
 *     {@link ProxyFactory}.  The proxy is created once (singleton) and reused.
 *  3. Register the request-logging filter explicitly (it is also discovered via
 *     package scan, but explicit registration makes the wiring obvious).
 */
@ApplicationPath("/api")
public class MyApp extends ResourceConfig {

    public MyApp() {
        // Scan REST resources and Jersey providers
        packages("org.example.RestAPI", "org.example.filters");

        // Bind the proxied service into HK2's DI container
        register(new AbstractBinder() {
            @Override
            protected void configure() {
                // ProxyFactory.create() returns a singleton-backed proxy;
                // bind it as UserNameInterface so @Inject fields get the proxy.
                bind(ProxyFactory.create()).to(UserNameInterface.class);
            }
        });

        // Register the Jersey request/response logging filter
        register(RequestLoggingFilter.class);
    }
}
