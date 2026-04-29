package org.example.Handler;

import java.lang.reflect.Method;

public interface MethodHandler {
    default void preInvoke(Method method, Object[] args) {
    }

    default void postInvoke(Method method, Object result) {
    }
}
