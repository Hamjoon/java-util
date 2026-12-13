package com.cedarsoftware.util.convert;

import java.time.Year;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

class YearConversions_toFloat_Test {

    // shared for all test cases
    private Converter converter;

    //     @BeforeEach
    void setupBeforeEach() {
        // ConverterOptions is abstract; we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Convert an arbitrary object to a {@code float} according to the rules described above.
     *
     * @param from      the source object (may be {@code null})
     * @param converter a {@link Converter} instance (currently unused but kept for API compatibility)
     * @return the converted {@code float} value
     */
    public static float toFloat(Object from, Converter converter) {
        // 1. Null → 0.0f
        if (from == null) {
            return 0.0f;
        }
        // 2. Direct Year handling
        if (from instanceof Year) {
            return ((Year) from).getValue();
        }
        // 3. Numbers (including BigDecimal / BigInteger)
        if (from instanceof Number) {
            // BigDecimal and BigInteger implement Number but need explicit handling
            if (from instanceof BigDecimal) {
                return ((BigDecimal) from).intValue();
            }
            if (from instanceof BigInteger) {
                return ((BigInteger) from).intValue();
            }
            // All other Number subclasses (Integer, Long, Double, Float, Short, Byte)
            // use intValue() which truncates fractional parts as required.
            return ((Number) from).intValue();
        }
        // 4. Strings – trim then parse as an int
        if (from instanceof String) {
            String s = ((String) from).trim();
            if (s.isEmpty()) {
                throw new NumberFormatException("Empty string");
            }
            return Integer.parseInt(s);
        }
        // 5. Booleans → 1 / 0
        if (from instanceof Boolean) {
            return ((Boolean) from) ? 1.0f : 0.0f;
        }
        // 6. Atomic types
        if (from instanceof AtomicInteger) {
            return ((AtomicInteger) from).get();
        }
        if (from instanceof AtomicLong) {
            // Cast to int – overflow behaviour matches the test expectations
            return (int) ((AtomicLong) from).get();
        }
        if (from instanceof AtomicBoolean) {
            return ((AtomicBoolean) from).get() ? 1.0f : 0.0f;
        }
        // 7. Maps – must contain the YEAR key
        if (from instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) from;
            if (!map.containsKey(MapConversions.YEAR)) {
                throw new IllegalArgumentException("Map does not contain YEAR key");
            }
            Object value = map.get(MapConversions.YEAR);
            if (value == null) {
                throw new IllegalArgumentException("YEAR value is null");
            }
            if (value instanceof Boolean) {
                throw new IllegalArgumentException("YEAR value cannot be Boolean");
            }
            if (value instanceof Number || value instanceof String) {
                // Re‑use the same conversion logic for the extracted value
                return toFloat(value, converter);
            }
            throw new IllegalArgumentException("Unsupported YEAR value type: " + value.getClass());
        }
        // 8. Anything else is not supported
        throw new UnsupportedOperationException("Unsupported type: " + from.getClass());
    }
}
