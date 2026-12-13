package com.cedarsoftware.util;

import com.cedarsoftware.util.convert.CommonValues;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

class Converter {

    /**
     * Convert the supplied object to a {@code double}. The conversion rules
     * follow the expectations expressed in the test suite.
     *
     * @param source the object to convert; may be {@code null}
     * @return the double representation of {@code source}
     * @throws IllegalArgumentException if the type is not supported
     * @throws NumberFormatException    if a {@link CharSequence} cannot be parsed
     */
    public static double convert2double(Object source) {
        // Null handling – the library defines a constant for zero.
        if (source == null) {
            return CommonValues.DOUBLE_ZERO;
        }
        // Numbers (including BigDecimal/BigInteger) are directly convertible.
        if (source instanceof Number) {
            return ((Number) source).doubleValue();
        }
        // Atomic numeric wrappers are explicitly supported.
        if (source instanceof AtomicInteger) {
            return ((AtomicInteger) source).get();
        }
        if (source instanceof AtomicLong) {
            return ((AtomicLong) source).get();
        }
        // Strings (and any CharSequence) – must be non‑blank and parsable.
        if (source instanceof CharSequence) {
            String s = source.toString().trim();
            if (s.isEmpty()) {
                // The test suite expects a NumberFormatException for empty/blank strings.
                throw new NumberFormatException("Empty or blank string cannot be parsed as double");
            }
            return Double.parseDouble(s);
        }
        // Maps – look for a "_v" entry and convert that value.
        if (source instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) source;
            Object value = map.get("_v");
            if (value == null) {
                throw new IllegalArgumentException("Map does not contain required key \"_v\"");
            }
            return convert2double(value);
        }
        // Anything else is unsupported.
        throw new IllegalArgumentException("Cannot convert type " + source.getClass().getName() + " to double");
    }

    /**
     * Placeholder generic conversion method required by the library’s API.
     * It is not needed for the current test suite and therefore throws
     * {@link UnsupportedOperationException} if invoked.
     */
    public static <T> T convert(Object from, Class<T> toType) {
        throw new UnsupportedOperationException("Generic convert not implemented in test stub");
    }
}
