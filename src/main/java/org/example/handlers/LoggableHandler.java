package org.example.handlers;

import org.example.Handler.MethodHandler;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.logging.Logger;

/**
 * Handler for {@link org.example.annotations.Loggable}.
 * Logs the method name + arguments before the call and the result after.
 */
public class LoggableHandler implements MethodHandler {

    private static final Logger log = Logger.getLogger(LoggableHandler.class.getName());

    @Override
    public void preInvoke(Method method, Object[] args) {
        log.info("[Loggable] >> " + method.getName()
                + "  args=" + Arrays.toString(args));
    }

    @Override
    public void postInvoke(Method method, Object result) {
        log.info("[Loggable] << " + method.getName()
                + "  result=" + result);
    }
}
