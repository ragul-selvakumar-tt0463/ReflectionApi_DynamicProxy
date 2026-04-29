package org.example.Handler;

import java.lang.reflect.Method;

public class AuditHandler implements MethodHandler {

    @Override
    public void preInvoke(Method method, Object[] args) {
        System.out.println("Saved!! "+method.getName());
    }



}
