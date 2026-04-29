package org.example.Handler;

import java.lang.reflect.Method;

public class LogHandler implements MethodHandler{

    @Override
    public void preInvoke(Method method, Object[] args) {
        System.out.println("Before "+method.getName());
    }

    @Override
    public void postInvoke(Method method, Object result) {
        System.out.println("After "+method.getName());
    }
}
