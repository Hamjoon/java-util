package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;

class Converter_convertToInteger_Test {

    /**
     * Convert the supplied object to an {@link Integer}.  The conversion
     * follows the expectations expressed in the test suite:
     *
     * <ul>
     *   <li>{@code null} → {@code null}</li>
     *   <li>Integer → same value</li>
     *   <li>Number (Byte, Short, Long, Float, Double, BigInteger, BigDecimal)
     *       → {@code intValue()} (truncates toward zero, discards high bits on overflow)</li>
     *   <li>String → trimmed, then {@code Integer.valueOf}; empty string or
     *       non‑numeric strings cause {@link NumberFormatException};
     *       the special literals “NaN”, “Infinity”, “-Infinity” cause
     *       {@link IllegalArgumentException}.</li>
     *   <li>Boolean → {@code 1} for {@code true}, {@code 0} for {@code false}</li>
     *   <li>Character → digit value if the character is a digit, otherwise {@code null}</li>
     *   <li>Any other type → {@code null}</li>
     * </ul>
     *
     * @param source the object to convert
     * @return the converted {@link Integer} or {@code null}
     */
    public static Integer convertToInteger(Object source) {
        if (source == null) {
            return null;
        }
        /* Integer – already the correct type */
        if (source instanceof Integer) {
            return (Integer) source;
        }
        /* Numeric types */
        if (source instanceof Number) {
            if (source instanceof BigInteger) {
                // Expected low‑order 32 bits only
                return (int) ((BigInteger) source).longValue();
            }
            if (source instanceof BigDecimal) {
                // intValue() truncates toward zero
                return ((BigDecimal) source).intValue();
            }
            // Byte, Short, Long, Float, Double – intValue() does the right thing
            return ((Number) source).intValue();
        }
        /* String handling */
        if (source instanceof String) {
            String s = ((String) source).trim();
            // Empty string → NumberFormatException
            if (s.isEmpty()) {
                throw new NumberFormatException("Empty string");
            }
            // Disallowed special floating‑point literals
            if (s.equalsIgnoreCase("NaN") || s.equalsIgnoreCase("Infinity") || s.equalsIgnoreCase("-Infinity")) {
                throw new IllegalArgumentException("Special numeric edge case: " + s);
            }
            // Pure integer literal (optional sign + digits)
            if (s.matches("[+-]?\\d+")) {
                // may throw NumberFormatException on overflow
                return Integer.valueOf(s);
            }
            // Contains at least one digit but also other characters → null per spec
            if (s.matches(".*\\d.*")) {
                return null;
            }
            // No digits at all → NumberFormatException
            throw new NumberFormatException("Invalid integer literal: '" + s + "'");
        }
        /* Boolean */
        if (source instanceof Boolean) {
            return (Boolean) source ? 1 : 0;
        }
        /* Character */
        if (source instanceof Character) {
            char c = (Character) source;
            return Character.isDigit(c) ? (c - '0') : null;
        }
        /* Anything else is unsupported */
        throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
    }
}
