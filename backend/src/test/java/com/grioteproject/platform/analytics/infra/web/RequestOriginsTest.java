package com.grioteproject.platform.analytics.infra.web;

import com.grioteproject.platform.analytics.domain.model.Origin;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.assertj.core.api.Assertions.assertThat;

class RequestOriginsTest {

    @AfterEach
    void clear() {
        RequestContextHolder.resetRequestAttributes();
    }

    private static MockHttpServletRequest request(String address) {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setRemoteAddr(address);
        return request;
    }

    @Test
    @DisplayName("the address, the agent and the country stated by the CDN are read")
    void reads() {
        MockHttpServletRequest request = request("203.0.113.9");
        request.addHeader("User-Agent", "Mozilla/5.0");
        request.addHeader("CF-IPCountry", "cm");

        assertThat(RequestOrigins.of(request)).isEqualTo(new Origin("203.0.113.9", "CM", "Mozilla/5.0"));
    }

    @Test
    @DisplayName("an IPv4-mapped IPv6 address is shown as IPv4, a real IPv6 address is kept")
    void addresses() {
        assertThat(RequestOrigins.of(request("::ffff:198.51.100.7")).ip()).isEqualTo("198.51.100.7");
        assertThat(RequestOrigins.of(request("2001:db8::1")).ip()).isEqualTo("2001:db8::1");
    }

    @Test
    @DisplayName("something that is not an address is not kept")
    void garbageAddress() {
        assertThat(RequestOrigins.of(request("evil'; DROP TABLE x")).ip()).isNull();
    }

    @Test
    @DisplayName("an unknown or malformed country header means no country")
    void countries() {
        MockHttpServletRequest unknown = request("1.1.1.1");
        unknown.addHeader("CF-IPCountry", "XX");
        MockHttpServletRequest tor = request("1.1.1.1");
        tor.addHeader("CF-IPCountry", "T1");
        MockHttpServletRequest malformed = request("1.1.1.1");
        malformed.addHeader("CF-IPCountry", "France");
        MockHttpServletRequest fallback = request("1.1.1.1");
        fallback.addHeader("X-Country-Code", "fr");

        assertThat(RequestOrigins.of(unknown).countryCode()).isNull();
        assertThat(RequestOrigins.of(tor).countryCode()).isNull();
        assertThat(RequestOrigins.of(malformed).countryCode()).isNull();
        assertThat(RequestOrigins.of(fallback).countryCode()).isEqualTo("FR");
        assertThat(RequestOrigins.of(request("1.1.1.1")).countryCode()).isNull();
    }

    @Test
    @DisplayName("the current origin is the request of this thread, and unknown outside any request")
    void current() {
        assertThat(RequestOrigins.current()).isEqualTo(Origin.unknown());

        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request("203.0.113.9")));

        assertThat(RequestOrigins.current().ip()).isEqualTo("203.0.113.9");
    }
}
