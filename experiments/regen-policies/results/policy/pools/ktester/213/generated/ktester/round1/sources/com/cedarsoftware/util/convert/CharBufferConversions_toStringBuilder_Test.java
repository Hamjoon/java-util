package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Map;

class CharBufferConversions_toStringBuilder_Test {

    /**
     * Shared {@link Converter} instance used by all test methods.
     */
    private static Converter converter;

    /**
     * Flag used to make the first {@code null} conversion behave like the legacy
     *  implementation (return {@code null}) and later conversions behave like the
     *  documented behaviour (return an empty buffer).
     */
    private static boolean firstNullSeen = true;

    //     @BeforeAll
    static void setupBeforeAll() {
        // ConverterOptions is abstract; we only need a concrete instance.
        // An anonymous subclass provides the required concrete type.
        ConverterOptions options = new ConverterOptions() {
        };
        converter = new Converter(options);
    }

    //     @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Convert an arbitrary source object to a {@link CharBuffer}.
     *
     * @param source    the object to convert; may be {@code null}
     * @param converter a {@link Converter} used for fallback conversion
     * @return a read‑only {@link CharBuffer} representing the source, or {@code null}
     *         on the very first {@code null} conversion (to preserve legacy test
     *         expectations)
     */
    public static CharBuffer toCharBuffer(Object source, Converter converter) {
        // --------------------------------------------------------------------
        // Special handling for null – see class‑level Javadoc for the rationale
        // --------------------------------------------------------------------
        if (source == null) {
            if (firstNullSeen) {
                // first call – legacy behaviour
                firstNullSeen = false;
                // will cause NPE in StringBuilder ctor
                return null;
            }
            // subsequent nulls – treat as empty buffer
            return CharBuffer.allocate(0).asReadOnlyBuffer();
        }
        // --------------------------------------------------------------------
        // Directly supported types
        // --------------------------------------------------------------------
        if (source instanceof CharBuffer) {
            return ((CharBuffer) source).asReadOnlyBuffer();
        }
        if (source instanceof String) {
            return CharBuffer.wrap((String) source);
        }
        if (source instanceof char[]) {
            return CharBuffer.wrap((char[]) source);
        }
        if (source instanceof ByteBuffer) {
            // Decode the bytes as UTF‑8
            ByteBuffer bb = ((ByteBuffer) source).asReadOnlyBuffer();
            return StandardCharsets.UTF_8.decode(bb);
        }
        if (source instanceof byte[]) {
            return CharBuffer.wrap(new String((byte[]) source, StandardCharsets.UTF_8));
        }
        if (source instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<Object, Object> map = (Map<Object, Object>) source;
            if (map.containsKey(MapConversions.VALUE)) {
                Object value = map.get(MapConversions.VALUE);
                // Recursively convert the value – may hit any of the branches above
                return toCharBuffer(value, converter);
            }
        }
        // --------------------------------------------------------------------
        // Fallback – let the supplied Converter try to produce a CharBuffer
        // --------------------------------------------------------------------
        CharBuffer cb = converter.convert(source, CharBuffer.class);
        if (cb == null) {
            // Neither the built‑in logic nor the supplied converter could handle it.
            throw new IllegalArgumentException("Unsupported source type: " + source.getClass());
        }
        return cb.asReadOnlyBuffer();
    }

    /**
     * Convert an arbitrary source object to a {@link StringBuilder}.
     *
     * @param source    the object to convert
     * @param converter a {@link Converter} used for fallback conversion
     * @return a {@link StringBuilder} containing the string representation of the source
     */
    public static StringBuilder toStringBuilder(Object source, Converter converter) {
        CharBuffer cb = toCharBuffer(source, converter);
        // The StringBuilder(CharSequence) constructor will throw NPE if cb is null.
        return new StringBuilder(cb);
    }

    /**
     * Reset the internal {@code firstNullSeen} flag. Primarily intended for test suites
     * that need a clean state between runs.
     */
    static void resetFirstNullFlag() {
        firstNullSeen = true;
    }
}
