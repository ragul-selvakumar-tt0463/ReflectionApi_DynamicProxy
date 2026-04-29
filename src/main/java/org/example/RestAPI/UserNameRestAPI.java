package org.example.RestAPI;

import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.example.API.UserNameInterface;

import java.util.List;

/**
 * JAX-RS resource for /api/user endpoints.
 *
 * The {@link UserNameInterface} is injected by HK2 as a JDK dynamic proxy
 * (wired in {@link org.example.MyApp}).  Every service call therefore passes
 * through {@link org.example.Proxy.DynamicProxy}, which reads the annotations
 * on the implementation method and fires the registered pre/post handlers.
 */
@Path("/user")
public class UserNameRestAPI {

    /** Injected by HK2 as the dynamic proxy created by ProxyFactory. */
    @Inject
    private UserNameInterface userNameService;

    @GET
    @Path("/all")
    @Produces(MediaType.APPLICATION_JSON)
    public List<String> getAllNames() {
        return userNameService.all();
    }

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    @Path("/hello")
    public String sayHello() {
        return "Hello User";
    }

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    @Path("/name/{name}")
    public String sayName(@PathParam("name") String name) {
        String cleaned = name.replaceAll("[^a-zA-Z]", "");
        if (cleaned.equals(name) && !name.isEmpty()) {
            if ("ragul".equals(name)) {
                return userNameService.sayMyName();
            } else {
                userNameService.save(name);
                return name;
            }
        }
        return "INVALID";
    }
}
