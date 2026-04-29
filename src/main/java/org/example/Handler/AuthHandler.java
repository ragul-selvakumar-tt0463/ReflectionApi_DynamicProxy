package org.example.Handler;


import java.lang.reflect.Method;

public class AuthHandler implements MethodHandler{

    @Override
    public void postInvoke(Method method, Object result) {
        System.out.println("Checked!! "+method.getName());
    }
}
