package org.example.Proxy;

import org.example.API.UserNameInterface;
import org.example.Annotations.Audit;
import org.example.Annotations.Auth;
import org.example.Annotations.Log;
import org.example.Handler.AuditHandler;
import org.example.Handler.AuthHandler;
import org.example.Handler.LogHandler;
import org.example.Handler.MethodHandler;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

public class DynamicProxy implements InvocationHandler {
    private final Object target;
    public DynamicProxy(Object target){
        this.target = target;
    }

    @Override
    public Object invoke(Object proxy, Method method,Object[] args) throws Throwable{
        return method.invoke(target,args);
    }

    private static final Map<Class<? extends Annotation>, MethodHandler> map =
            new HashMap<>();

    static {
        map.put(Log.class, new LogHandler());
        map.put(Auth.class, new AuthHandler());
        map.put(Audit.class, new AuditHandler());
    }

    public static MethodHandler getHandler(Class<? extends Annotation> ann) {
        return map.get(ann);
    }
}
