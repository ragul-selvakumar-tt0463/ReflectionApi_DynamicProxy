package org.example.proxy;

import org.example.API.UserNameImpl;
import org.example.API.UserNameInterface;
import org.example.Proxy.DynamicProxy;

import java.lang.reflect.Proxy;

/**
 * Factory that creates a JDK dynamic proxy for {@link UserNameInterface}.
 *
 * The proxy wraps {@link UserNameImpl} with {@link DynamicProxy} so that every
 * method call goes through the pre/post handler chain before reaching the real
 * implementation.  Create the proxy once at startup and reuse (it is thread-safe).
 *
 * Call flow:
 *   Jersey Resource
 *     -> UserNameInterface (proxy)
 *       -> DynamicProxy.invoke()
 *         -> HandlerRegistry: run pre-handlers
 *         -> UserNameImpl.method()   (the real work)
 *         -> HandlerRegistry: run post-handlers
 *       <- return result
 *     <- return result to resource
 */
public final class ProxyFactory {

    private ProxyFactory() {}

    /**
     * Creates and returns a proxy that implements {@link UserNameInterface}.
     * The proxy is backed by the singleton {@link UserNameImpl}.
     */
    public static UserNameInterface create() {
        UserNameImpl target = UserNameImpl.getInstance();

        return (UserNameInterface) Proxy.newProxyInstance(
                target.getClass().getClassLoader(),
                new Class[]{UserNameInterface.class},
                new DynamicProxy(target)
        );
    }
}
