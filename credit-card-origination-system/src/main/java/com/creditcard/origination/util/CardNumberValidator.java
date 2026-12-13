package com.creditcard.origination.util;

import java.util.regex.Pattern;

public final class CardNumberValidator {

    private static final Pattern SIXTEEN_DIGITS = Pattern.compile("^\\d{16}$");
    private static final Pattern FIFTEEN_DIGITS = Pattern.compile("^\\d{15}$");

    private CardNumberValidator() {
    }

    public static boolean isValid(String cardNumber) {
        return isValidFormat(cardNumber) && isValidLuhn(cardNumber);
    }

    public static boolean isValidFormat(String cardNumber) {
        return cardNumber != null && SIXTEEN_DIGITS.matcher(cardNumber).matches();
    }

    public static boolean isValidLuhn(String cardNumber) {
        if (!isValidFormat(cardNumber)) {
            return false;
        }
        int sum = 0;
        boolean doubleDigit = false;
        for (int i = cardNumber.length() - 1; i >= 0; i--) {
            int digit = cardNumber.charAt(i) - '0';
            if (doubleDigit) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            doubleDigit = !doubleDigit;
        }
        return sum % 10 == 0;
    }

    public static int calculateLuhnCheckDigit(String first15Digits) {
        if (first15Digits == null || !FIFTEEN_DIGITS.matcher(first15Digits).matches()) {
            throw new IllegalArgumentException("Expected exactly 15 numeric digits to compute Luhn check digit.");
        }
        int sum = 0;
        boolean doubleDigit = true;
        for (int i = first15Digits.length() - 1; i >= 0; i--) {
            int digit = first15Digits.charAt(i) - '0';
            if (doubleDigit) {
                digit *= 2;
                if (digit > 9) {
                    digit -= 9;
                }
            }
            sum += digit;
            doubleDigit = !doubleDigit;
        }
        return (10 - (sum % 10)) % 10;
    }
}
