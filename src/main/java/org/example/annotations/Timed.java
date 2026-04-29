package org.example.annotations;

import java.lang.annotation.*;

/**
 * Marks a service method whose execution time should be measured and logged.
 * The {@link org.example.handlers.TimedHandler} records the start time (pre)
 * and prints the elapsed milliseconds (post).
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Timed {
}
