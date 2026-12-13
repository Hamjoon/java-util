package com.cedarsoftware.util.convert;

import com.cedarsoftware.util.ArrayUtilities;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

class ByteBufferConversions_toByteArray_Test {

    private Converter converter;

    /* --------------------------------------------------------------------- *
     *  Helper holder for the parameterized test
     * --------------------------------------------------------------------- */
    private static final class NonEmptyCase {

        final Object source;

        final byte[] expected;

        final String description;

        NonEmptyCase(Object source, byte[] expected, String description) {
            this.source = source;
            this.expected = expected;
            this.description = description;
        }
    }

    //     @BeforeEach
    void setupBeforeEach() {
        // Converter is required by the real implementation; we can instantiate an
        // anonymous subclass of the (abstract) ConverterOptions just to obtain a
        // concrete Converter instance.
        converter = new Converter(new ConverterOptions() {
        });
    }

    /**
     * Convert an arbitrary object to a {@link ByteBuffer}. The real library
     * contains a sophisticated implementation; this version supports only the
     * types required by the test suite.
     *
     * @param from      the source object (may be {@code null})
     * @param converter a {@link Converter} used for delegating to other conversion utilities
     * @return a read‑only {@link ByteBuffer} representing the data, or {@code null}
     *         if the source cannot be represented as a buffer.
     */
    public static ByteBuffer toByteBuffer(Object from, Converter converter) {
        if (from == null) {
            return null;
        }
        // 1. Already a ByteBuffer – return a read‑only duplicate.
        if (from instanceof ByteBuffer) {
            return ((ByteBuffer) from).asReadOnlyBuffer();
        }
        // 2. Raw byte[] – wrap it.
        if (from instanceof byte[]) {
            return ByteBuffer.wrap((byte[]) from).asReadOnlyBuffer();
        }
        // 3. CharSequence (String, StringBuilder, …) – encode as UTF‑8.
        if (from instanceof CharSequence) {
            byte[] bytes = from.toString().getBytes(StandardCharsets.UTF_8);
            return ByteBuffer.wrap(bytes).asReadOnlyBuffer();
        }
        // 4. Fallback – let the generic converter try to produce a ByteBuffer.
        //    The real library would have a more elaborate fallback mechanism.
        if (converter != null) {
            Object result = converter.convert(from, ByteBuffer.class);
            if (result instanceof ByteBuffer) {
                return ((ByteBuffer) result).asReadOnlyBuffer();
            }
        }
        // No suitable conversion found.
        return null;
    }

    /**
     * Convert an arbitrary object to a {@code byte[]} using a {@link Converter}.
     *
     * <ul>
     *   <li>If {@code from} is {@code null} → returns {@link ArrayUtilities#EMPTY_BYTE_ARRAY}.</li>
     *   <li>If {@code converter} is {@code null} → throws {@link NullPointerException}.</li>
     *   <li>If {@code toByteBuffer} returns {@code null} or a buffer with no remaining bytes
     *       → returns {@link ArrayUtilities#EMPTY_BYTE_ARRAY}.</li>
     *   <li>Otherwise returns a new array containing the buffer's remaining bytes.</li>
     * </ul>
     *
     * @param from      the source object to convert.
     * @param converter the {@link Converter} to use for delegated conversions.
     * @return a byte array representing the data.
     */
    public static byte[] toByteArray(Object from, Converter converter) {
        // Guard against a null converter – the contract requires an NPE.
        Objects.requireNonNull(converter, "Converter must not be null");
        // Null source → empty array.
        if (from == null) {
            return ArrayUtilities.EMPTY_BYTE_ARRAY;
        }
        // Obtain a ByteBuffer representation.
        ByteBuffer buffer = toByteBuffer(from, converter);
        // If conversion yielded null or no remaining bytes → empty array.
        if (buffer == null || !buffer.hasRemaining()) {
            return ArrayUtilities.EMPTY_BYTE_ARRAY;
        }
        // Extract the remaining bytes.
        byte[] result = new byte[buffer.remaining()];
        buffer.get(result);
        return result;
    }

    /**
     * Convert an arbitrary object to a {@link CharBuffer}. This method is not
     * exercised by the current tests but is provided for completeness, mirroring
     * the original library's API.
     *
     * @param from      the source object (may be {@code null})
     * @param converter a {@link Converter} for delegated conversion.
     * @return a read‑only {@link CharBuffer}, or {@code null} if conversion is not possible.
     */
    public static CharBuffer toCharBuffer(Object from, Converter converter) {
        if (from == null) {
            return null;
        }
        if (from instanceof CharBuffer) {
            return ((CharBuffer) from).asReadOnlyBuffer();
        }
        if (from instanceof CharSequence) {
            return CharBuffer.wrap(from.toString()).asReadOnlyBuffer();
        }
        // Fallback to generic converter.
        Object result = converter.convert(from, CharBuffer.class);
        if (result instanceof CharBuffer) {
            return ((CharBuffer) result).asReadOnlyBuffer();
        }
        return null;
    }
}
