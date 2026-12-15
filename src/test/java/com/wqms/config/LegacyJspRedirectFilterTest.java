package com.wqms.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import static org.junit.jupiter.api.Assertions.*;

class LegacyJspRedirectFilterTest {
    @Test void getPreservesContextPathAndQuery() throws Exception {
        var request = new MockHttpServletRequest("GET", "/portal/complaint-details.jsp");
        request.setContextPath("/portal"); request.setQueryString("id=7");
        var response = new MockHttpServletResponse();
        new LegacyJspRedirectFilter().doFilter(request, response, new MockFilterChain());
        assertEquals(302, response.getStatus());
        assertEquals("/portal/complaint-details?id=7", response.getHeader("Location"));
    }
    @Test void postKeepsMethodAndBodyVia307() throws Exception {
        var request = new MockHttpServletRequest("POST", "/user-login.jsp");
        var response = new MockHttpServletResponse();
        new LegacyJspRedirectFilter().doFilter(request, response, new MockFilterChain());
        assertEquals(307, response.getStatus());
        assertEquals("/user-login", response.getHeader("Location"));
    }
    @Test void canonicalAndInternalViewPathsAreNotRedirected() throws Exception {
        for (String path : new String[]{"/user-login", "/WEB-INF/jsp/user-login.jsp"}) {
            var request = new MockHttpServletRequest("GET", path);
            var response = new MockHttpServletResponse();
            var chain = new MockFilterChain();
            new LegacyJspRedirectFilter().doFilter(request, response, chain);
            assertEquals(request, chain.getRequest());
            assertNull(response.getHeader("Location"));
        }
    }
}
