package org.example.Resource;

import org.example.API.UserNameImpl;
import org.example.API.UserNameInterface;
import org.example.Proxy.DynamicProxy;

import java.lang.reflect.Proxy;
import java.util.ArrayList;

public class UserNameResource {
    private static final UserNameInterface proxy =
            (UserNameInterface) Proxy.newProxyInstance(
                    UserNameImpl.class.getClassLoader(),
                    new Class[]{UserNameInterface.class},
                    new DynamicProxy(UserNameImpl.getInstance())
            );

    public  static String checkValid(String name){
        if (name.replaceAll("[^a-zA-Z]", "").equals(name) && !name.isEmpty()) {
            if(name.equals("ragul")){
                proxy.sayMyName();
            }else{
                proxy.save(name);
            }
            return name;
        }
        return "INVALID";
    }

    public static String sayHello(){
        return "Hello User";
    }

    public static ArrayList<String> allUsers(){
        return proxy.all();
    }
}
