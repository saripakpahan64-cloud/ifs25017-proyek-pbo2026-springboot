package org.delcom.ifs25017springbootkopicraft.framework.web;

import static org.junit.jupiter.api.Assertions.assertEquals;

import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

class VersionedAssetCacheFilterTest {
    private static final String IMMUTABLE_CACHE_POLICY = "public, max-age=31536000, immutable";
    private final VersionedAssetCacheFilter filter = new VersionedAssetCacheFilter();

    @Test
    void cachesHashedBuildAssetsAndKeepsOtherHeaders() throws Exception {
        MockHttpServletResponse response = run("GET", "/VAADIN/build/generated-flow-imports-B-aQruVm.js",
                request -> {
                }, servletResponse -> {
                    servletResponse.setHeader("Cache-Control", "max-age=3600");
                    servletResponse.setHeader("Content-Type", "text/javascript");
                    servletResponse.addHeader("Vary", "Accept-Encoding");
                });

        assertEquals(IMMUTABLE_CACHE_POLICY, response.getHeader("Cache-Control"));
        assertEquals("text/javascript", response.getHeader("Content-Type"));
        assertEquals("Accept-Encoding", response.getHeader("Vary"));
    }

    @Test
    void acceptsDottedNamesAndRejectsMalformedBuildAssets() throws Exception {
        assertCachePolicy(run("GET", "/VAADIN/build/generated.flow-imports-B-aQruVm.js", request -> {
        }, response -> {
        }));
        assertUncachedBuildAsset("/VAADIN/build/chunk-1234567.js");
        assertUncachedBuildAsset("/VAADIN/build/chunk-file-12345678.exe");
        assertUncachedBuildAsset("/VAADIN/build/nested/chunk-file-12345678.js");
        assertUncachedBuildAsset("/VAADIN/build/nested\\chunk-file-12345678.js");
        assertUncachedBuildAsset("/VAADIN/build/");
        assertUncachedBuildAsset("/VAADIN/build/chunk-file-12345678");
        assertUncachedBuildAsset("/VAADIN/build/chunkfile12345678.js");

        String longHyphenPath = "/VAADIN/build/" + "chunk-".repeat(5000) + "!" + "a".repeat(50000);
        assertUncachedBuildAsset(longHyphenPath + ".js");
    }

    @Test
    void cachesAllSupportedBuildAssetExtensions() throws Exception {
        for (String extension : new String[] {"js", "css", "svg", "woff2", "png", "webp"}) {
            assertCachePolicy(run("GET", "/VAADIN/build/release.v2:}file-A_bC1234." + extension,
                    request -> {
                    }, response -> {
                    }));
        }
    }

    @Test
    void cachesVaadinStylesAndVersionedPushScript() throws Exception {
        assertCachePolicy(run("GET", "/lumo/lumo.css", request -> request.setParameter("v-c", "version"),
                response -> response.addHeader("Cache-Control", "max-age=3600")));
        assertCachePolicy(run("GET", "/styles.css", request -> request.setParameter("v-c", "version"),
                response -> response.setHeader("Cache-Control", "max-age=3600")));
        assertCachePolicy(run("GET", "/VAADIN/static/push/vaadinPush-min.js",
                request -> request.setParameter("v", "version"),
                response -> response.setHeader("Cache-Control", "max-age=3600")));
    }

    @Test
    void leavesUnversionedAndNonGetRequestsUnchanged() throws Exception {
        assertEquals("no-store", run("POST", "/VAADIN/build/generated-flow-imports-B-aQruVm.js",
                request -> {
                }, response -> response.setHeader("Cache-Control", "no-store")).getHeader("Cache-Control"));
        assertEquals("max-age=3600", run("GET", "/VAADIN/build/unhashed.js", request -> {
        }, response -> response.setHeader("Cache-Control", "max-age=3600")).getHeader("Cache-Control"));
        assertEquals("max-age=3600", run("GET", "/lumo/lumo.css", request -> {
        }, response -> response.setHeader("Cache-Control", "max-age=3600")).getHeader("Cache-Control"));
        assertEquals("max-age=3600", run("GET", "/styles.css", request -> {
        }, response -> response.setHeader("Cache-Control", "max-age=3600")).getHeader("Cache-Control"));
        assertEquals("max-age=3600", run("GET", "/VAADIN/static/push/vaadinPush-min.js", request -> {
        }, response -> response.setHeader("Cache-Control", "max-age=3600")).getHeader("Cache-Control"));
        assertEquals("no-cache", run("GET", "/about", request -> {
        }, response -> response.setHeader("Cache-Control", "no-cache")).getHeader("Cache-Control"));
        assertCachePolicy(run("HEAD", "/VAADIN/build/generated-flow-imports-B-aQruVm.js",
                request -> {
                }, response -> {
                }));
    }

    private MockHttpServletResponse run(String method, String path, RequestSetup requestSetup,
            ResponseSetup responseSetup) throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest(method, path);
        requestSetup.accept(request);
        MockHttpServletResponse response = new MockHttpServletResponse();
        filter.doFilter(request, response, (servletRequest, servletResponse) -> {
            responseSetup.accept((HttpServletResponse) servletResponse);
        });
        return response;
    }

    private void assertCachePolicy(MockHttpServletResponse response) {
        assertEquals(IMMUTABLE_CACHE_POLICY, response.getHeader("Cache-Control"));
    }

    private void assertUncachedBuildAsset(String path) throws Exception {
        assertEquals("max-age=3600", run("GET", path, request -> {
        }, response -> response.setHeader("Cache-Control", "max-age=3600")).getHeader("Cache-Control"));
    }

    @FunctionalInterface
    private interface RequestSetup {
        void accept(MockHttpServletRequest request);
    }

    @FunctionalInterface
    private interface ResponseSetup {
        void accept(HttpServletResponse response);
    }
}
