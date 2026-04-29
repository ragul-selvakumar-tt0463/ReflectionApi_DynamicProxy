package org.example.filters;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;

import java.io.IOException;
import java.util.logging.Logger;

/**
 * Jersey {@link ContainerRequestFilter} + {@link ContainerResponseFilter} that
 * logs the HTTP method, path, response status, and elapsed time for every
 * request that passes through the Jersey dispatcher.
 *
 * This filter runs inside Jersey (not at the Servlet layer) so it only sees
 * requests that have been matched to a JAX-RS resource.  The Servlet-level
 * {@link org.example.Filters.MyFilter} handles all traffic (including 404s).
 *
 * Expected log lines:
 *   INFO  [RequestLoggingFilter]  >> GET /api/user/name/ragul
 *   INFO  [RequestLoggingFilter]  << GET /api/user/name/ragul  status=200  time=3ms
 */
@Provider
@Priority(Priorities.USER)
public class RequestLoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger log = Logger.getLogger(RequestLoggingFilter.class.getName());

    /** Property key used to stash the start time on the request context. */
    private static final String START_TIME = "requestStartTime";

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        requestContext.setProperty(START_TIME, System.currentTimeMillis());
        log.info(">> " + requestContext.getMethod()
                + " " + requestContext.getUriInfo().getRequestUri().getPath());
    }

    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {
        Long start = (Long) requestContext.getProperty(START_TIME);
        long elapsed = start != null ? System.currentTimeMillis() - start : -1;
        log.info("<< " + requestContext.getMethod()
                + " " + requestContext.getUriInfo().getRequestUri().getPath()
                + "  status=" + responseContext.getStatus()
                + "  time=" + elapsed + "ms");
    }
}
