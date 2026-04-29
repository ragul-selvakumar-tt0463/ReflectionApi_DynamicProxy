package org.example.annotations;

import java.lang.annotation.*;

/**
 * Marks a service method that should have its invocation logged.
 * The {@link org.example.handlers.LoggableHandler} will print the method name,
 * arguments (pre) and return value (post) to the log.
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Loggable {
}
