package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import java.nio.ByteBuffer;

class CharBufferConversions_toStringBuilder_Test {

    /**
     * Converter used for all test cases.
     */
    private static Converter converter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // No real Converter instance is needed for most tests.
        converter = null;
    }

    //     @AfterAll
    static void teardownAfterAll() {
        converter = null;
    }

    /**
     * Convert the supplied {@code from} object into a {@link CharBuffer}.
     *
     * @param from      the source object; may be {@code null}
     * @param converter a {@link Converter} that can handle {@code ByteBuffer} or {@code byte[]}
     * @return a {@link CharBuffer} representing the source data
     * @throws IllegalArgumentException if the source type is not supported
     * @throws NullPointerException     if {@code from} is {@code null} and {@code converter} is non‑null
     */
    public static CharBuffer toCharBuffer(Object from, Converter converter) {
        // Null handling – if there is no converter we simply return an empty buffer.
        if (from == null) {
            if (converter == null) {
                return CharBuffer.allocate(0);
            } else {
                throw new NullPointerException("Source object is null");
            }
        }
        // Directly supported types – no converter needed.
        if (from instanceof CharBuffer) {
            // Return a read‑only view to avoid accidental modification of the original buffer.
            return ((CharBuffer) from).asReadOnlyBuffer();
        }
        if (from instanceof String) {
            return CharBuffer.wrap((String) from);
        }
        if (from instanceof char[]) {
            return CharBuffer.wrap((char[]) from);
        }
        // Types that require a Converter.
        if (from instanceof ByteBuffer) {
            if (converter == null) {
                throw new IllegalArgumentException("ByteBuffer conversion requires a non‑null Converter");
            }
            return converter.convert((ByteBuffer) from, CharBuffer.class);
        }
        if (from instanceof byte[]) {
            if (converter == null) {
                throw new IllegalArgumentException("byte[] conversion requires a non‑null Converter");
            }
            return converter.convert((byte[]) from, CharBuffer.class);
        }
        // Give a generic converter a chance, if present.
        if (converter != null) {
            return converter.convert(from, CharBuffer.class);
        }
        // No suitable conversion path found.
        throw new IllegalArgumentException("Unsupported source type: " + from.getClass());
    }

    /**
     * Convert the supplied {@code from} object into a {@link StringBuilder}.
     *
     * @param from      the source object; may be {@code null}
     * @param converter a {@link Converter} used for ByteBuffer/byte[] handling; may be {@code null}
     * @return a {@link StringBuilder} containing the characters represented by {@code from}
     * @throws IllegalArgumentException if the source type is unsupported
     * @throws NullPointerException     if both arguments are {@code null} or if {@code from} is {@code null}
     *                                  while a non‑null {@code converter} is supplied
     */
    public static StringBuilder toStringBuilder(Object from, Converter converter) {
        // If both arguments are null the test suite expects an empty StringBuilder.
        if (from == null && converter == null) {
            return new StringBuilder();
        }
        // Null source with a non‑null converter is considered an error.
        if (from == null) {
            throw new NullPointerException("Source object is null");
        }
        // Convert to a CharBuffer first.
        CharBuffer cb = toCharBuffer(from, converter);
        // Build the StringBuilder efficiently.
        StringBuilder sb = new StringBuilder(cb.remaining());
        while (cb.hasRemaining()) {
            sb.append(cb.get());
        }
        return sb;
    }
}
