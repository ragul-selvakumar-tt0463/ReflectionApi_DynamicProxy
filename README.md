# ReflectionApi_DynamicProxy

A minimal Jakarta EE (Jersey 3) demo that shows **JDK dynamic proxies** used as a lightweight AOP layer — inspection of method-level annotations drives pre/post handler chains without any external framework.

---

## Architecture

```
HTTP Request
    │
    ▼
MyFilter (Servlet filter) ──── logs ALL traffic, measures timing
    │
    ▼
Jersey Dispatcher  (/api/*)
    │
    ▼
RequestLoggingFilter (Jersey ContainerRequestFilter) ── logs method+path+timing
    │
    ▼
UserNameRestAPI  (@Path("/user"))
    │  @Inject UserNameInterface  ← HK2 injects the dynamic proxy here
    ▼
[JDK Dynamic Proxy]  ← created by ProxyFactory, backed by DynamicProxy
    │
    ├── HandlerRegistry.getHandler(ann)  →  h.preInvoke(implMethod, args)
    │
    ├── UserNameImpl.method(args)        ←  actual implementation
    │
    └── HandlerRegistry.getHandler(ann)  →  h.postInvoke(implMethod, result)
```

### Key classes

| Class | Package | Role |
|---|---|---|
| `UserNameRestAPI` | `org.example.RestAPI` | JAX-RS resource — the entry point for HTTP calls |
| `UserNameInterface` | `org.example.API` | Service interface the resource depends on |
| `UserNameImpl` | `org.example.API` | Real implementation; carries method-level annotations |
| `ProxyFactory` | `org.example.proxy` | Creates the JDK proxy once at startup |
| `DynamicProxy` | `org.example.Proxy` | `InvocationHandler` — drives the pre/post chain |
| `HandlerRegistry` | `org.example.proxy` | Maps annotation type → `MethodHandler` |
| `MethodHandler` | `org.example.Handler` | Interface: `preInvoke` + `postInvoke` |
| `RequestLoggingFilter` | `org.example.filters` | Jersey filter — logs method, path, status, timing |
| `MyFilter` | `org.example.Filters` | Servlet filter — logs all traffic including 404s |
| `MyApp` | `org.example` | `ResourceConfig` — wires everything via HK2 |

### Annotations & handlers

| Annotation | Handler | Behaviour |
|---|---|---|
| `@Log` | `LogHandler` | Prints `Before/After <method>` to stdout |
| `@Auth` | `AuthHandler` | Prints `Checked!! <method>` (post only) |
| `@Audit` | `AuditHandler` | Prints `Saved!! <method>` (pre only) |
| `@Loggable` | `LoggableHandler` | Logs method name + args (pre) and result (post) via `java.util.logging` |
| `@Timed` | `TimedHandler` | Measures execution time and logs it (post) via `java.util.logging` |

---

## How the proxy works (step by step)

1. `MyApp` registers an HK2 `AbstractBinder` that calls `ProxyFactory.create()` once.
2. `ProxyFactory.create()` calls `Proxy.newProxyInstance(...)` with `DynamicProxy` as the handler.
3. When a resource method calls `userNameService.save("alice")` Jersey resolves the `@Inject UserNameInterface` field to the proxy.
4. The proxy's `DynamicProxy.invoke()` fires:
   - **Looks up the impl method** on `UserNameImpl` (cached in a `ConcurrentHashMap` after the first call).
   - **Pre-handlers**: iterates `implMethod.getAnnotations()` → calls `h.preInvoke(implMethod, args)` for each registered handler.
   - **Invokes `implMethod` on the real `UserNameImpl` target** (the original code was incorrectly invoking the *interface* method — now fixed).
   - **Post-handlers**: same loop but calls `h.postInvoke(implMethod, result)`.

### Why `implMethod`, not `method`?

The `Method` object passed to `InvocationHandler.invoke()` is the **interface** method.  Interface methods carry no annotations in this project.  The annotations (`@Log`, `@Loggable`, `@Timed`, …) are declared on the **implementation** class.  We therefore call:

```java
Method implMethod = target.getClass().getMethod(method.getName(), method.getParameterTypes());
```

…to get the concrete method, then read its annotations.

---

## Adding a new annotation + handler

1. **Create the annotation** in `src/main/java/org/example/annotations/`:

```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Cacheable { }
```

2. **Create the handler** in `src/main/java/org/example/handlers/`:

```java
public class CacheableHandler implements MethodHandler {
    @Override public void preInvoke(Method m, Object[] args) { /* check cache */ }
    @Override public void postInvoke(Method m, Object result) { /* populate cache */ }
}
```

3. **Register it** in `HandlerRegistry.java` (one line):

```java
REGISTRY.put(Cacheable.class, new CacheableHandler());
```

4. **Use it** on an impl method:

```java
@Cacheable
public String expensiveOp() { ... }
```

That's it — no framework changes, no XML.

---

## Building & deploying

### Requirements
- Java 17+
- Maven 3.8+
- Tomcat 10.1+ (Jakarta EE 10 / Servlet 6.0)

### Build

```bash
mvn clean package
```

The WAR is written to `target/ReflectionAPI_DynamicProxyy-1.0-SNAPSHOT.war`.

### Deploy on Tomcat

Copy the WAR into Tomcat's `webapps/` directory (or use the manager app), then start Tomcat.

---

## Sample `curl` requests & expected log output

### GET /api/user/hello

```bash
curl http://localhost:8080/ReflectionAPI_DynamicProxyy-1.0-SNAPSHOT/api/user/hello
```

**Response:** `Hello User`

**Logs:**
```
INFO  MyFilter          - REQUEST /api/user/hello || GET || null || null
INFO  RequestLoggingFilter - >> GET /api/user/hello
INFO  RequestLoggingFilter - << GET /api/user/hello  status=200  time=2ms
INFO  MyFilter          - RESPONSE /api/user/hello || 200 || 4
```

---

### GET /api/user/name/ragul  (triggers `sayMyName()` → `@Log @Loggable @Timed`)

```bash
curl http://localhost:8080/ReflectionAPI_DynamicProxyy-1.0-SNAPSHOT/api/user/name/ragul
```

**Response:** `You are right`

**Logs:**
```
INFO  MyFilter             - REQUEST /api/user/name/ragul || GET || ...
INFO  RequestLoggingFilter - >> GET /api/user/name/ragul
Before sayMyName                          ← LogHandler.preInvoke
INFO  LoggableHandler      - [Loggable] >> sayMyName  args=null
After sayMyName                           ← LogHandler.postInvoke
INFO  LoggableHandler      - [Loggable] << sayMyName  result=Yu are right
INFO  TimedHandler         - [Timed] sayMyName completed in 0 ms
INFO  RequestLoggingFilter - << GET /api/user/name/ragul  status=200  time=1ms
INFO  MyFilter             - RESPONSE /api/user/name/ragul || 200 || 3
```

---

### GET /api/user/name/alice  (triggers `save("alice")` → `@Auth @Loggable`)

```bash
curl http://localhost:8080/ReflectionAPI_DynamicProxyy-1.0-SNAPSHOT/api/user/name/alice
```

**Response:** `alice`

**Logs:**
```
INFO  LoggableHandler - [Loggable] >> save  args=[alice]
Checked!! save                 ← AuthHandler.postInvoke
INFO  LoggableHandler - [Loggable] << save  result=null
```

---

### GET /api/user/all  (triggers `all()` → `@Timed`)

```bash
curl http://localhost:8080/ReflectionAPI_DynamicProxyy-1.0-SNAPSHOT/api/user/all
```

**Response:** `["alice"]`

**Logs:**
```
INFO  TimedHandler - [Timed] all completed in 0 ms
```
