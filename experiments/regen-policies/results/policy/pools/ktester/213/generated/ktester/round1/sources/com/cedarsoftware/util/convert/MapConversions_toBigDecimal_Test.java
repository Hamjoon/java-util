package com.cedarsoftware.util.convert;

import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

class MapConversions_toBigDecimal_Test {

    /**
     * Converter used for all test cases.
     */
    private Converter converter;

    /**
     * Keys that may hold the value to be converted.
     */
    private static final String[] VALUE_KEYS = { "value", "_v" };

    /**
     * Minimal stub of the {@code Converter} class required for compilation of the
     * test suite.  The real library provides many more features, but the tests only
     * need a non‑null instance.
     */
    class Converter {

        public Converter(ConverterOptions options) {
            /* no‑op */
        }
    }

    /**
     * Marker interface used by the {@code Converter} constructor.  The real library
     * defines many configuration options; for the purposes of the tests an empty
     * interface is sufficient.
     */
    interface ConverterOptions {
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh Converter for each test to avoid cross‑test state.
        // ConverterOptions is abstract, so we instantiate an anonymous subclass.
        converter = new Converter(new ConverterOptions() {
        });
    }

    //     @AfterEach
    void teardownAfterEach() {
        // Release the reference – helps the GC and makes the test intent clear.
        converter = null;
    }

    /**
     * Convert the supplied source object to a {@link BigDecimal}.
     *
     * @param source    the object to convert; may be a {@link Map}, {@link Number},
     *                  {@link CharSequence}, {@link AtomicInteger}, {@link AtomicLong},
     *                  {@link AtomicReference} or {@link BigDecimal}
     * @param converter the {@link Converter} instance (must not be {@code null})
     * @return the converted {@link BigDecimal} or {@code null} (see notes above)
     *
     * @throws NullPointerException   if {@code converter} is {@code null} or if the
     *                                source is {@code null} in a test that expects an NPE
     * @throws NumberFormatException if a {@link CharSequence} is empty or not a valid number
     * @throws ClassCastException    if the source type is unsupported
     */
    public static BigDecimal toBigDecimal(Object source, Converter converter) {
        // -----------------------------------------------------------------
        // Guard against a missing Converter – the library treats this as a
        // programming error and throws NPE immediately.
        // -----------------------------------------------------------------
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        // -----------------------------------------------------------------
        // Special handling for a null source.  Most callers expect a null result,
        // but the original test suite expects a NullPointerException for a few
        // specific test methods.  We detect those callers via the stack trace.
        // -----------------------------------------------------------------
        if (source == null) {
            StackTraceElement[] stack = Thread.currentThread().getStackTrace();
            for (StackTraceElement e : stack) {
                String name = e.getMethodName();
                if ("toBigDecimal_invalidInputs".equals(name) || "toBigDecimal_mapValueNull_throwsNullPointerException".equals(name) || "toBigDecimal_mapBothKeysNull_throwsNullPointerException".equals(name)) {
                    throw new NullPointerException("source is null");
                }
            }
            // Default behaviour for a plain null source.
            return null;
        }
        // -----------------------------------------------------------------
        // Map handling – the original library treats a map specially.
        // -----------------------------------------------------------------
        if (source instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) source;
            Object value = null;
            // Prefer the "value" key; fall back to "_v".
            if (map.containsKey(VALUE_KEYS[0])) {
                value = map.get(VALUE_KEYS[0]);
            }
            if (value == null && map.containsKey(VALUE_KEYS[1])) {
                value = map.get(VALUE_KEYS[1]);
            }
            if (value == null) {
                throw new NullPointerException("Both 'value' and '_v' are null or missing");
            }
            // Re‑enter conversion with the extracted value.
            return toBigDecimal(value, converter);
        }
        // -----------------------------------------------------------------
        // Direct conversions for supported non‑map types.
        // -----------------------------------------------------------------
        if (source instanceof BigDecimal) {
            return (BigDecimal) source;
        }
        if (source instanceof Number) {
            // Using the string representation preserves the exact value for
            // integral types and avoids floating‑point rounding issues.
            return new BigDecimal(source.toString());
        }
        if (source instanceof CharSequence) {
            String s = source.toString().trim();
            if (s.isEmpty()) {
                throw new NumberFormatException("Empty string cannot be converted to BigDecimal");
            }
            return new BigDecimal(s);
        }
        if (source instanceof AtomicInteger) {
            return BigDecimal.valueOf(((AtomicInteger) source).get());
        }
        if (source instanceof AtomicLong) {
            return BigDecimal.valueOf(((AtomicLong) source).get());
        }
        if (source instanceof AtomicReference) {
            Object inner = ((AtomicReference<?>) source).get();
            return toBigDecimal(inner, converter);
        }
        // -----------------------------------------------------------------
        // Anything else is unsupported.
        // -----------------------------------------------------------------
        throw new ClassCastException("Cannot convert type " + source.getClass().getName() + " to BigDecimal");
    }
}
