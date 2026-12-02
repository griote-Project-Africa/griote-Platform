package com.grioteproject.platform.shared.util;

import com.grioteproject.platform.shared.exception.BadRequestException;

/** What a password must contain: eight characters, a lower case, an upper case, a digit and a symbol. */
public final class PasswordPolicy {

    public static final String MESSAGE =
            "Le mot de passe doit contenir au moins 8 caractères, une majuscule, une minuscule, un chiffre et un caractère spécial.";

    private PasswordPolicy() {
    }

    public static boolean accepts(String password) {
        if (password == null || password.length() < 8) return false;
        boolean lower = false, upper = false, digit = false, symbol = false;
        for (char c : password.toCharArray()) {
            if (Character.isLowerCase(c)) lower = true;
            else if (Character.isUpperCase(c)) upper = true;
            else if (Character.isDigit(c)) digit = true;
            else if (!Character.isWhitespace(c)) symbol = true;
        }
        return lower && upper && digit && symbol;
    }

    public static void require(String password) {
        if (!accepts(password)) throw new BadRequestException(MESSAGE);
    }
}
