package org.example.Filters;


import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.util.logging.Logger;

@WebFilter("/*")
public class MyFilter implements Filter {

    private static final Logger logger = Logger.getLogger(MyFilter.class.getName());

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        long start = System.currentTimeMillis();
        HttpServletRequest request = (HttpServletRequest) req;
        HttpServletResponse response = (HttpServletResponse) res;

        logger.info("REQUEST "+request.getRequestURI() +" || " + request.getMethod()+" || "+request.getHeader("Origin")+" || "+ request.getHeader("Referrer"));
        chain.doFilter(req,res);
        long time =System.currentTimeMillis() - start;
        logger.info("RESPONSE "+request.getRequestURI()+" || "+response.getStatus()+" || "+ time);

    }
}
