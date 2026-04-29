package org.example.Proxy;

import org.example.Handler.MethodHandler;
import org.example.proxy.HandlerRegistry;

import java.lang.annotation.Annotation;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.concurrent.ConcurrentHashMap;

/**
 * InvocationHandler that sits between the interface and the real implementation.
 *
 * For every call it:
 *  1. Resolves the concrete implementation method (where annotations live).
 *  2. Runs pre-handlers for each annotation found on the impl method.
 *  3. Invokes the impl method (NOT the interface method – that's the previous bug).
 *  4. Runs post-handlers in the same annotation order.
 *
 * Resolved impl methods are cached in a ConcurrentHashMap so reflection lookup
 * only happens once per distinct interface method.
 */
public class DynamicProxy implements InvocationHandler {

    private final Object target;

    // Cache: interface Method -> resolved implementation Method
    private final ConcurrentHashMap<Method, Method> methodCache = new ConcurrentHashMap<>();

    public DynamicProxy(Object target) {
        this.target = target;
    }

    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // Resolve (and cache) the implementation method so we read its annotations
        Method implMethod = methodCache.computeIfAbsent(method, m -> {
            try {
                return target.getClass().getMethod(m.getName(), m.getParameterTypes());
            } catch (NoSuchMethodException e) {
                throw new RuntimeException("Impl method not found for: " + m.getName(), e);
            }
        });

        // PRE – run handlers before the real call
        for (Annotation ann : implMethod.getAnnotations()) {
            MethodHandler h = HandlerRegistry.getHandler(ann.annotationType());
            if (h != null) {
                h.preInvoke(implMethod, args);
            }
        }

        // Invoke the IMPLEMENTATION method (fixes the original bug of invoking the interface method)
        Object result = implMethod.invoke(target, args);

        // POST – run handlers after the real call
        for (Annotation ann : implMethod.getAnnotations()) {
            MethodHandler h = HandlerRegistry.getHandler(ann.annotationType());
            if (h != null) {
                h.postInvoke(implMethod, result);
            }
        }

        return result;
    }
}
