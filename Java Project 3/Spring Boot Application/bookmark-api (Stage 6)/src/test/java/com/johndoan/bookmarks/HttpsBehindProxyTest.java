package com.johndoan.bookmarks;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Cloud Run ends HTTPS at its edge and passes plain HTTP to the container. The
 * k8s profile has to honour the forwarded headers, or the login addresses come out
 * as http:// and browser login breaks. Spring Boot ignores a setting it does not
 * recognise, so a renamed property would only show up on the live site.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("k8s")
class HttpsBehindProxyTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void loginAddressesUseHttpsBehindTheProxy() throws Exception {
        mockMvc.perform(get("/.well-known/oauth-authorization-server")
                        .header("X-Forwarded-Proto", "https")
                        .header("X-Forwarded-Host", "demo.example"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.issuer").value("https://demo.example"))
                .andExpect(jsonPath("$.token_endpoint").value("https://demo.example/oauth2/token"));
    }
}
