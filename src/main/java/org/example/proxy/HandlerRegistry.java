package org.example.proxy;

import org.example.Annotations.Audit;
import org.example.Annotations.Auth;
import org.example.Annotations.Log;
import org.example.Handler.AuditHandler;
import org.example.Handler.AuthHandler;
import org.example.Handler.LogHandler;
import org.example.Handler.MethodHandler;
import org.example.annotations.Loggable;
import org.example.annotations.Timed;
import org.example.handlers.LoggableHandler;
import org.example.handlers.TimedHandler;

import java.lang.annotation.Annotation;
import java.util.HashMap;
import java.util.Map;

/**
 * Central registry that maps annotation types to their MethodHandler.
 *
 * To add a new annotation + handler pair:
 *   1. Create your annotation in org.example.annotations
 *   2. Create your handler implementing MethodHandler in org.example.handlers
 *   3. Add one line here:  REGISTRY.put(YourAnnotation.class, new YourHandler());
 */
public final class HandlerRegistry {

    private HandlerRegistry() {}

    private static final Map<Class<? extends Annotation>, MethodHandler> REGISTRY = new HashMap<>();

    static {
        // Legacy annotations (kept for compatibility)
        REGISTRY.put(Log.class,   new LogHandler());
        REGISTRY.put(Auth.class,  new AuthHandler());
        REGISTRY.put(Audit.class, new AuditHandler());

        // New annotations
        REGISTRY.put(Loggable.class, new LoggableHandler());
        REGISTRY.put(Timed.class,    new TimedHandler());
    }

    /**
     * Returns the handler registered for the given annotation type, or null if none.
     */
    public static MethodHandler getHandler(Class<? extends Annotation> annotationType) {
        return REGISTRY.get(annotationType);
    }
}
