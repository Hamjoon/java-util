package com.cedarsoftware.util.convert;

import java.nio.CharBuffer;
import com.cedarsoftware.util.ArrayUtilities;

class CharBufferConversions_toCharArray_Test {

    /**
     * Shared Converter instance used by all tests.
     */
    private static Converter converter;

    //     @BeforeAll
    static void setupBeforeAll() {
        // Use a mock for the shared converter; no real ConverterOptions needed.
        //         converter = mock(Converter.class);
    }

    //     @AfterAll
    static void teardownAfterAll() {
        // Release the shared converter reference.
        converter = null;
    }

    /**
     * Helper to create a {@link CharBuffer} from a char array with an optional position offset.
     */
    private static CharBuffer bufferFrom(char[] chars, int position) {
        CharBuffer buf = CharBuffer.wrap(chars);
        buf.position(position);
        return buf;
    }

    /**
     * Convert the supplied object to a {@link CharBuffer}.
     *
     * @param from      the source object; may be {@code null}
     * @param converter the {@link Converter} to use – must not be {@code null}
     * @return a {@link CharBuffer} representing the characters of {@code from}
     * @throws NullPointerException      if {@code converter} is {@code null}
     * @throws IllegalArgumentException  if {@code from} is of an unsupported type
     */
    public static CharBuffer toCharBuffer(Object from, Converter converter) {
        if (converter == null) {
            throw new NullPointerException("converter is null");
        }
        // Null source → empty buffer (matches test expectations)
        if (from == null) {
            return CharBuffer.allocate(0);
        }
        // Direct CharBuffer – return a read‑only view so callers cannot modify the original
        if (from instanceof CharBuffer) {
            return ((CharBuffer) from).asReadOnlyBuffer();
        }
        // CharSequence covers String, StringBuilder, StringBuffer, etc.
        if (from instanceof CharSequence) {
            return CharBuffer.wrap(((CharSequence) from).toString());
        }
        // Primitive char[] array
        if (from instanceof char[]) {
            return CharBuffer.wrap((char[]) from);
        }
        // byte[] – interpret using the platform default charset (good enough for the tests)
        if (from instanceof byte[]) {
            return CharBuffer.wrap(new String((byte[]) from).toCharArray());
        }
        // Fallback – unsupported type
        throw new IllegalArgumentException("unsupported type: " + from.getClass().getName());
    }

    /**
     * Convert the supplied object to a {@code char[]} by first obtaining a {@link CharBuffer}
     * via {@link #toCharBuffer(Object, Converter)}.
     *
     * @param from      the source object; may be {@code null}
     * @param converter the {@link Converter} to use – must not be {@code null}
     * @return a newly allocated {@code char[]} containing the remaining characters of the buffer
     * @throws NullPointerException      if {@code converter} is {@code null} or if the underlying
     *                                   {@link CharBuffer} is {@code null}
     * @throws IllegalArgumentException  if {@code from} is of an unsupported type
     */
    public static char[] toCharArray(Object from, Converter converter) {
        // Delegate to the CharBuffer conversion; any exception is deliberately allowed to propagate.
        CharBuffer buffer = toCharBuffer(from, converter);
        // The contract of this method (as exercised by the tests) is to throw NPE if the
        // underlying buffer is null.
        if (buffer == null) {
            throw new NullPointerException("CharBuffer is null");
        }
        int remaining = buffer.remaining();
        if (remaining == 0) {
            // Use the shared empty array from ArrayUtilities.
            return ArrayUtilities.EMPTY_CHAR_ARRAY;
        }
        char[] result = new char[remaining];
        buffer.get(result);
        return result;
    }
}
