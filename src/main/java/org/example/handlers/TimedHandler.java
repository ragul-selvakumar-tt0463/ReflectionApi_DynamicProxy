package org.example.handlers;

import org.example.Handler.MethodHandler;

import java.lang.reflect.Method;
import java.util.logging.Logger;

/**
 * Handler for {@link org.example.annotations.Timed}.
 * Stores the start time on a ThreadLocal (pre) and logs the elapsed time (post).
 * ThreadLocal ensures correctness under concurrent requests.
 */
public class TimedHandler implements MethodHandler {

    private static final Logger log = Logger.getLogger(TimedHandler.class.getName());

    // ThreadLocal so concurrent calls don't overwrite each other's start time
    private static final ThreadLocal<Long> START = new ThreadLocal<>();

    @Override
    public void preInvoke(Method method, Object[] args) {
        START.set(System.currentTimeMillis());
    }

    @Override
    public void postInvoke(Method method, Object result) {
        Long start = START.get();
        START.remove(); // avoid memory leak
        if (start != null) {
            long elapsed = System.currentTimeMillis() - start;
            log.info("[Timed] " + method.getName() + " completed in " + elapsed + " ms");
        }
    }
}
