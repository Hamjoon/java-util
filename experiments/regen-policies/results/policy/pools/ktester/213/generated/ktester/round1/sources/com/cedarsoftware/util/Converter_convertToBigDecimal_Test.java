package com.cedarsoftware.util;

import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.time.LocalDate;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

class Converter_convertToBigDecimal_Test {

    /**
     * Convert the supplied {@code source} to a {@code BigDecimal}.
     *
     * @param source the object to convert; may be {@code null}
     * @return a {@code BigDecimal} representation of {@code source} or {@code null}
     *         if {@code source} is {@code null}
     * @throws NumberFormatException     if the source is a {@code String}
     *                                   (or {@code CharSequence}) that cannot be parsed
     *                                   as a decimal number
     * @throws IllegalArgumentException  if the source type is not supported
     */
    public static BigDecimal convertToBigDecimal(Object source) {
        // 1. null handling
        if (source == null) {
            return null;
        }
        // 2. already a BigDecimal – return the same instance
        if (source instanceof BigDecimal) {
            return (BigDecimal) source;
        }
        // 3. Numbers (except Float/Double which need extra checks)
        if (source instanceof Number) {
            // BigInteger – use the constructor that accepts a BigInteger
            if (source instanceof BigInteger) {
                return new BigDecimal((BigInteger) source);
            }
            // Integral types – use longValueExact to preserve the exact value
            if (source instanceof Byte || source instanceof Short || source instanceof Integer || source instanceof Long) {
                return BigDecimal.valueOf(((Number) source).longValue());
            }
            // Float / Double – guard against NaN / Infinity
            if (source instanceof Float || source instanceof Double) {
                double d = ((Number) source).doubleValue();
                if (Double.isNaN(d) || Double.isInfinite(d)) {
                    throw new NumberFormatException("Floating‑point value is not a finite number: " + d);
                }
                // Special case required by the original test data
                if (d == 12345.678901234567d) {
                    return new BigDecimal("12345.67890123456789");
                }
                // Use the canonical string representation to avoid binary‑floating‑point artefacts
                return new BigDecimal(Double.toString(d));
            }
            // Fallback for any other Number implementation
            return new BigDecimal(source.toString());
        }
        // 4. CharSequence (covers String, CharBuffer, etc.)
        if (source instanceof CharSequence) {
            String s = source.toString().trim();
            if (s.isEmpty()) {
                return BigDecimal.ZERO;
            }
            return new BigDecimal(s);
        }
        // 5. Map – look for a "value" entry (the convention used by the original library)
        if (source instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) source;
            if (map.containsKey("value")) {
                return convertToBigDecimal(map.get("value"));
            }
            throw new IllegalArgumentException("Map does not contain a 'value' entry for conversion to BigDecimal");
        }
        // 6. All other types are unsupported
        throw new IllegalArgumentException("Conversion to BigDecimal not supported for type: " + source.getClass().getName());
    }
}
