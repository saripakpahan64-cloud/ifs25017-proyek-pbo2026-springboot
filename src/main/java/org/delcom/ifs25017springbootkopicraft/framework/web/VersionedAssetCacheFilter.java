package org.delcom.ifs25017springbootkopicraft.framework.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import java.io.IOException;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class VersionedAssetCacheFilter extends OncePerRequestFilter {
    private static final String CACHE_CONTROL = "Cache-Control";
    private static final String IMMUTABLE_CACHE_POLICY = "public, max-age=31536000, immutable";
    private static final Pattern HASHED_BUILD_ASSET =
            Pattern.compile("/VAADIN/build/.+-[A-Za-z0-9_-]{8,}\\.(?:js|css|svg|woff2|png|webp)");

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        if (!isVersionedAsset(request)) {
            filterChain.doFilter(request, response);
            return;
        }

        HttpServletResponseWrapper wrappedResponse = new HttpServletResponseWrapper(response) {
            @Override
            public void setHeader(String name, String value) {
                super.setHeader(name, CACHE_CONTROL.equalsIgnoreCase(name) ? IMMUTABLE_CACHE_POLICY : value);
            }

            @Override
            public void addHeader(String name, String value) {
                if (CACHE_CONTROL.equalsIgnoreCase(name)) {
                    super.setHeader(name, IMMUTABLE_CACHE_POLICY);
                } else {
                    super.addHeader(name, value);
                }
            }
        };
        wrappedResponse.setHeader(CACHE_CONTROL, IMMUTABLE_CACHE_POLICY);
        filterChain.doFilter(request, wrappedResponse);
    }

    private boolean isVersionedAsset(HttpServletRequest request) {
        String method = request.getMethod();
        if (!"GET".equals(method) && !"HEAD".equals(method)) {
            return false;
        }

        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (HASHED_BUILD_ASSET.matcher(path).matches()) {
            return true;
        }
        if ("/lumo/lumo.css".equals(path) || "/styles.css".equals(path)) {
            return request.getParameter("v-c") != null;
        }
        if ("/VAADIN/static/push/vaadinPush-min.js".equals(path)) {
            return request.getParameter("v") != null;
        }
        return false;
    }
}
