package com.spendwise.apigateway.config;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import org.springframework.security.web.server.csrf.CookieServerCsrfTokenRepository;

import static org.assertj.core.api.Assertions.assertThat;

class CsrfCookieDomainTest {

    @Test
    void awsPutsTheCookieOnTheParentDomain() {
        assertThat(csrfCookie("spendwise.one").getDomain()).isEqualTo("spendwise.one");
    }

    @Test
    void localKeepsTheCookieHostOnly() {
        assertThat(csrfCookie(null).getDomain()).isNull();
        assertThat(csrfCookie(" ").getDomain()).isNull();
    }

    // The XSRF-TOKEN cookie the gateway writes on a response, for a given csrf-cookie-domain
    private static ResponseCookie csrfCookie(String domain) {
        GatewaySecurityProperties properties = new GatewaySecurityProperties();
        properties.setCsrfCookieDomain(domain);
        CookieServerCsrfTokenRepository repository = SecurityConfig.csrfTokenRepository(properties.getCsrfCookieDomain());
        MockServerWebExchange exchange = MockServerWebExchange.from(
                MockServerHttpRequest.get("https://api-dev.spendwise.one/bff/user"));
        repository.generateToken(exchange).flatMap(token -> repository.saveToken(exchange, token)).block();
        return exchange.getResponse().getCookies().getFirst("XSRF-TOKEN");
    }
}
