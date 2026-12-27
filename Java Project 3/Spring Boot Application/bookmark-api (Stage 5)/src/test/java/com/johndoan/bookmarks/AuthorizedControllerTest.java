package com.johndoan.bookmarks;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * /authorized is public and repeats part of its own URL back to the visitor, so
 * these tests send markup and check that a browser would only ever show it as text.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AuthorizedControllerTest {

    /** What a real browser sends. It prefers HTML, which is what made this exploitable. */
    private static final String BROWSER_ACCEPT = "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8";

    @Autowired
    private MockMvc mockMvc;

    @Test
    void markupInTheErrorIsNotSentAsHtml() throws Exception {
        mockMvc.perform(get("/authorized")
                        .param("error", "<script>alert(1)</script>")
                        .header("Accept", BROWSER_ACCEPT))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string(not(containsString("<"))));
    }

    @Test
    void markupInTheCodeIsNotSentAsHtml() throws Exception {
        mockMvc.perform(get("/authorized")
                        .param("code", "<b>x</b>")
                        .header("Accept", BROWSER_ACCEPT))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.TEXT_PLAIN))
                .andExpect(content().string(not(containsString("<"))));
    }

    @Test
    void ordinaryRedirectsStillShowTheirMessage() throws Exception {
        mockMvc.perform(get("/authorized").param("error", "access_denied").header("Accept", BROWSER_ACCEPT))
                .andExpect(content().string("Authorization failed: access_denied"));
        mockMvc.perform(get("/authorized").param("code", "abcdefghijklmnop").header("Accept", BROWSER_ACCEPT))
                .andExpect(content().string(containsString("Authorization code received (abcdefghijkl...)")));
    }
}
