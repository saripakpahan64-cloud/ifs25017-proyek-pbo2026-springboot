package org.delcom.ifs25017springbootkopicraft.framework.web;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class VersionedAssetCacheFilter extends OncePerRequestFilter {
    private static final String BUILD_ASSET_PREFIX = "/VAADIN/build/";
    private static final String CACHE_CONTROL = "Cache-Control";
    private static final String IMMUTABLE_CACHE_POLICY = "public, max-age=31536000, immutable";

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
        if (isHashedBuildAsset(path)) {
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

    private boolean isHashedBuildAsset(String path) {
        if (!path.startsWith(BUILD_ASSET_PREFIX)) {
            return false;
        }

        String fileName = path.substring(BUILD_ASSET_PREFIX.length());
        if (fileName.isEmpty() || fileName.indexOf('/') >= 0 || fileName.indexOf('\\') >= 0) {
            return false;
        }

        int extensionSeparator = fileName.lastIndexOf('.');
        if (extensionSeparator <= 0 || !isSupportedExtension(fileName.substring(extensionSeparator + 1))) {
            return false;
        }

        String stem = fileName.substring(0, extensionSeparator);
        int hashSuffixStart = stem.length();
        while (hashSuffixStart > 0 && isHashCharacter(stem.charAt(hashSuffixStart - 1))) {
            hashSuffixStart--;
        }

        int firstDelimiter = Math.max(1, hashSuffixStart - 1);
        int lastDelimiter = stem.length() - 9;
        for (int index = firstDelimiter; index <= lastDelimiter; index++) {
            if (stem.charAt(index) == '-') {
                return true;
            }
        }
        return false;
    }

    private boolean isSupportedExtension(String extension) {
        return switch (extension) {
            case "js", "css", "svg", "woff2", "png", "webp" -> true;
            default -> false;
        };
    }

    private boolean isHashCharacter(char character) {
        return character >= 'A' && character <= 'Z'
                || character >= 'a' && character <= 'z'
                || character >= '0' && character <= '9'
                || character == '_' || character == '-';
    }
}
