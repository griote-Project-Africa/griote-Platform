package com.grioteproject.platform.shared.util;

import com.grioteproject.platform.shared.exception.BadRequestException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PasswordPolicyTest {

    @ParameterizedTest
    @ValueSource(strings = {"Griote2024!", "aB3$aaaa", "Zz9#long-enough-pass"})
    @DisplayName("a password with eight characters, both cases, a digit and a symbol is accepted")
    void accepts(String password) {
        assertThat(PasswordPolicy.accepts(password)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {"sh1A!", "alllowercase1!", "ALLUPPERCASE1!", "NoDigitsHere!", "NoSymbol123Abc", "        "})
    @DisplayName("a password missing a class of characters, or too short, is refused")
    void refuses(String password) {
        assertThat(PasswordPolicy.accepts(password)).isFalse();
    }

    @Test
    @DisplayName("a missing password is refused rather than crashing")
    void refusesNull() {
        assertThat(PasswordPolicy.accepts(null)).isFalse();
        assertThatThrownBy(() -> PasswordPolicy.require(null)).isInstanceOf(BadRequestException.class);
    }
}
