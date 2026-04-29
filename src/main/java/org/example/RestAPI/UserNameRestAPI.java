package org.example.RestAPI;


import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.example.Annotations.Auth;
import org.example.Annotations.Log;
import org.example.Resource.UserNameResource;

@Path("/user")
public class UserNameRestAPI {



    @GET
    @Path("/all")
    @Produces(MediaType.APPLICATION_JSON)
    public java.util.List<String> getAllNames() {
        return UserNameResource.allUsers();
    }

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    @Path("/hello")
    @Log
    public String sayHello(){
        return UserNameResource.sayHello();
    }

    @GET
    @Produces(MediaType.TEXT_PLAIN)
    @Path("/name/{name}")
    public String sayName(@PathParam("name") String name){
        return UserNameResource.checkValid(name);
    }



}