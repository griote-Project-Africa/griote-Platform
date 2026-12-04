package com.grioteproject.platform.account.domain.port;

import java.time.Instant;

/** Slows down someone guessing a password: too many failures for one address, and it is refused for a while. */
public interface LoginThrottle {

    /** True while this key has failed too often recently, even for a right password. */
    boolean blocked(String key, Instant now);

    void failed(String key, Instant now);

    /** A right password forgives the failures before it. */
    void succeeded(String key);
}
