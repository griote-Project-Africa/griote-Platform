package com.grioteproject.platform.analytics.infra.web;

import com.grioteproject.platform.analytics.domain.model.Origin;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Reads where a request came from. The address is the one the server resolved (behind the proxy,
 * its forwarded-header handling decides who is trusted); the country is only known when something in
 * front of the application, such as a CDN, states it in a header: there is no geolocation here.
 */
public final class RequestOrigins {

    private static final Pattern ADDRESS = Pattern.compile("[0-9a-fA-F:.]{2,45}");
    private static final Pattern COUNTRY = Pattern.compile("[A-Za-z]{2}");
    private static final String[] COUNTRY_HEADERS = {"CF-IPCountry", "X-Country-Code"};
    // Not countries: Cloudflare's "unknown" and "Tor" codes.
    private static final java.util.Set<String> NOT_A_COUNTRY = java.util.Set.of("XX", "T1");

    private RequestOrigins() {
    }

    /** The request being handled by this thread, or an unknown origin outside any request. */
    public static Origin current() {
        if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attributes) {
            return of(attributes.getRequest());
        }
        return Origin.unknown();
    }

    public static Origin of(HttpServletRequest request) {
        return new Origin(address(request.getRemoteAddr()), country(request), request.getHeader("User-Agent"));
    }

    private static String address(String raw) {
        if (raw == null) return null;
        String ip = raw.startsWith("::ffff:") ? raw.substring(7) : raw;
        return ADDRESS.matcher(ip).matches() ? ip : null;
    }

    private static String country(HttpServletRequest request) {
        for (String header : COUNTRY_HEADERS) {
            String value = request.getHeader(header);
            if (value != null && COUNTRY.matcher(value.trim()).matches()) {
                String code = value.trim().toUpperCase(Locale.ROOT);
                if (!NOT_A_COUNTRY.contains(code)) return code;
            }
        }
        return null;
    }
}
